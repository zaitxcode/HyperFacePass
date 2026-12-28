package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class StillCloud(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_UI) {

    fun show() {
        Journal("StillCloud", "Showing still cloud")
    }

    fun hide() {
        Journal("StillCloud", "Hiding still cloud")
    }

    override fun run() {
        show()
    }
}