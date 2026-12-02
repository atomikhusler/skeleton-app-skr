package com.studio.skeleton.core.ui.haptics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

val LocalHapticsEnabled = compositionLocalOf { true }

@Immutable
class AppHaptics internal constructor(
    private val hapticFeedback: HapticFeedback,
    private val enabled: Boolean,
) {
    fun tap() {
        if (!enabled) return
        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
    }

    fun toggle(checked: Boolean = true) {
        if (!enabled) return
        val type = if (checked) {
            HapticFeedbackType.ToggleOn
        } else {
            HapticFeedbackType.ToggleOff
        }
        hapticFeedback.performHapticFeedback(type)
    }

    fun confirm() {
        if (!enabled) return
        hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
    }
}

@Composable
fun rememberAppHaptics(): AppHaptics {
    val hapticFeedback = LocalHapticFeedback.current
    val enabled = LocalHapticsEnabled.current
    return remember(hapticFeedback, enabled) {
        AppHaptics(
            hapticFeedback = hapticFeedback,
            enabled = enabled,
        )
    }
}
