package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class SensorMark(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_SERVER) {

    fun mark() {
        Journal("SensorMark", "Marking sensor as ready")
    }

    fun unmark() {
        Journal("SensorMark", "Unmarking sensor")
    }

    override fun run() {
        mark()
    }
}