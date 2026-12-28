package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class KeyedFace(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_SERVER) {

    fun activate() {
        Journal("KeyedFace", "Activating keyed face unlock")
    }

    fun deactivate() {
        Journal("KeyedFace", "Deactivating keyed face unlock")
    }

    override fun run() {
        activate()
    }
}