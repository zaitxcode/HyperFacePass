package com.zaitxcode.hyperfacepass.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Handler
import android.os.Looper
import com.zaitxcode.hyperfacepass.R
import com.zaitxcode.hyperfacepass.app.FluidHint
import io.github.libxposed.service.XposedService
import io.github.libxposed.service.XposedServiceHelper

class FacePassApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createFaceHintChannel()
        XposedServiceHelper.registerListener(object : XposedServiceHelper.OnServiceListener {
            override fun onServiceBind(service: XposedService) {
                mainHandler.post {
                    FacePassApp.service = service
                    listeners.toList().forEach { it(service) }
                }
            }

            override fun onServiceDied(service: XposedService) {
                mainHandler.post {
                    if (FacePassApp.service === service) FacePassApp.service = null
                    listeners.toList().forEach { it(null) }
                }
            }
        })
    }

    private fun createFaceHintChannel() {
        val channel = NotificationChannel(
            FluidHint.CHANNEL_ID,
            getString(R.string.fluid_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        private val mainHandler = Handler(Looper.getMainLooper())
        private val listeners = mutableListOf<(XposedService?) -> Unit>()
        var service: XposedService? = null
            private set

        fun addServiceListener(listener: (XposedService?) -> Unit) {
            listeners += listener
        }

        fun removeServiceListener(listener: (XposedService?) -> Unit) {
            listeners -= listener
        }
    }
}