package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class AppAside(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_SERVER) {

    fun activate() {
        Journal("AppAside", "Activating app aside mode")
    }

    fun deactivate() {
        Journal("AppAside", "Deactivating app aside mode")
    }

    override fun run() {
        activate()
    }
}