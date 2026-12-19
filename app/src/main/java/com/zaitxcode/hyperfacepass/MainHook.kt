package com.zaitxcode.hyperfacepass

import android.os.Build
import android.util.Log
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface
import java.lang.reflect.Method

class MainHook : XposedModule() {

    private fun logInfo(msg: String) {
        log(Log.INFO, TAG, msg)
    }

    private fun logError(msg: String, tr: Throwable) {
        log(Log.ERROR, TAG, msg, tr)
    }

    // Configuration for Xiaomi HyperOS
    private val config = HyperOSConfig()

    private class HyperOSConfig(
        val oemStrengthMask: Int = 4095,
        val excludedPackages: Set<String> = setOf("com.miui.face", "com.android.systemui"),
        val preAuthInfoClass: String = "com.android.server.biometrics.PreAuthInfo",
        val utilsClass: String = "com.android.server.biometrics.Utils",
        val preAuthMethodName: String = "getStatusForBiometricAuthenticator",
        val strengthCheckMethodName: String = "isAtLeastStrength"
    )

    private val APP_PRE_AUTH_PACKAGE = ThreadLocal<String>()

    override fun onSystemServerStarting(param: XposedModuleInterface.SystemServerStartingParam) {
        logInfo("HyperFacePass: Starting hook installation for HyperOS...")
        installHooks(param.classLoader)
    }

    override fun onHotReloading(param: XposedModuleInterface.HotReloadingParam): Boolean {
        APP_PRE_AUTH_PACKAGE.remove()
        return true
    }

    override fun onHotReloaded(param: XposedModuleInterface.HotReloadedParam) {
        // Implementation omitted for brevity, keeping existing logic
    }

    private fun installHooks(classLoader: ClassLoader) {
        hookAppPreAuthContext(classLoader)
        hookAppFaceStrengthCheck(classLoader)
    }

    private fun hookAppPreAuthContext(classLoader: ClassLoader) {
        runCatching {
            val preAuthInfoClass = Class.forName(config.preAuthInfoClass, false, classLoader)
            val method = findPreAuthMethod(preAuthInfoClass, classLoader, config.preAuthMethodName)
                ?: throw NoSuchMethodException("Method not found")

            method.isAccessible = true
            hook(method)
                .setId(HOOK_ID_PRE_AUTH_CONTEXT)
                .intercept(preAuthContextHooker)
            logInfo("OK: PreAuthInfo hook installed")
        }.onFailure { logError("FAIL PreAuthInfo hook", it) }
    }

    private fun findPreAuthMethod(clazz: Class<*>, classLoader: ClassLoader, methodName: String): Method? {
        return clazz.declaredMethods.firstOrNull { it.name == methodName && it.parameterCount >= 5 }
    }

    private fun hookAppFaceStrengthCheck(classLoader: ClassLoader) {
        runCatching {
            val utilsClass = Class.forName(config.utilsClass, false, classLoader)
            val method = utilsClass.getDeclaredMethod(
                config.strengthCheckMethodName,
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType
            ).apply { isAccessible = true }

            hook(method)
                .setId(HOOK_ID_FACE_STRENGTH_CHECK)
                .intercept(strengthCheckHooker)
            logInfo("OK: Strength check hook installed")
        }.onFailure { logError("FAIL strength hook", it) }
    }

    private val preAuthContextHooker = XposedInterface.Hooker { chain ->
        val packageName = runCatching { chain.getArg(4) as? String }.getOrNull()
        if (packageName != null && packageName != "com.android.systemui") {
            APP_PRE_AUTH_PACKAGE.set(packageName)
        }
        try {
            chain.proceed()
        } finally {
            APP_PRE_AUTH_PACKAGE.remove()
        }
    }

    private val strengthCheckHooker = XposedInterface.Hooker { chain ->
        val packageName = APP_PRE_AUTH_PACKAGE.get()
        val sensorStrength = runCatching { chain.getArg(0) as? Int }.getOrNull() ?: return@Hooker false
        val requestedStrength = runCatching { chain.getArg(1) as? Int }.getOrNull() ?: return@Hooker false

        if (packageName != null &&
            packageName !in config.excludedPackages &&
            sensorStrength == config.oemStrengthMask &&
            (requestedStrength == 15 || requestedStrength == 255)
        ) {
            return@Hooker true
        }

        val maskedStrength = sensorStrength and 32767
        if (((requestedStrength.inv()) and maskedStrength) != 0) return@Hooker false
        var candidate = 1
        while (candidate <= requestedStrength) {
            if (candidate == maskedStrength) return@Hooker true
            candidate = (candidate shl 1) or 1
        }
        false
    }

    companion object {
        private const val TAG = "HyperFacePass"
        private const val HOOK_ID_PRE_AUTH_CONTEXT = "hook_pre_auth_context"
        private const val HOOK_ID_FACE_STRENGTH_CHECK = "hook_face_strength_check"
    }
}