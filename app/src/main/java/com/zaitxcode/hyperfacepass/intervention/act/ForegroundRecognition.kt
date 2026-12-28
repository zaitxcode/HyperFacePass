package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.judgment.Assent
import com.zaitxcode.hyperfacepass.organon.Journal

class ForegroundRecognition(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_SERVER) {

    fun recognize(): Assent {
        Journal("ForegroundRecognition", "Recognizing face")
        return Assent.YES
    }

    override fun run() {
        recognize()
    }
}