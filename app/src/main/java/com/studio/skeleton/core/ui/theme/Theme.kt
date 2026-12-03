package com.studio.skeleton.core.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalBorderAlpha = staticCompositionLocalOf { 0.25f }
val LocalReducedMotion = staticCompositionLocalOf { false }

@Composable
fun AppTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    useDynamicColor: Boolean = false,
    accent: AppAccent = AppAccent.OCEAN_BLUE,
    highContrast: Boolean = false,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemInDarkTheme = isSystemInDarkTheme()
    val isDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemInDarkTheme
        ThemeMode.LIGHT -> false
        ThemeMode.AMOLED_DARK -> true
    }

    val context = LocalContext.current
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDarkTheme) {
                dynamicDarkColorScheme(context).toTrueAmoled(highContrast)
            } else {
                dynamicLightColorScheme(context)
            }
        }
        isDarkTheme -> amoledColorSchemeFor(accent = accent, highContrast = highContrast)
        else -> lightColorSchemeFor(accent = accent, highContrast = highContrast)
    }

    val semanticColors = if (isDarkTheme) AmoledDarkSemanticColors else LightSemanticColors
    val borderAlpha = if (highContrast) 0.60f else 0.25f

    val view = LocalView.current
    val systemReducedMotion = remember(context, view.isInEditMode) {
        if (view.isInEditMode) {
            false
        } else {
            runCatching {
                android.provider.Settings.Global.getFloat(
                    context.contentResolver,
                    android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f,
                ) == 0f
            }.getOrDefault(false)
        }
    }
    val backgroundArgb = colorScheme.background.toArgb()
    if (!view.isInEditMode) {
        DisposableEffect(isDarkTheme) {
            val activity = view.context.findActivity()
            if (activity is ComponentActivity) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        AndroidColor.TRANSPARENT,
                        AndroidColor.TRANSPARENT,
                    )
                }
                activity.enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
            }
            activity?.window?.apply {
                setBackgroundDrawable(ColorDrawable(backgroundArgb))
                val insetsController = WindowCompat.getInsetsController(this, view)
                insetsController.isAppearanceLightStatusBars = !isDarkTheme
                insetsController.isAppearanceLightNavigationBars = !isDarkTheme
            }
            onDispose {}
        }
    }

    CompositionLocalProvider(
        LocalSemanticColors provides semanticColors,
        LocalBorderAlpha provides borderAlpha,
        LocalReducedMotion provides (reducedMotion || systemReducedMotion),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
