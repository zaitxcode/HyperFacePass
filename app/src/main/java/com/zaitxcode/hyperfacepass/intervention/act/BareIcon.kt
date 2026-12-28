package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class BareIcon(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_UI) {

    fun show() {
        Journal("BareIcon", "Showing bare icon")
    }

    fun hide() {
        Journal("BareIcon", "Hiding bare icon")
    }

    override fun run() {
        show()
    }
}