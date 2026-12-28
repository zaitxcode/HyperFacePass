package com.zaitxcode.hyperfacepass.substance

import com.zaitxcode.hyperfacepass.intervention.Place

data class Request(
    val place: Place = Place.SYSTEM_SERVER,
    val unlock: Unlock = Unlock.FACE
)