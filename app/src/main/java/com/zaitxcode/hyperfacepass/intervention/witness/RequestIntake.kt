package com.zaitxcode.hyperfacepass.intervention.witness

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.substance.Request
import com.zaitxcode.hyperfacepass.organon.Journal

class RequestIntake(private val module: FacePassModule) : Intervention(act = false, place = Place.SYSTEM_SERVER) {

    private var request: Request? = null

    fun take(request: Request) {
        this.request = request
        Journal("RequestIntake", "Taking request: $request")
    }

    fun release() {
        request = null
        Journal("RequestIntake", "Releasing request")
    }

    override fun run() {
        // Entry point for the witness
        request
    }
}