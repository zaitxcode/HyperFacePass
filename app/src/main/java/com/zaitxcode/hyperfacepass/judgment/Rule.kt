package com.zaitxcode.hyperfacepass.judgment

@FunctionalInterface
fun interface Rule {
    fun apply(): Assent
}