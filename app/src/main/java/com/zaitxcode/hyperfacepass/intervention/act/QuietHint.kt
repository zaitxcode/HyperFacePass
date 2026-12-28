package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class QuietHint(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_UI) {

    fun show() {
        Journal("QuietHint", "Showing quiet hint")
    }

    fun hide() {
        Journal("QuietHint", "Hiding quiet hint")
    }

    override fun run() {
        show()
    }
}