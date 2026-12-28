package com.zaitxcode.hyperfacepass.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import androidx.core.app.NotificationCompat
import com.zaitxcode.hyperfacepass.R
import com.zaitxcode.hyperfacepass.organon.Journal
import com.zaitxcode.hyperfacepass.substance.FluidSpan
import com.zaitxcode.hyperfacepass.substance.NotificationSetting
import com.zaitxcode.hyperfacepass.substance.Utils

object FluidHint {
    const val CHANNEL_ID = "facepass_fluid_channel"
    private const val NOTIFICATION_ID = 1001

    fun show(
        context: Context,
        fluidSpan: FluidSpan = FluidSpan.LONG,
        token: String?,
        title: String = "Face Unlock",
        text: String = "Scanning face..."
    ) {
        Journal("FluidHint", "Showing fluid hint: $fluidSpan")

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.fluid_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(null, null)
            enableVibration(false)
        }
        notificationManager.createNotificationChannel(channel)

        val extras = if (fluidSpan != FluidSpan.SHORT) {
            Utils.createFluidCardExtras(
                packageName = context.packageName,
                token = token,
                cardTitle = title,
                cardText = text
            )
        } else {
            Bundle()
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_fluid_icon)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SYSTEM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setExtras(extras)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun hide(context: Context) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(NOTIFICATION_ID)
    }

    fun update(
        context: Context,
        fluidSpan: FluidSpan,
        token: String?,
        title: String,
        text: String
    ) {
        show(context, fluidSpan, token, title, text)
    }

    fun isEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences("facepass_prefs", Context.MODE_PRIVATE)
        val setting = prefs.getString("notification_setting", "default") ?: "default"
        return setting != "off"
    }

    fun getNotificationSetting(context: Context): NotificationSetting {
        val prefs = context.getSharedPreferences("facepass_prefs", Context.MODE_PRIVATE)
        val setting = prefs.getString("notification_setting", "default") ?: "default"
        return when (setting) {
            "silent" -> NotificationSetting.SILENT
            "off" -> NotificationSetting.OFF
            else -> NotificationSetting.DEFAULT
        }
    }
}