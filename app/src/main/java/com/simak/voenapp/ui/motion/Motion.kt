package com.simak.voenapp.ui.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

object VoenMotion {
    val enter = tween<Float>(420, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
    val standard = tween<Float>(260, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f))
    val quick = tween<Float>(160, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f))
    val selected = spring<Float>(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow)
}
