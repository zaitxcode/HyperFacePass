package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class LegacyBridge(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_SERVER) {

    fun bridge() {
        Journal("LegacyBridge", "Bridging to legacy unlock")
    }

    override fun run() {
        bridge()
    }
}