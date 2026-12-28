package com.zaitxcode.hyperfacepass.organon

import android.util.Log

private const val TAG = "Journal"

fun journal(message: String, vararg args: Any?) {
    Log.d(TAG, message, *args)
}

fun journal(tag: String, message: String, vararg args: Any?) {
    Log.d(tag, message, *args)
}

fun journalVerbose(message: String) {
    if (BuildConfig.DEBUG) {
        Log.v(TAG, message)
    }
}