package com.zaitxcode.hyperfacepass.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.repeatMode
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun FluidPreview(
    enabled: Boolean = false,
    progress: Float = 0f
) {
    if (!enabled) {
        Text(text = "Fluid Cloud disabled")
        return
    }

    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animationSpec = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = repeatMode.Linear
        )
    )

    Canvas(
        modifier = Modifier
            .size(100.dp)
            .rotate(rotation)
    ) {
        drawCircle(
            color = Color(0xFF6200EE),
            radius = 40f,
            style = Stroke(width = 4f)
        )
    }
}

@Composable
fun AnimatedFluidCapsule(
    animatedProgress: Float
) {
    val animatedWidth by animateFloatAsState(
        targetValue = 220f * animatedProgress,
        animationSpec = tween(durationMillis = 500)
    )

    Canvas(
        modifier = Modifier
            .width(animatedWidth.dp)
            .height(40.dp)
    ) {
        drawRRect(
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f),
            color = Color(0xFF6200EE),
            topLeft = Offset.Zero,
            size = Size(animatedWidth, 40f)
        )
    }
}