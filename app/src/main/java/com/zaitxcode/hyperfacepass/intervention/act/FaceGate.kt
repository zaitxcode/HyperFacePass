package com.zaitxcode.hyperfacepass.intervention.act

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.judgment.Assent
import com.zaitxcode.hyperfacepass.judgment.Rule
import com.zaitxcode.hyperfacepass.organon.Journal
import com.zaitxcode.hyperfacepass.substance.Unlock

class FaceGate(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_SERVER) {

    private lateinit var rule: Rule

    fun enter(): Boolean {
        val request = module.handleRequest()
        rule = request

        val asent = rule.apply()
        Journal("FaceGate", "Entered with asent: $asent")

        return when (asent) {
            Assent.YES -> true
            Assent.NO -> true
            Assent.MAYBE -> false
        }
    }

    fun exit(success: Boolean) {
        Journal("FaceGate", "Exited with success: $success")
    }

    override fun run() {
        // Entry point for the intervention
        val success = enter()
        exit(success)
    }
}