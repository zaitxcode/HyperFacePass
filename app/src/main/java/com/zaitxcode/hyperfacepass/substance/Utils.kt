package com.zaitxcode.hyperfacepass.substance

import android.os.Build
import android.os.Bundle
import androidx.core.os.BuildCompat

object Utils {
    fun isAtLeastAndroid15(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE
    }

    fun isAtLeastAndroid14(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
    }

    fun isAtLeastAndroid13(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    }

    fun isHyperOS2(): Boolean {
        return isAtLeastAndroid15() && Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true)
    }

    fun createFluidNotificationExtras(
        packageName: String,
        token: String?,
        cardTitle: String,
        cardText: String
    ): Bundle {
        return Bundle().apply {
            putString("oplus.livealert.capsule.text.title", cardTitle)
            putString("oplus.livealert.capsule.text.content", cardText)
            putString("oplus.livealert.capsule.text.packageName", packageName)
            putString("oplus.livealert.capsule.text.token", token)
            putInt("oplus.livealert.capsule.width", 220)
            putInt("oplus.livealert.capsule.height", 40)
        }
    }

    fun createFluidCardExtras(
        packageName: String,
        token: String?,
        cardTitle: String,
        cardText: String
    ): Bundle {
        return Bundle().apply {
            putString("oplus.livealert.card.text.title", cardTitle)
            putString("oplus.livealert.card.text.content", cardText)
            putString("oplus.livealert.card.text.packageName", packageName)
            putString("oplus.livealert.card.text.token", token)
            putInt("oplus.livealert.card.width", 280)
            putInt("oplus.livealert.card.height", 112)
        }
    }
}