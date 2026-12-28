package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class PromptPanel(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_UI) {

    fun show() {
        Journal("PromptPanel", "Showing prompt panel")
    }

    fun hide() {
        Journal("PromptPanel", "Hiding prompt panel")
    }

    override fun run() {
        show()
    }
}