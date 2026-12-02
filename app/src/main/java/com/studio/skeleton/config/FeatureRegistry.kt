package com.studio.skeleton.config

import com.studio.skeleton.core.navigation.AppDestination
import com.studio.skeleton.core.navigation.HomeRoute
import com.studio.skeleton.core.navigation.SettingsRoute

object FeatureRegistry {
    val topLevelDestinations: List<AppDestination> = listOf(
        HomeRoute,
        SettingsRoute,
    )

    val destinations: List<AppDestination> = topLevelDestinations
}
