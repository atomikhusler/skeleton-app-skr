package com.studio.skeleton.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.studio.skeleton.config.AppConfig
import com.studio.skeleton.config.FeatureRegistry
import com.studio.skeleton.core.app.AppContainer
import com.studio.skeleton.core.ui.motion.AppMotion
import com.studio.skeleton.core.ui.theme.LocalReducedMotion
import com.studio.skeleton.core.ui.theme.ThemeMode
import com.studio.skeleton.features.example.ExampleScreen
import com.studio.skeleton.features.example.ExampleScreenContent
import com.studio.skeleton.features.example.ExampleUiState
import com.studio.skeleton.features.onboarding.OnboardingScreen
import com.studio.skeleton.features.settings.SettingsScreen
import com.studio.skeleton.features.settings.SettingsScreenContent
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    showOnboarding: Boolean = false,
    appContainer: AppContainer? = null,
) {
    val scope = rememberCoroutineScope()
    val reducedMotion = LocalReducedMotion.current
    val defaultTopDestination: Any = FeatureRegistry.topLevelDestinations.firstOrNull() ?: HomeRoute
    val startDestination: Any = if (showOnboarding && AppConfig.enableOnboarding) {
        OnboardingRoute
    } else {
        defaultTopDestination
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = AppMotion.enterTransition(reducedMotion),
        exitTransition = AppMotion.exitTransition(reducedMotion),
        popEnterTransition = AppMotion.popEnterTransition(reducedMotion),
        popExitTransition = AppMotion.popExitTransition(reducedMotion),
    ) {
        composable<OnboardingRoute> {
            OnboardingScreen(
                onComplete = {
                    scope.launch {
                        appContainer?.preferencesStore?.setOnboardingCompleted(true)
                    }
                    navController.navigate(HomeRoute) {
                        popUpTo(OnboardingRoute) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }

        composable<HomeRoute> {
            if (appContainer != null) {
                ExampleScreen(
                    repository = appContainer.exampleRepository,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                ExampleScreenContent(
                    uiState = ExampleUiState.Empty,
                    onAddItem = {},
                    onDeleteItem = {},
                    onRetry = {},
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        composable<SettingsRoute> {
            if (appContainer != null) {
                SettingsScreen(
                    appContainer = appContainer,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                SettingsScreenContent(
                    themeMode = ThemeMode.AMOLED_DARK,
                    useDynamicColor = false,
                    hapticsEnabled = true,
                    lastBackupEpochMs = 0L,
                    currentLanguageTag = null,
                    statusFeedback = null,
                    onThemeSelected = {},
                    onDynamicColorChanged = {},
                    onHapticsChanged = {},
                    onLanguageClick = {},
                    onExportClick = {},
                    onImportClick = {},
                    onSupportClick = {},
                    onPrivacyClick = {},
                    onTermsClick = {},
                    onLicensesClick = {},
                    onFeedbackClick = {},
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
