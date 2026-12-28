package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class BoundFace(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_SERVER) {

    fun bind() {
        Journal("BoundFace", "Binding face data")
    }

    fun release() {
        Journal("BoundFace", "Releasing face binding")
    }

    override fun run() {
        bind()
    }
}