package com.example.moneyleakai.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/**
 * Material 3 motion tokens (duration + easing) used consistently for screen transitions, item
 * animations, and state-change fades, instead of ad-hoc magic numbers per screen.
 * Durations follow the M3 "emphasized" motion scheme: https://m3.material.io/styles/motion
 */
object MotionTokens {
    const val DURATION_SHORT = 150
    const val DURATION_MEDIUM = 300
    const val DURATION_LONG = 450

    val EmphasizedEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val StandardEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}
