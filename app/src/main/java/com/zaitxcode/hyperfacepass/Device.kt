package com.zaitxcode.hyperfacepass

import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.os.Build
import android.os.UserManager
import androidx.core.content.ContextCompat
import com.zaitxcode.hyperfacepass.organon.Journal
import com.zaitxcode.hyperfacepass.substance.Unlock

object Device {
    fun isFaceUnlockSupported(context: Context): Boolean {
        val biometricManager = ContextCompat.getSystemService(context, BiometricManager::class.java)
        val canAuthenticate = biometricManager?.canAuthenticate(BiometricManager.Authenticators.ANY)
        return canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun isRunningInSystemServer(): Boolean {
        return android.os.Process.myUid() == 1000 // PROCESS_SYSTEM_SERVER
    }

    fun getUnlockMethod(): Unlock {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                val authAllowed = UserManager.REMOVE_USER_ALLOWED
                Unlock.FACE
            }
            else -> Unlock.UNREPORTED
        }
    }

    fun isHyperOS2(): Boolean {
        return Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true) &&
               Build.VERSION.SDK_INT >= 35
    }

    fun isColorOS17(): Boolean {
        return Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true) &&
               Build.VERSION.SDK_INT >= 35
    }

    fun logDevice(context: Context) {
        Journal("Device Info:", "Build.MANUFACTURER=%s", Build.MANUFACTURER)
        Journal("Device Info:", "Build.MODEL=%s", Build.MODEL)
        Journal("Device Info:", "Build.DEVICE=%s", Build.DEVICE)
        Journal("Device Info:", "Build.VERSION.SDK_INT=%d", Build.VERSION.SDK_INT)
        Journal("Device Info:", "Build.VERSION.INCREMENTAL=%s", Build.VERSION.INCREMENTAL)
    }
}