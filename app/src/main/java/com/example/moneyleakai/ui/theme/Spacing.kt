package com.example.moneyleakai.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 8dp base spacing system. Every screen should pull margins/gaps from here instead of hardcoding
 * dp literals, so spacing stays consistent and a future density change is a one-line edit.
 */
data class Spacing(
    val none: Dp = 0.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val xxl: Dp = 48.dp,
    val screenPadding: Dp = 16.dp,
    val cardPadding: Dp = 16.dp,
    val itemGap: Dp = 12.dp,
    val sectionGap: Dp = 24.dp
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }

/** Minimum accessible touch target per Material accessibility guidance. */
val MinTouchTarget = 48.dp
