package com.studio.skeleton.core.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable

interface AppDestination {
    val route: String

    @get:StringRes
    val labelResId: Int

    val content: @Composable () -> Unit

    companion object {
        const val ROUTE_HOME: String = "home"
    }
}
