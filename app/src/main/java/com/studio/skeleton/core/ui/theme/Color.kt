package com.studio.skeleton.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.core.graphics.toColorInt
import com.studio.skeleton.config.AppConfig

private val PureBlack = Color(0xFF000000)
private val PureWhite = Color(0xFFFFFFFF)
private val DefaultBrandPrimary = Color(0xFF2563EB)
private val DefaultBrandSecondary = Color(0xFF0D9488)

private val BrandPrimary: Color = parseBrandHex(AppConfig.primaryBrandColor, DefaultBrandPrimary)
private val BrandSecondary: Color = parseBrandHex(AppConfig.secondaryBrandColor, DefaultBrandSecondary)

private val LightSurface = Color(0xFFFAFAFC)
private val LightOnSurface = Color(0xFF111318)
private val LightOnSurfaceVariant = Color(0xFF44474F)
private val LightSurfaceContainerLowest = PureWhite
private val LightSurfaceContainerLow = Color(0xFFF3F4F8)
private val LightSurfaceContainer = Color(0xFFEDEFF5)
private val LightSurfaceContainerHigh = Color(0xFFE6E9F0)
private val LightSurfaceContainerHighest = Color(0xFFE0E3EB)
private val LightOutline = Color(0xFF74777F)
private val LightOutlineVariant = Color(0xFFC4C6D0)
private val LightError = Color(0xFFBA1A1A)
private val LightErrorContainer = Color(0xFFFFDAD6)
private val LightOnErrorContainer = Color(0xFF410002)

private val AmoledOnSurface = Color(0xFFF2F2F7)
private val AmoledOnSurfaceVariant = Color(0xFFB8BCC6)
private val AmoledSurfaceContainerLow = Color(0xFF0E0F12)
private val AmoledSurfaceContainer = Color(0xFF15171C)
private val AmoledSurfaceContainerHigh = Color(0xFF1D2026)
private val AmoledSurfaceContainerHighest = Color(0xFF262A32)
private val AmoledOutline = Color(0xFF6E727C)
private val AmoledOutlineVariant = Color(0xFF3A3E47)
private val AmoledError = Color(0xFFFFB4AB)
private val AmoledOnError = Color(0xFF690005)
private val AmoledErrorContainer = Color(0xFF93000A)
private val AmoledOnErrorContainer = Color(0xFFFFDAD6)

internal val LightAppColorScheme: ColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = contrastOn(BrandPrimary),
    primaryContainer = lerp(BrandPrimary, PureWhite, 0.82f),
    onPrimaryContainer = lerp(BrandPrimary, PureBlack, 0.65f),
    secondary = BrandSecondary,
    onSecondary = contrastOn(BrandSecondary),
    secondaryContainer = lerp(BrandSecondary, PureWhite, 0.82f),
    onSecondaryContainer = lerp(BrandSecondary, PureBlack, 0.65f),
    background = LightSurface,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainerHigh,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = PureWhite,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
)

private val AmoledPrimary = lerp(BrandPrimary, PureWhite, 0.35f)
private val AmoledSecondary = lerp(BrandSecondary, PureWhite, 0.35f)

internal val AmoledDarkAppColorScheme: ColorScheme = darkColorScheme(
    primary = AmoledPrimary,
    onPrimary = contrastOn(AmoledPrimary),
    primaryContainer = lerp(BrandPrimary, PureBlack, 0.55f),
    onPrimaryContainer = lerp(BrandPrimary, PureWhite, 0.85f),
    secondary = AmoledSecondary,
    onSecondary = contrastOn(AmoledSecondary),
    secondaryContainer = lerp(BrandSecondary, PureBlack, 0.55f),
    onSecondaryContainer = lerp(BrandSecondary, PureWhite, 0.85f),
    background = PureBlack,
    onBackground = AmoledOnSurface,
    surface = PureBlack,
    onSurface = AmoledOnSurface,
    surfaceVariant = AmoledSurfaceContainerHigh,
    onSurfaceVariant = AmoledOnSurfaceVariant,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = AmoledSurfaceContainerLow,
    surfaceContainer = AmoledSurfaceContainer,
    surfaceContainerHigh = AmoledSurfaceContainerHigh,
    surfaceContainerHighest = AmoledSurfaceContainerHighest,
    outline = AmoledOutline,
    outlineVariant = AmoledOutlineVariant,
    error = AmoledError,
    onError = AmoledOnError,
    errorContainer = AmoledErrorContainer,
    onErrorContainer = AmoledOnErrorContainer,
)

internal fun ColorScheme.withPureAmoledSurface(): ColorScheme = copy(
    background = PureBlack,
    surface = PureBlack,
    surfaceContainerLowest = PureBlack,
)

private fun parseBrandHex(hex: String, fallback: Color): Color =
    runCatching { Color(hex.trim().toColorInt()) }.getOrElse { fallback }

private fun contrastOn(background: Color): Color =
    if (background.luminance() > 0.5f) LightOnSurface else PureWhite
