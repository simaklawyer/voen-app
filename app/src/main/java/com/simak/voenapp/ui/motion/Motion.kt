package com.simak.voenapp.ui.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween

/**
 * Shared motion tokens for native Compose interactions.
 * Keep repeated navigation and content access immediate.
 */
object VoenMotion {
    val quick = tween<Float>(140, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f))
}
