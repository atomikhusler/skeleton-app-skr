package com.studio.skeleton.core.navigation

import androidx.compose.foundation.layout.Box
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

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    destinations: List<AppDestination> = FeatureRegistry.destinations,
) {
    val startDestination = destinations.firstOrNull()?.route ?: AppDestination.ROUTE_HOME

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        if (destinations.isEmpty()) {
            composable(route = AppDestination.ROUTE_HOME) {
                HomePlaceholderScreen()
            }
        } else {
            destinations.forEach { destination ->
                composable(route = destination.route) {
                    destination.content()
                }
            }
        }
    }
}

@Composable
private fun HomePlaceholderScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("placeholder_app_name"),
        )
    }
}
