package com.example.moneyleakai.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Brand seed: Teal 700-ish (#0F766E). Roles below are hand-tuned tonal values derived from
 * that seed so the palette stays on-brand even on API < 31 devices where dynamic color
 * (Material You) is unavailable and this static scheme is the fallback.
 */
private val TealPrimary = Color(0xFF0F6B62)
private val TealOnPrimary = Color(0xFFFFFFFF)
private val TealPrimaryContainer = Color(0xFFA3F2E4)
private val TealOnPrimaryContainer = Color(0xFF00201C)

private val SlatSecondary = Color(0xFF4A6360)
private val SlatOnSecondary = Color(0xFFFFFFFF)
private val SlatSecondaryContainer = Color(0xFFCCE8E3)
private val SlatOnSecondaryContainer = Color(0xFF06201D)

private val AmberTertiary = Color(0xFF8C5000)
private val AmberOnTertiary = Color(0xFFFFFFFF)
private val AmberTertiaryContainer = Color(0xFFFFDCB8)
private val AmberOnTertiaryContainer = Color(0xFF2C1600)

private val ErrorRed = Color(0xFFBA1A1A)
private val OnErrorRed = Color(0xFFFFFFFF)
private val ErrorContainer = Color(0xFFFFDAD6)
private val OnErrorContainer = Color(0xFF410002)

val MoneyLeakLightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = TealOnPrimary,
    primaryContainer = TealPrimaryContainer,
    onPrimaryContainer = TealOnPrimaryContainer,
    inversePrimary = Color(0xFF86D5C8),
    secondary = SlatSecondary,
    onSecondary = SlatOnSecondary,
    secondaryContainer = SlatSecondaryContainer,
    onSecondaryContainer = SlatOnSecondaryContainer,
    tertiary = AmberTertiary,
    onTertiary = AmberOnTertiary,
    tertiaryContainer = AmberTertiaryContainer,
    onTertiaryContainer = AmberOnTertiaryContainer,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = Color(0xFFF7FBF9),
    onBackground = Color(0xFF191C1B),
    surface = Color(0xFFF7FBF9),
    onSurface = Color(0xFF191C1B),
    surfaceVariant = Color(0xFFDBE5E1),
    onSurfaceVariant = Color(0xFF3F4946),
    surfaceTint = TealPrimary,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F5F3),
    surfaceContainer = Color(0xFFEBEFED),
    surfaceContainerHigh = Color(0xFFE5EAE7),
    surfaceContainerHighest = Color(0xFFDFE4E1),
    inverseSurface = Color(0xFF2D3130),
    inverseOnSurface = Color(0xFFEFF1EF),
    outline = Color(0xFF6F7976),
    outlineVariant = Color(0xFFBFC9C5),
    scrim = Color(0xFF000000)
)

val MoneyLeakDarkColorScheme = darkColorScheme(
    primary = Color(0xFF86D5C8),
    onPrimary = Color(0xFF00382F),
    primaryContainer = Color(0xFF005045),
    onPrimaryContainer = Color(0xFFA3F2E4),
    inversePrimary = TealPrimary,
    secondary = Color(0xFFB0CCC7),
    onSecondary = Color(0xFF1B3532),
    secondaryContainer = Color(0xFF324B48),
    onSecondaryContainer = Color(0xFFCCE8E3),
    tertiary = Color(0xFFFFB876),
    onTertiary = Color(0xFF4A2900),
    tertiaryContainer = Color(0xFF693C00),
    onTertiaryContainer = Color(0xFFFFDCB8),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F1413),
    onBackground = Color(0xFFDFE4E1),
    surface = Color(0xFF0F1413),
    onSurface = Color(0xFFDFE4E1),
    surfaceVariant = Color(0xFF3F4946),
    onSurfaceVariant = Color(0xFFBFC9C5),
    surfaceTint = Color(0xFF86D5C8),
    surfaceContainerLowest = Color(0xFF0A0F0E),
    surfaceContainerLow = Color(0xFF191C1B),
    surfaceContainer = Color(0xFF1D2120),
    surfaceContainerHigh = Color(0xFF272B2A),
    surfaceContainerHighest = Color(0xFF323635),
    inverseSurface = Color(0xFFDFE4E1),
    inverseOnSurface = Color(0xFF191C1B),
    outline = Color(0xFF899490),
    outlineVariant = Color(0xFF3F4946),
    scrim = Color(0xFF000000)
)

/**
 * Roles Material 3's default ColorScheme doesn't cover: a semantic "success" role for positive
 * feedback (budget safe, save confirmations) and fixed category accents so a category keeps the
 * same identity color across light/dark/dynamic themes instead of shifting with the seed.
 */
data class MoneyLeakExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val categoryFood: Color,
    val categoryGroceries: Color,
    val categoryTravel: Color,
    val categoryShopping: Color,
    val categorySubscription: Color,
    val categoryBills: Color,
    val categoryUncategorized: Color,
    val categoryDefault: Color
)

val LightExtendedColors = MoneyLeakExtendedColors(
    success = Color(0xFF2E7D32),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFC8F5CB),
    onSuccessContainer = Color(0xFF00390E),
    warning = Color(0xFFB05A00),
    onWarning = Color(0xFFFFFFFF),
    warningContainer = Color(0xFFFFDCB8),
    onWarningContainer = Color(0xFF3A2200),
    categoryFood = Color(0xFFE86A17),
    categoryGroceries = Color(0xFF16814A),
    categoryTravel = Color(0xFF2563EB),
    categoryShopping = Color(0xFFC62839),
    categorySubscription = Color(0xFF6D42C7),
    categoryBills = Color(0xFF0F6B62),
    categoryUncategorized = Color(0xFFB05A00),
    categoryDefault = Color(0xFF475569)
)

val DarkExtendedColors = MoneyLeakExtendedColors(
    success = Color(0xFF8FDB94),
    onSuccess = Color(0xFF00390E),
    successContainer = Color(0xFF0C5D22),
    onSuccessContainer = Color(0xFFC8F5CB),
    warning = Color(0xFFFFB876),
    onWarning = Color(0xFF4A2900),
    warningContainer = Color(0xFF693C00),
    onWarningContainer = Color(0xFFFFDCB8),
    categoryFood = Color(0xFFFF9A56),
    categoryGroceries = Color(0xFF6FD69A),
    categoryTravel = Color(0xFF9DBBFF),
    categoryShopping = Color(0xFFFFB3B3),
    categorySubscription = Color(0xFFCBB4FF),
    categoryBills = Color(0xFF86D5C8),
    categoryUncategorized = Color(0xFFFFB876),
    categoryDefault = Color(0xFFB8C4C0)
)
