package com.zaitxcode.hyperfacepass.intervention

import com.zaitxcode.hyperfacepass.FacePassModule

abstract class Intervention(
    val act: Boolean = false,
    val place: Place = Place.SYSTEM_SERVER
) {
    protected lateinit var module: FacePassModule

    fun inject(module: FacePassModule) {
        this.module = module
    }

    abstract fun run()
}

enum class Place {
    SYSTEM_SERVER,
    SYSTEM_UI
}