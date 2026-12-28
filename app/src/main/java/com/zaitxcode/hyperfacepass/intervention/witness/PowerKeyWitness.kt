package com.zaitxcode.hyperfacepass.intervention.witness

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class PowerKeyWitness(private val module: FacePassModule) : Intervention(act = false, place = Place.SYSTEM_SERVER) {

    fun witness() {
        Journal("PowerKeyWitness", "Witnessing power key event")
    }

    override fun run() {
        witness()
    }
}