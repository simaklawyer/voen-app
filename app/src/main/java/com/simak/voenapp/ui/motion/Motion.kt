package com.simak.voenapp.ui.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween

/**
 * Shared motion tokens for the native Compose interface.
 *
 * Frequent navigation and card interactions stay short. Longer movement is
 * reserved for infrequent, spatial transitions where it explains a state change.
 */
object VoenMotion {
    val enter = tween<Float>(220, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f))
    val standard = tween<Float>(220, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f))
    val quick = tween<Float>(140, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f))
}
