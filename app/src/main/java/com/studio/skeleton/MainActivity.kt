package com.studio.skeleton

import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.studio.skeleton.config.AppConfig
import com.studio.skeleton.config.FeatureRegistry
import com.studio.skeleton.core.app.AppContainer
import com.studio.skeleton.core.navigation.AppNavHost
import com.studio.skeleton.core.ui.components.AppScaffold
import com.studio.skeleton.core.ui.haptics.LocalHapticsEnabled
import com.studio.skeleton.core.ui.theme.AppAccent
import com.studio.skeleton.core.ui.theme.AppTheme
import com.studio.skeleton.core.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    private val appContainer: AppContainer
        get() = (application as SkeletonApplication).appContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(
            ColorDrawable(ContextCompat.getColor(this, R.color.splash_background)),
        )
        enableEdgeToEdge()
        setContent {
            val defaultTheme = if (AppConfig.defaultAmoledDark) {
                ThemeMode.AMOLED_DARK
            } else {
                ThemeMode.SYSTEM
            }
            val savedThemeMode by appContainer.preferencesStore.themeMode
                .collectAsStateWithLifecycle(initialValue = defaultTheme)
            val accentColor by appContainer.preferencesStore.accentColor
                .collectAsStateWithLifecycle(initialValue = AppAccent.OCEAN_BLUE)
            val useDynamicColor by appContainer.preferencesStore.useDynamicColor
                .collectAsStateWithLifecycle(initialValue = false)
            val highContrast by appContainer.preferencesStore.highContrast
                .collectAsStateWithLifecycle(initialValue = false)
            val reducedMotion by appContainer.preferencesStore.reducedMotion
                .collectAsStateWithLifecycle(initialValue = false)
            val hapticsEnabled by appContainer.preferencesStore.hapticsEnabled
                .collectAsStateWithLifecycle(initialValue = true)
            val privacyShieldEnabled by appContainer.preferencesStore.privacyShieldEnabled
                .collectAsStateWithLifecycle(initialValue = false)
            val hasCompletedOnboarding by appContainer.preferencesStore.hasCompletedOnboarding
                .collectAsStateWithLifecycle(initialValue = null)
            val isOnline by appContainer.connectivityObserver.isOnline
                .collectAsStateWithLifecycle(initialValue = true)

            LaunchedEffect(privacyShieldEnabled) {
                if (privacyShieldEnabled) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            val systemInDarkTheme = isSystemInDarkTheme()
            val isDarkTheme = when (savedThemeMode) {
                ThemeMode.SYSTEM -> systemInDarkTheme
                ThemeMode.LIGHT -> false
                ThemeMode.AMOLED_DARK -> true
            }

            DisposableEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        scrim = AndroidColor.TRANSPARENT,
                        darkScrim = AndroidColor.TRANSPARENT,
                    )
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
                onDispose {}
            }

            CompositionLocalProvider(LocalHapticsEnabled provides hapticsEnabled) {
                AppTheme(
                    themeMode = savedThemeMode,
                    useDynamicColor = useDynamicColor,
                    accent = accentColor,
                    highContrast = highContrast,
                    reducedMotion = reducedMotion,
                ) {
                    val onboardingDone = hasCompletedOnboarding
                    if (onboardingDone != null) {
                        SkeletonApp(
                            isOffline = !isOnline,
                            showOnboarding = AppConfig.enableOnboarding && !onboardingDone,
                            appContainer = appContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkeletonApp(
    isOffline: Boolean = false,
    showOnboarding: Boolean = false,
    appContainer: AppContainer? = null,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelDestination = FeatureRegistry.topLevelDestinations.any { destination ->
        currentDestination?.hierarchy?.any { it.hasRoute(destination::class) } == true
    }

    AppScaffold(
        isOffline = isOffline,
        destinations = if (isTopLevelDestination) FeatureRegistry.topLevelDestinations else emptyList(),
        currentDestination = currentDestination,
        onDestinationSelected = { destination ->
            navController.navigate(destination) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        },
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            showOnboarding = showOnboarding,
            appContainer = appContainer,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }
}

@Preview(showBackground = true, name = "Light")
@Composable
private fun SkeletonAppLightPreview() {
    AppTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        SkeletonApp()
    }
}

@Preview(showBackground = true, name = "Pure AMOLED Dark")
@Composable
private fun SkeletonAppAmoledPreview() {
    AppTheme(themeMode = ThemeMode.AMOLED_DARK, useDynamicColor = false) {
        SkeletonApp()
    }
}
