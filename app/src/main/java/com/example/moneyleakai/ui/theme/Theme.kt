package com.example.moneyleakai.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext

private val LocalExtendedColors = androidx.compose.runtime.staticCompositionLocalOf { LightExtendedColors }

/**
 * App-wide Material 3 theme.
 *
 * - Uses dynamic (Material You) color on Android 12+ when [dynamicColor] is true, matching the
 *   device wallpaper-derived palette, and falls back to the hand-tuned teal brand scheme on
 *   older devices so the app never looks unbranded.
 * - Publishes [Spacing] and [MoneyLeakExtendedColors] via CompositionLocal so every screen reads
 *   design tokens from `MaterialTheme.spacing` / `MaterialTheme.extendedColors` instead of
 *   hardcoding dp/hex values.
 */
@Composable
fun MoneyLeakTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val useDynamicColor = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme = when {
        useDynamicColor && darkTheme -> dynamicDarkColorScheme(context)
        useDynamicColor && !darkTheme -> dynamicLightColorScheme(context)
        darkTheme -> MoneyLeakDarkColorScheme
        else -> MoneyLeakLightColorScheme
    }

    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(
        LocalSpacing provides Spacing(),
        LocalExtendedColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MoneyLeakTypography,
            shapes = MoneyLeakShapes,
            content = content
        )
    }
}

val MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current

val MaterialTheme.extendedColors: MoneyLeakExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalExtendedColors.current
