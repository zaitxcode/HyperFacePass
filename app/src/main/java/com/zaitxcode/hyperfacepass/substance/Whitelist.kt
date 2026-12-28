package com.zaitxcode.hyperfacepass.substance

data class Whitelist(
    val packageName: String,
    val allowed: Boolean = true
)