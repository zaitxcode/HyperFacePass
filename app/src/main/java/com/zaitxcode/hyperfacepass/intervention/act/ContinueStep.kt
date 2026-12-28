package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class ContinueStep(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_SERVER) {

    fun continueStep() {
        Journal("ContinueStep", "Continuing to next step")
    }

    override fun run() {
        continueStep()
    }
}