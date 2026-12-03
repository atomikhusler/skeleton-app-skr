package com.studio.skeleton.core.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.studio.skeleton.R

enum class AppAccent(
    val lightPrimary: Color,
    val darkPrimary: Color,
    val swatchColor: Color,
    @StringRes val labelRes: Int,
) {
    OCEAN_BLUE(
        lightPrimary = Color(0xFF4A8BD6),
        darkPrimary = Color(0xFF7CB4F6),
        swatchColor = Color(0xFF4A8BD6),
        labelRes = R.string.settings_accent_ocean_blue,
    ),
    EMERALD_MINT(
        lightPrimary = Color(0xFF10B981),
        darkPrimary = Color(0xFF34D399),
        swatchColor = Color(0xFF10B981),
        labelRes = R.string.settings_accent_emerald_mint,
    ),
    ROYAL_VIOLET(
        lightPrimary = Color(0xFF7C3AED),
        darkPrimary = Color(0xFFA78BFA),
        swatchColor = Color(0xFF7C3AED),
        labelRes = R.string.settings_accent_royal_violet,
    ),
    WARM_CORAL(
        lightPrimary = Color(0xFFF43F5E),
        darkPrimary = Color(0xFFFB7185),
        swatchColor = Color(0xFFF43F5E),
        labelRes = R.string.settings_accent_warm_coral,
    ),
    AMBER_GOLD(
        lightPrimary = Color(0xFFF59E0B),
        darkPrimary = Color(0xFFFBBF24),
        swatchColor = Color(0xFFF59E0B),
        labelRes = R.string.settings_accent_amber_gold,
    ),
    MONOCHROME(
        lightPrimary = Color(0xFF18181B),
        darkPrimary = Color(0xFFF4F4F5),
        swatchColor = Color(0xFF52525B),
        labelRes = R.string.settings_accent_monochrome,
    ),
}

@Immutable
data class SemanticColors(
    val positive: Color,
    val positiveContainer: Color,
    val negative: Color,
    val negativeContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val info: Color,
    val infoContainer: Color,
)

val LightSemanticColors = SemanticColors(
    positive = Color(0xFF047857),
    positiveContainer = Color(0xFFD1FAE5),
    negative = Color(0xFFB91C1C),
    negativeContainer = Color(0xFFFEE2E2),
    warning = Color(0xFFB45309),
    warningContainer = Color(0xFFFEF3C7),
    info = Color(0xFF1D4ED8),
    infoContainer = Color(0xFFDBEAFE),
)

val AmoledDarkSemanticColors = SemanticColors(
    positive = Color(0xFF34D399),
    positiveContainer = Color(0xFF064E3B),
    negative = Color(0xFFF87171),
    negativeContainer = Color(0xFF7F1D1D),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF78350F),
    info = Color(0xFF60A5FA),
    infoContainer = Color(0xFF1E3A8A),
)

val LocalSemanticColors = staticCompositionLocalOf { AmoledDarkSemanticColors }

private val PureBlack = Color(0xFF000000)
private val PureWhite = Color(0xFFFFFFFF)

private val LightNeutralBg = Color(0xFFFAFAFC)
private val LightNeutralCard = Color(0xFFF4F5F8)
private val LightNeutralOnSurface = Color(0xFF111318)
private val LightNeutralOnSurfaceVariant = Color(0xFF44474F)
private val LightNeutralOutline = Color(0xFF74777F)
private val LightNeutralOutlineVariant = Color(0xFFC4C6D0)

private val AmoledNeutralCard = Color(0xFF0E0F12)
private val AmoledNeutralOnSurface = Color(0xFFF2F2F7)
private val AmoledNeutralOnSurfaceVariant = Color(0xFFB8BCC6)
private val AmoledNeutralOutline = Color(0xFF6E727C)
private val AmoledNeutralOutlineVariant = Color(0xFF3A3E47)

fun lightColorSchemeFor(
    accent: AppAccent,
    highContrast: Boolean = false,
): ColorScheme {
    val primary = accent.lightPrimary
    val isMono = accent == AppAccent.MONOCHROME
    val tintSource = if (isMono) Color(0xFF71717A) else primary

    val surfaceLow = lerp(LightNeutralCard, tintSource, 0.03f)
    val surfaceDefault = lerp(LightNeutralCard, tintSource, 0.045f)
    val surfaceHigh = lerp(Color(0xFFECEEF4), tintSource, 0.05f)
    val surfaceHighest = lerp(Color(0xFFE4E7EF), tintSource, 0.05f)

    val primaryContainer = if (isMono) Color(0xFFE4E4E7) else lerp(primary, PureWhite, 0.82f)
    val onPrimaryContainer = if (isMono) Color(0xFF18181B) else lerp(primary, PureBlack, 0.68f)
    val secondary = if (isMono) Color(0xFF3F3F46) else lerp(primary, Color(0xFF334155), 0.35f)
    val secondaryContainer = if (isMono) Color(0xFFE4E4E7) else lerp(secondary, PureWhite, 0.84f)
    val onSecondaryContainer = if (isMono) Color(0xFF18181B) else lerp(secondary, PureBlack, 0.65f)

    return lightColorScheme(
        primary = primary,
        onPrimary = readableOn(primary),
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = readableOn(secondary),
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        background = LightNeutralBg,
        onBackground = if (highContrast) PureBlack else LightNeutralOnSurface,
        surface = LightNeutralBg,
        onSurface = if (highContrast) PureBlack else LightNeutralOnSurface,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = if (highContrast) Color(0xFF1F2229) else LightNeutralOnSurfaceVariant,
        surfaceContainerLowest = PureWhite,
        surfaceContainerLow = surfaceLow,
        surfaceContainer = surfaceDefault,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHighest,
        outline = if (highContrast) Color(0xFF2E3138) else LightNeutralOutline,
        outlineVariant = if (highContrast) Color(0xFF5A5E68) else LightNeutralOutlineVariant,
        error = LightSemanticColors.negative,
        onError = PureWhite,
        errorContainer = LightSemanticColors.negativeContainer,
        onErrorContainer = Color(0xFF450A0A),
    )
}

fun amoledColorSchemeFor(
    accent: AppAccent,
    highContrast: Boolean = false,
): ColorScheme {
    val primary = accent.darkPrimary
    val isMono = accent == AppAccent.MONOCHROME
    val tintSource = if (isMono) Color(0xFFA1A1AA) else primary

    val surfaceLow = lerp(AmoledNeutralCard, tintSource, 0.04f)
    val surfaceDefault = lerp(Color(0xFF14161B), tintSource, 0.06f)
    val surfaceHigh = lerp(Color(0xFF1C1F26), tintSource, 0.08f)
    val surfaceHighest = lerp(Color(0xFF252932), tintSource, 0.10f)

    val primaryContainer = if (isMono) Color(0xFF27272A) else lerp(accent.lightPrimary, PureBlack, 0.62f)
    val onPrimaryContainer = if (isMono) Color(0xFFFAFAFA) else lerp(primary, PureWhite, 0.72f)
    val secondary = if (isMono) Color(0xFFD4D4D8) else lerp(primary, Color(0xFF94A3B8), 0.28f)
    val secondaryContainer = if (isMono) Color(0xFF27272A) else lerp(accent.lightPrimary, PureBlack, 0.70f)
    val onSecondaryContainer = if (isMono) Color(0xFFFAFAFA) else lerp(primary, PureWhite, 0.78f)

    return darkColorScheme(
        primary = primary,
        onPrimary = readableOn(primary),
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = readableOn(secondary),
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        background = PureBlack,
        onBackground = if (highContrast) PureWhite else AmoledNeutralOnSurface,
        surface = PureBlack,
        onSurface = if (highContrast) PureWhite else AmoledNeutralOnSurface,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = if (highContrast) Color(0xFFE2E5EE) else AmoledNeutralOnSurfaceVariant,
        surfaceContainerLowest = PureBlack,
        surfaceContainerLow = surfaceLow,
        surfaceContainer = surfaceDefault,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHighest,
        outline = if (highContrast) Color(0xFFB4B9C6) else AmoledNeutralOutline,
        outlineVariant = if (highContrast) Color(0xFF7B8190) else AmoledNeutralOutlineVariant,
        error = AmoledDarkSemanticColors.negative,
        onError = Color(0xFF450A0A),
        errorContainer = AmoledDarkSemanticColors.negativeContainer,
        onErrorContainer = Color(0xFFFEE2E2),
    ).toTrueAmoled(highContrast)
}

internal fun ColorScheme.toTrueAmoled(highContrast: Boolean): ColorScheme = copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF070709),
    surfaceContainer = Color(0xFF0C0C10),
    surfaceContainerHigh = Color(0xFF14141A),
    surfaceContainerHighest = Color(0xFF1C1C24),
    surfaceVariant = Color(0xFF121217),
    onBackground = if (highContrast) Color(0xFFFFFFFF) else Color(0xFFF2F2F7),
    onSurface = if (highContrast) Color(0xFFFFFFFF) else Color(0xFFF2F2F7),
    onSurfaceVariant = if (highContrast) Color(0xFFE2E5EE) else Color(0xFFA8ADB8),
    outline = if (highContrast) Color(0xFFB4B9C6) else Color(0xFF5A5E68),
    outlineVariant = if (highContrast) Color(0xFF7B8190) else Color(0xFF2A2D36),
)

private fun readableOn(background: Color): Color =
    if (background.luminance() > 0.45f) Color(0xFF0B0D12) else PureWhite
