package com.zaitxcode.hyperfacepass.intervention.witness

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.judgment.Assent
import com.zaitxcode.hyperfacepass.organon.Journal

class OutcomeWitness(private var module: FacePassModule) : Intervention(act = false, place = Place.SYSTEM_SERVER) {

    fun witness(outcome: Assent) {
        Journal("OutcomeWitness", "Witnessing outcome: $outcome")
    }

    override fun run() {
        // Entry point for the witness
    }
}