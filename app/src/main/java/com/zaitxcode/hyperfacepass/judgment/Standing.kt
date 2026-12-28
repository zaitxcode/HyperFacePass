package com.zaitxcode.hyperfacepass.judgment

object Standing {
    private val standing = mutableMapOf<String, Verdict>()

    fun get(key: String): Verdict? {
        return standing[key]
    }

    fun put(key: String, verdict: Verdict) {
        standing[key] = verdict
    }

    fun clear() {
        standing.clear()
    }

    fun remove(key: String) {
        standing.remove(key)
    }
}