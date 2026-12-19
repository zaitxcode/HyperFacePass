package com.way.facebiometricfix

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

    private fun logWarn(msg: String) {
        log(Log.WARN, TAG, msg)
    }

    // OEM-specific configuration
    private sealed interface OemConfig {
        val oemStrengthMask: Int
        val excludedPackages: Set<String>
        val preAuthInfoClass: String
        val utilsClass: String
        val preAuthMethodName: String
        val strengthCheckMethodName: String

        data class ColorOS(
            override val oemStrengthMask: Int = 4095,
            override val excludedPackages: Set<String> = setOf("com.coloros.codebook", "com.android.systemui"),
            override val preAuthInfoClass: String = "com.android.server.biometrics.PreAuthInfo",
            override val utilsClass: String = "com.android.server.biometrics.Utils",
            override val preAuthMethodName: String = "getStatusForBiometricAuthenticator",
            override val strengthCheckMethodName: String = "isAtLeastStrength"
        ) : OemConfig

        data class HyperOS(
            override val oemStrengthMask: Int = 4095, // TODO: Verify actual value on HyperOS devices
            override val excludedPackages: Set<String> = setOf("com.miui.face", "com.android.systemui"),
            override val preAuthInfoClass: String = "com.android.server.biometrics.PreAuthInfo",
            override val utilsClass: String = "com.android.server.biometrics.Utils",
            override val preAuthMethodName: String = "getStatusForBiometricAuthenticator",
            override val strengthCheckMethodName: String = "isAtLeastStrength"
        ) : OemConfig
    }

    // Thread-local storage for calling package context
    private val APP_PRE_AUTH_PACKAGE = ThreadLocal<String>()

    // Current OEM configuration (detected at runtime)
    private var currentOemConfig: OemConfig? = null

    override fun onSystemServerStarting(param: XposedModuleInterface.SystemServerStartingParam) {
        logInfo("FaceBiometricFix: Starting hook installation in system_server...")
        detectAndInstallHooks(param.classLoader)
    }

    override fun onHotReloading(param: XposedModuleInterface.HotReloadingParam): Boolean {
        APP_PRE_AUTH_PACKAGE.remove()
        logInfo("FaceBiometricFix: Hot reloading biometrics hooks in system_server...")
        return true
    }

    override fun onHotReloaded(param: XposedModuleInterface.HotReloadedParam) {
        var replacedPreAuth = false
        var replacedStrength = false
        var targetClassLoader: ClassLoader? = null

        for (oldHandle in param.oldHookHandles) {
            if (targetClassLoader == null) {
                targetClassLoader = oldHandle.executable.declaringClass.classLoader
            }
            when (oldHandle.id) {
                HOOK_ID_PRE_AUTH_CONTEXT -> {
                    runCatching {
                        oldHandle.replaceHook(preAuthContextHooker)
                        replacedPreAuth = true
                        logInfo("OK: hot-replaced PreAuthInfo app context hook")
                    }.onFailure {
                        logError("FAIL hot-replace PreAuthInfo hook", it)
                        runCatching { oldHandle.unhook() }
                    }
                }
                HOOK_ID_FACE_STRENGTH_CHECK -> {
                    runCatching {
                        oldHandle.replaceHook(faceStrengthCheckHooker)
                        replacedStrength = true
                        logInfo("OK: hot-replaced app-only strength check")
                    }.onFailure {
                        logError("FAIL hot-replace strength hook", it)
                        runCatching { oldHandle.unhook() }
                    }
                }
                else -> {
                    runCatching { oldHandle.unhook() }
                        .onFailure { logError("FAIL unhook old handle ${oldHandle.id}", it) }
                }
            }
        }

        if (!replacedPreAuth || !replacedStrength) {
            val classLoader = targetClassLoader ?: Thread.currentThread().contextClassLoader
            if (classLoader != null) {
                if (!replacedPreAuth) hookAppPreAuthContext(classLoader)
                if (!replacedStrength) hookAppFaceStrengthCheck(classLoader)
            } else {
                logWarn("Hot reload fallback skipped: system_server ClassLoader unavailable")
            }
        }
    }

    /**
     * Detects the OEM and installs appropriate hooks.
     * Supports ColorOS (OPPO/OnePlus/Realme) and Xiaomi HyperOS.
     */
    private fun detectAndInstallHooks(classLoader: ClassLoader) {
        val oemConfig = detectOem()
        currentOemConfig = oemConfig
        logInfo("Detected OEM: ${oemConfig.javaClass.simpleName} (strength mask: ${oemConfig.oemStrengthMask})")

        // Install hooks using the detected OEM configuration
        hookAppPreAuthContext(classLoader, oemConfig)
        hookAppFaceStrengthCheck(classLoader, oemConfig)
    }

    /**
     * Detects the current OEM based on system properties.
     * Returns appropriate configuration for ColorOS or HyperOS.
     */
    private fun detectOem(): OemConfig {
        val manufacturer = Build.MANUFACTURER.lowercase()
        val brand = Build.BRAND.lowercase()
        val fingerprint = Build.FINGERPRINT.lowercase()

        logInfo("Build info - Manufacturer: $manufacturer, Brand: $brand, Fingerprint: $fingerprint")

        // Check for Xiaomi/HyperOS
        if (manufacturer.contains("xiaomi") ||
            brand.contains("xiaomi") ||
            brand.contains("redmi") ||
            brand.contains("poco") ||
            fingerprint.contains("xiaomi") ||
            fingerprint.contains("hyperos") ||
            hasMiuiSystemProperties()
        ) {
            logInfo("Detected Xiaomi HyperOS device")
            return OemConfig.HyperOS()
        }

        // Check for ColorOS (OPPO/OnePlus/Realme)
        if (manufacturer.contains("oppo") ||
            manufacturer.contains("oneplus") ||
            manufacturer.contains("realme") ||
            brand.contains("oppo") ||
            brand.contains("oneplus") ||
            brand.contains("realme") ||
            fingerprint.contains("coloros") ||
            hasColorOsSystemProperties()
        ) {
            logInfo("Detected ColorOS device")
            return OemConfig.ColorOS()
        }

        // Default to ColorOS config as fallback (original behavior)
        logWarn("Unknown OEM, defaulting to ColorOS configuration")
        return OemConfig.ColorOS()
    }

    /**
     * Checks for MIUI/HyperOS-specific system properties.
     */
    private fun hasMiuiSystemProperties(): Boolean {
        return try {
            val prop = System.getProperty("ro.miui.ui.version.name") ?:
                       System.getProperty("ro.miui.version.name") ?:
                       System.getProperty("ro.hyperos.version") ?:
                       System.getProperty("ro.build.version.incremental")
            prop != null && (prop.contains("miui", true) || prop.contains("hyper", true))
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Checks for ColorOS-specific system properties.
     */
    private fun hasColorOsSystemProperties(): Boolean {
        return try {
            val prop = System.getProperty("ro.build.version.opporom") ?:
                       System.getProperty("ro.oplus.version") ?:
                       System.getProperty("ro.coloros.version")
            prop != null
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Hooks PreAuthInfo to capture the calling package name during eligibility check.
     * This context is needed because isAtLeastStrength() runs in system_server without caller UID.
     */
    private fun hookAppPreAuthContext(classLoader: ClassLoader, oemConfig: OemConfig) {
        runCatching {
            val preAuthInfoClass = Class.forName(oemConfig.preAuthInfoClass, false, classLoader)

            // Try to find the method with various possible signatures
            val method = findPreAuthMethod(preAuthInfoClass, classLoader, oemConfig.preAuthMethodName)
                ?: throw NoSuchMethodException("Could not find ${oemConfig.preAuthMethodName} in ${oemConfig.preAuthInfoClass}")

            method.isAccessible = true

            hook(method)
                .setId(HOOK_ID_PRE_AUTH_CONTEXT)
                .intercept(preAuthContextHooker)
            logInfo("OK: PreAuthInfo app context hook installed (${oemConfig.javaClass.simpleName})")
        }.onFailure { logError("FAIL PreAuthInfo context hook", it) }
    }

    /**
     * Hooks PreAuthInfo without OEM config (for hot reload fallback).
     * Uses current detected OEM config.
     */
    private fun hookAppPreAuthContext(classLoader: ClassLoader) {
        currentOemConfig?.let { hookAppPreAuthContext(classLoader, it) }
            ?: logWarn("No OEM config available for PreAuthInfo hook fallback")
    }

    /**
     * Finds the PreAuthInfo method with flexible signature matching.
     * Different Android versions/OEMs may have slightly different signatures.
     */
    private fun findPreAuthMethod(
        clazz: Class<*>,
        classLoader: ClassLoader,
        methodName: String
    ): Method? {
        // Primary signature (ColorOS/Android 14+)
        val primarySig = arrayOf(
            Class.forName("android.app.admin.DevicePolicyManager", false, classLoader),
            Class.forName("com.android.server.biometrics.BiometricService\$SettingObserver", false, classLoader),
            Class.forName("com.android.server.biometrics.BiometricSensor", false, classLoader),
            Int::class.javaPrimitiveType,
            String::class.java,
            Boolean::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            java.util.List::class.java,
            Boolean::class.javaPrimitiveType,
            Class.forName("com.android.server.biometrics.BiometricCameraManager", false, classLoader)
        )

        try {
            return clazz.getDeclaredMethod(methodName, *primarySig)
        } catch (e: NoSuchMethodException) {
            logWarn("Primary method signature not found, trying alternatives...")
        }

        // Fallback: try to find any method with the right name and reasonable parameter count
        return clazz.declaredMethods.firstOrNull { it.name == methodName && it.parameterCount >= 5 }
    }

    /**
     * Hooks Utils.isAtLeastStrength to allow OEM face strength (e.g., 4095) for regular apps
     * requesting strong/weak authentication, while preserving system paths.
     */
    private fun hookAppFaceStrengthCheck(classLoader: ClassLoader, oemConfig: OemConfig) {
        runCatching {
            val utilsClass = Class.forName(oemConfig.utilsClass, false, classLoader)
            val method = utilsClass.getDeclaredMethod(
                oemConfig.strengthCheckMethodName,
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType
            ).apply { isAccessible = true }

            hook(method)
                .setId(HOOK_ID_FACE_STRENGTH_CHECK)
                .intercept(createStrengthCheckHooker(oemConfig))
            logInfo("OK: App-only ${oemConfig.oemStrengthMask} strength check installed (${oemConfig.javaClass.simpleName})")
        }.onFailure { logError("FAIL app strength hook", it) }
    }

    /**
     * Hooks Utils.isAtLeastStrength without OEM config (for hot reload fallback).
     * Uses current detected OEM config.
     */
    private fun hookAppFaceStrengthCheck(classLoader: ClassLoader) {
        currentOemConfig?.let { hookAppFaceStrengthCheck(classLoader, it) }
            ?: logWarn("No OEM config available for strength check hook fallback")
    }

    /**
     * Creates the strength check hooker for the given OEM configuration.
     */
    private fun createStrengthCheckHooker(oemConfig: OemConfig): XposedInterface.Hooker {
        return XposedInterface.Hooker { chain ->
            val packageName = APP_PRE_AUTH_PACKAGE.get()
            val sensorStrength = runCatching { chain.getArg(0) as? Int }.getOrNull() ?: return@Hooker false
            val requestedStrength = runCatching { chain.getArg(1) as? Int }.getOrNull() ?: return@Hooker false

            // Check if this is a regular app (not excluded system apps) requesting strong/weak auth
            // with the OEM-specific face sensor strength
            if (packageName != null &&
                packageName !in oemConfig.excludedPackages &&
                sensorStrength == oemConfig.oemStrengthMask &&
                (requestedStrength == STRONG_AUTHENTICATORS ||
                    requestedStrength == WEAK_AUTHENTICATORS)
            ) {
                logInfo("Allowing OEM strength ${oemConfig.oemStrengthMask} for $packageName (requested: $requestedStrength)")
                return@Hooker true
            }

            // Preserve original ColorOS/HyperOS implementation for all other paths
            // (SystemUI, lockscreen, provider/lockout operations, etc.)
            val maskedStrength = sensorStrength and 32767
            if (((requestedStrength.inv()) and maskedStrength) != 0) return@Hooker false
            var candidate = 1
            while (candidate <= requestedStrength) {
                if (candidate == maskedStrength) return@Hooker true
                candidate = (candidate shl 1) or 1
            }
            false
        }
    }

    // Hooker for PreAuthInfo context capture (shared across OEMs)
    private val preAuthContextHooker = XposedInterface.Hooker { chain ->
        // Argument index 4 should be opPackageName (String) in the standard signature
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

    // This will be replaced by createStrengthCheckHooker per OEM
    private val faceStrengthCheckHooker = XposedInterface.Hooker { _ -> false }

    companion object {
        private const val TAG = "FaceBiometricFix"
        private const val STRONG_AUTHENTICATORS = 15
        private const val WEAK_AUTHENTICATORS = 255
        private const val HOOK_ID_PRE_AUTH_CONTEXT = "hook_pre_auth_context"
        private const val HOOK_ID_FACE_STRENGTH_CHECK = "hook_face_strength_check"
    }
}