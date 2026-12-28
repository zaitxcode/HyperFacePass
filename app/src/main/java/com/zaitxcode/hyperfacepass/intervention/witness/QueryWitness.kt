package com.zaitxcode.hyperfacepass.intervention.witness

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal

class QueryWitness(private val module: FacePassModule) : Intervention(act = false, place = Place.SYSTEM_SERVER) {

    fun query(): Boolean {
        Journal("QueryWitness", "Querying face unlock status")
        return true
    }

    override fun run() {
        query()
    }
}