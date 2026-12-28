package com.zaitxcode.hyperfacepass.app

import android.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawpath
import androidx.compose.ui.tooling.preview.Preview
import com.zaitxcode.hyperfacepass.R

enum class WarrantIcon(@DrawableRes val resId: Int) {
    OFF(R.drawable.ic_warrant_off),
    LOOSE(R.drawable.ic_warrant_loose),
    STRICT(R.drawable.ic_warrant_strict)
}

enum class FeatureIcon(@DrawableRes val resId: Int) {
    FLUID(R.drawable.ic_fluid_icon),
    FLUID_PREVIEW(R.drawable.ic_fluid_preview),
    KEY_TRIAL(R.drawable.ic_key_trial),
    NOTIFICATION(R.drawable.ic_notification),
    WHITELIST(R.drawable.ic_info),
    REFRESH(R.drawable.ic_refresh),
    UNDO(R.drawable.ic_undo),
    WARNING(R.drawable.ic_warning)
}