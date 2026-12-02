package com.studio.skeleton.features.example

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studio.skeleton.R
import com.studio.skeleton.core.data.SampleItem
import com.studio.skeleton.core.ui.components.EmptyStateView
import com.studio.skeleton.core.ui.components.ErrorStateView
import com.studio.skeleton.core.ui.components.LoadingShimmer
import com.studio.skeleton.core.ui.haptics.rememberAppHaptics
import com.studio.skeleton.core.ui.motion.AppMotion
import com.studio.skeleton.core.ui.theme.AppTheme
import com.studio.skeleton.core.ui.theme.ThemeMode
import java.text.DateFormat
import java.util.Date

private val ItemCardShape = RoundedCornerShape(20.dp)
private val FabShape = RoundedCornerShape(18.dp)
private const val CardBorderAlpha = 0.25f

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
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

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
                    modifier = Modifier.fillMaxSize(),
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
                    modifier = Modifier.fillMaxSize(),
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
                    onDeleteItem = { id ->
                        haptics.tap()
                        onDeleteItem(id)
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
                .padding(16.dp)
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
    onDeleteItem: (Long) -> Unit,
) {
    val dateFormatter = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("example_items_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "example_header") {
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
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(
                items = items,
                key = { it.id },
            ) { item ->
                val formattedDate = remember(item.createdAt) {
                    dateFormatter.format(Date(item.createdAt))
                }
                ExampleItemCard(
                    item = item,
                    formattedDate = formattedDate,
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
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = AppMotion.contentSizeSpec)
            .testTag("example_item_card_${item.id}"),
        shape = ItemCardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = CardBorderAlpha),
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
                    style = MaterialTheme.typography.bodySmall,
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

@Composable
private fun AddExampleItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var draftTitle by rememberSaveable { mutableStateOf("") }
    val canSave = draftTitle.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        title = {
            Text(
                text = stringResource(R.string.example_dialog_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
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
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(draftTitle.trim()) },
                enabled = canSave,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("example_dialog_save_button"),
            ) {
                Text(text = stringResource(R.string.example_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("example_dialog_cancel_button"),
            ) {
                Text(text = stringResource(R.string.example_dialog_cancel))
            }
        },
    )
}

@Preview(showBackground = true, name = "Empty - AMOLED")
@Composable
private fun ExampleScreenEmptyPreview() {
    AppTheme(themeMode = ThemeMode.AMOLED_DARK, useDynamicColor = false) {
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
