package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class UnlistedHint(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_UI) {

    fun show() {
        Journal("UnlistedHint", "Showing unlisted hint")
    }

    fun hide() {
        Journal("UnlistedHint", "Hiding unlisted hint")
    }

    override fun run() {
        show()
    }
}