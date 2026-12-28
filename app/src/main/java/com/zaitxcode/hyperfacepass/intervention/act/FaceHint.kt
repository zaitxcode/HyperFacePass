package com.zaitxcode.hyperfacepass.intervention.act

import android.content.Context
import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.app.FluidHint
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal
import com.zaitxcode.hyperfacepass.substance.FluidSpan

class FaceHint(private val module: FacePassModule) : Intervention(act = true, place = Place.SYSTEM_UI) {

    private var context: Context? = null

    fun show(context: Context, token: String?) {
        this.context = context
        val fluidSpan = module.getFluidSpan()
        FluidHint.show(context, fluidSpan, token)
        Journal("FaceHint", "Showing fluid hint with span: $fluidSpan")
    }

    fun hide() {
        context?.let { FluidHint.hide(it) }
        Journal("FaceHint", "Hiding fluid hint")
    }

    override fun run() {
        // Entry point for the intervention
        module.getFluidSpan()
    }
}