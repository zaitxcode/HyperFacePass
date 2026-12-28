package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class FingerprintFallback(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_SERVER) {

    fun fallback() {
        Journal("FingerprintFallback", "Falling back to fingerprint")
    }

    override fun run() {
        fallback()
    }
}