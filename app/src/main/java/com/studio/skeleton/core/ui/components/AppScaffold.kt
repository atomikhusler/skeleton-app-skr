package com.studio.skeleton.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import com.studio.skeleton.R
import com.studio.skeleton.config.AppConfig
import com.studio.skeleton.config.FeatureRegistry
import com.studio.skeleton.core.navigation.AppDestination
import com.studio.skeleton.core.network.OfflineBanner
import com.studio.skeleton.core.ui.haptics.rememberAppHaptics
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

val LocalSnackbarHostState = staticCompositionLocalOf<SnackbarHostState> {
    error("No SnackbarHostState provided")
}

val LocalTabReselectEvents = staticCompositionLocalOf<SharedFlow<Any>> {
    MutableSharedFlow()
}

val LocalBottomBarClearance = staticCompositionLocalOf { 0.dp }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    modifier: Modifier = Modifier,
    isOffline: Boolean = false,
    destinations: List<AppDestination> = FeatureRegistry.topLevelDestinations,
    currentDestination: NavDestination? = null,
    onDestinationSelected: ((AppDestination) -> Unit)? = null,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val tabReselectEvents = remember { MutableSharedFlow<Any>(extraBufferCapacity = 1) }

    val resolvedSnackbarHost: @Composable () -> Unit = snackbarHost ?: {
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("app_snackbar_host"),
        ) { data ->
            Snackbar(
                snackbarData = data,
                shape = MaterialTheme.shapes.large,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                actionColor = MaterialTheme.colorScheme.primary,
                dismissActionContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    val resolvedBottomBar: @Composable () -> Unit = bottomBar ?: {
        if (destinations.isNotEmpty() && onDestinationSelected != null) {
            FloatingPillBar(
                destinations = destinations,
                currentDestination = currentDestination,
                onDestinationSelected = onDestinationSelected,
                onDestinationReselected = { destination ->
                    tabReselectEvents.tryEmit(destination)
                },
            )
        }
    }

    CompositionLocalProvider(
        LocalSnackbarHostState provides snackbarHostState,
        LocalTabReselectEvents provides tabReselectEvents.asSharedFlow(),
    ) {
        if (AppConfig.enableSideDrawer) {
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            val haptics = rememberAppHaptics()

            val resolvedTopBar: @Composable () -> Unit = topBar ?: {
                TopAppBar(
                    title = { Text(text = stringResource(R.string.app_name)) },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                haptics.tap()
                                scope.launch { drawerState.open() }
                            },
                            modifier = Modifier.testTag("drawer_menu_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = stringResource(R.string.cd_open_navigation_drawer),
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                )
            }

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        drawerContentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                        )
                        destinations.forEach { destination ->
                            val selected = currentDestination
                                ?.hierarchy
                                ?.any { it.hasRoute(destination::class) } == true
                            NavigationDrawerItem(
                                label = { Text(text = stringResource(destination.labelResId)) },
                                selected = selected,
                                onClick = {
                                    haptics.tap()
                                    scope.launch { drawerState.close() }
                                    if (selected) {
                                        tabReselectEvents.tryEmit(destination)
                                    } else {
                                        onDestinationSelected?.invoke(destination)
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) {
                                            destination.selectedIcon
                                        } else {
                                            destination.unselectedIcon
                                        },
                                        contentDescription = null,
                                    )
                                },
                                modifier = Modifier
                                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                                    .testTag("drawer_${destination.testTag}"),
                            )
                        }
                    }
                },
            ) {
                AppScaffoldContent(
                    modifier = modifier,
                    isOffline = isOffline,
                    topBar = resolvedTopBar,
                    bottomBar = resolvedBottomBar,
                    snackbarHost = resolvedSnackbarHost,
                    floatingActionButton = floatingActionButton,
                    content = content,
                )
            }
        } else {
            AppScaffoldContent(
                modifier = modifier,
                isOffline = isOffline,
                topBar = topBar ?: {},
                bottomBar = resolvedBottomBar,
                snackbarHost = resolvedSnackbarHost,
                floatingActionButton = floatingActionButton,
                content = content,
            )
        }
    }
}

@Composable
private fun AppScaffoldContent(
    modifier: Modifier,
    isOffline: Boolean,
    topBar: @Composable () -> Unit,
    bottomBar: @Composable () -> Unit,
    snackbarHost: @Composable () -> Unit,
    floatingActionButton: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        val bottomClearance = innerPadding.calculateBottomPadding()
        val edgeToEdgePadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection),
            top = innerPadding.calculateTopPadding(),
            end = innerPadding.calculateEndPadding(layoutDirection),
            bottom = 0.dp,
        )
        CompositionLocalProvider(LocalBottomBarClearance provides bottomClearance) {
            Box(modifier = Modifier.fillMaxSize()) {
                content(edgeToEdgePadding)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(edgeToEdgePadding)
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    OfflineBanner(isOffline = isOffline)
                }
            }
        }
    }
}
