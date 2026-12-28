package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class CameraTakeover(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_SERVER) {

    fun activate() {
        Journal("CameraTakeover", "Activating camera takeover")
    }

    fun deactivate() {
        Journal("CameraTakeover", "Deactivating camera takeover")
    }

    override fun run() {
        activate()
    }
}