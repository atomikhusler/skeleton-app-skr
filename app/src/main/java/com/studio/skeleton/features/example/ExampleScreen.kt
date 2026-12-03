package com.studio.skeleton.features.example

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studio.skeleton.R
import com.studio.skeleton.core.data.SampleItem
import com.studio.skeleton.core.navigation.HomeRoute
import com.studio.skeleton.core.ui.components.AppBottomSheet
import com.studio.skeleton.core.ui.components.EmptyStateView
import com.studio.skeleton.core.ui.components.ErrorStateView
import com.studio.skeleton.core.ui.components.LoadingShimmer
import com.studio.skeleton.core.ui.components.LocalBottomBarClearance
import com.studio.skeleton.core.ui.components.LocalSnackbarHostState
import com.studio.skeleton.core.ui.components.LocalTabReselectEvents
import com.studio.skeleton.core.ui.haptics.rememberAppHaptics
import com.studio.skeleton.core.ui.theme.AppTheme
import com.studio.skeleton.core.ui.theme.LocalBorderAlpha
import com.studio.skeleton.core.ui.theme.LocalReducedMotion
import com.studio.skeleton.core.ui.theme.ThemeMode
import com.studio.skeleton.core.ui.theme.tabularNumbers
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.launch

private val FabShape = RoundedCornerShape(18.dp)

@Composable
fun ExampleScreen(
    repository: ExampleRepository,
    modifier: Modifier = Modifier,
) {
    val factory = remember(repository) { ExampleViewModel.factory(repository) }
    val viewModel: ExampleViewModel = viewModel(factory = factory)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExampleScreenContent(
        uiState = uiState,
        onAddItem = viewModel::addItem,
        onDeleteItem = viewModel::deleteItem,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@Composable
internal fun ExampleScreenContent(
    uiState: ExampleUiState,
    onAddItem: (String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberAppHaptics()
    val snackbarHostState = LocalSnackbarHostState.current
    val tabReselectEvents = LocalTabReselectEvents.current
    val reducedMotion = LocalReducedMotion.current
    val bottomBarClearance = LocalBottomBarClearance.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    val itemDeletedMessage = stringResource(R.string.example_item_deleted)

    LaunchedEffect(tabReselectEvents, listState, reducedMotion) {
        tabReselectEvents.collect { route ->
            if (route == HomeRoute &&
                (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0)
            ) {
                if (reducedMotion) {
                    listState.scrollToItem(0)
                } else {
                    listState.animateScrollToItem(0)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("example_screen"),
    ) {
        when (uiState) {
            ExampleUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 16.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    LoadingShimmer()
                }
            }

            ExampleUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = bottomBarClearance),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyStateView(
                        title = stringResource(R.string.example_empty_title),
                        subtitle = stringResource(R.string.example_empty_subtitle),
                        actionLabel = stringResource(R.string.example_add_action),
                        onAction = { showAddDialog = true },
                    )
                }
            }

            is ExampleUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = bottomBarClearance),
                    contentAlignment = Alignment.Center,
                ) {
                    ErrorStateView(
                        message = uiState.message,
                        onRetry = onRetry,
                    )
                }
            }

            is ExampleUiState.Content -> {
                ExampleItemList(
                    items = uiState.items,
                    listState = listState,
                    bottomBarClearance = bottomBarClearance,
                    onDeleteItem = { id ->
                        haptics.tap()
                        onDeleteItem(id)
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                message = itemDeletedMessage,
                                duration = SnackbarDuration.Short,
                            )
                        }
                    },
                )
            }
        }

        FloatingActionButton(
            onClick = {
                haptics.tap()
                showAddDialog = true
            },
            shape = FabShape,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = bottomBarClearance + 16.dp)
                .testTag("example_add_fab"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_item),
            )
        }
    }

    if (showAddDialog) {
        AddExampleItemDialog(
            onDismiss = {
                haptics.tap()
                showAddDialog = false
            },
            onConfirm = { title ->
                haptics.confirm()
                onAddItem(title)
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun ExampleItemList(
    items: List<SampleItem>,
    listState: LazyListState,
    bottomBarClearance: Dp,
    onDeleteItem: (Long) -> Unit,
) {
    val dateFormatter = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }
    val borderAlpha = LocalBorderAlpha.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("example_items_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = bottomBarClearance + 88.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(
                key = "example_header",
                contentType = "header",
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.example_screen_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.example_items_count, items.size),
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(
                items = items,
                key = { it.id },
                contentType = { "sample_item" },
            ) { item ->
                val formattedDate = remember(item.createdAt) {
                    dateFormatter.format(Date(item.createdAt))
                }
                ExampleItemCard(
                    item = item,
                    formattedDate = formattedDate,
                    borderAlpha = borderAlpha,
                    onDelete = { onDeleteItem(item.id) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Composable
private fun ExampleItemCard(
    item: SampleItem,
    formattedDate: String,
    borderAlpha: Float,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("example_item_card_${item.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = borderAlpha),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("example_delete_button_${item.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.cd_delete_item, item.title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExampleItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var draftTitle by rememberSaveable { mutableStateOf("") }
    val canSave = draftTitle.trim().isNotEmpty()

    AppBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.example_dialog_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            OutlinedTextField(
                value = draftTitle,
                onValueChange = { draftTitle = it },
                singleLine = true,
                label = { Text(text = stringResource(R.string.example_dialog_input_label)) },
                placeholder = { Text(text = stringResource(R.string.example_dialog_input_placeholder)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("example_item_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("example_dialog_cancel_button"),
                ) {
                    Text(text = stringResource(R.string.example_dialog_cancel))
                }
                Button(
                    onClick = { onConfirm(draftTitle.trim()) },
                    enabled = canSave,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("example_dialog_save_button"),
                ) {
                    Text(text = stringResource(R.string.example_dialog_confirm))
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Empty - AMOLED")
@Composable
private fun ExampleScreenEmptyPreview() {
    AppTheme(themeMode = ThemeMode.AMOLED_DARK, useDynamicColor = false) {
        CompositionLocalProvider(
            LocalSnackbarHostState provides remember { SnackbarHostState() },
        ) {
            Surface(color = MaterialTheme.colorScheme.background) {
                ExampleScreenContent(
                    uiState = ExampleUiState.Empty,
                    onAddItem = {},
                    onDeleteItem = {},
                    onRetry = {},
                )
            }
        }
    }
}
