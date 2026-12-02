package com.studio.skeleton.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.studio.skeleton.R
import kotlinx.serialization.Serializable

interface AppDestination {
    @get:StringRes
    val labelResId: Int
    val selectedIcon: ImageVector
    val unselectedIcon: ImageVector
    val testTag: String
}

@Serializable
data object HomeRoute : AppDestination {
    override val labelResId: Int get() = R.string.nav_home
    override val selectedIcon: ImageVector get() = Icons.Rounded.Home
    override val unselectedIcon: ImageVector get() = Icons.Outlined.Home
    override val testTag: String get() = "nav_home"
}

@Serializable
data object SettingsRoute : AppDestination {
    override val labelResId: Int get() = R.string.nav_settings
    override val selectedIcon: ImageVector get() = Icons.Rounded.Settings
    override val unselectedIcon: ImageVector get() = Icons.Outlined.Settings
    override val testTag: String get() = "nav_settings"
}

@Serializable
data object OnboardingRoute
