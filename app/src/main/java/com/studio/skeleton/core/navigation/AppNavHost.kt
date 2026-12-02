package com.studio.skeleton.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.studio.skeleton.R
import com.studio.skeleton.config.FeatureRegistry
import com.studio.skeleton.core.ui.motion.AppMotion

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: Any = FeatureRegistry.topLevelDestinations.firstOrNull() ?: HomeRoute,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = AppMotion.enterTransition,
        exitTransition = AppMotion.exitTransition,
        popEnterTransition = AppMotion.popEnterTransition,
        popExitTransition = AppMotion.popExitTransition,
    ) {
        composable<HomeRoute> {
            DestinationPlaceholderScreen(
                title = stringResource(R.string.nav_home),
                subtitle = stringResource(R.string.home_placeholder_subtitle),
                tag = "home_placeholder_screen",
            )
        }

        composable<SettingsRoute> {
            DestinationPlaceholderScreen(
                title = stringResource(R.string.nav_settings),
                subtitle = stringResource(R.string.settings_placeholder_subtitle),
                tag = "settings_placeholder_screen",
            )
        }
    }
}

@Composable
private fun DestinationPlaceholderScreen(
    title: String,
    subtitle: String,
    tag: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
