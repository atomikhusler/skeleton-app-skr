package com.studio.skeleton.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.studio.skeleton.R
import com.studio.skeleton.core.app.AppContainer
import com.studio.skeleton.core.ui.haptics.rememberAppHaptics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DebugPanel(
    visible: Boolean,
    onDismiss: () -> Unit,
    appContainer: AppContainer,
) {
    if (!visible) return

    val scope = rememberCoroutineScope()
    val haptics = rememberAppHaptics()
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val resetOnboardingDoneText = stringResource(R.string.debug_reset_onboarding_done)
    val wipeDbDoneText = stringResource(R.string.debug_wipe_db_done)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        title = {
            Text(
                text = stringResource(R.string.debug_panel_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("debug_panel_dialog"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.debug_panel_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (!statusMessage.isNullOrBlank()) {
                    Text(
                        text = statusMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("debug_panel_status"),
                    )
                }

                FilledTonalButton(
                    onClick = {
                        haptics.confirm()
                        scope.launch {
                            appContainer.preferencesStore.setOnboardingCompleted(false)
                            statusMessage = resetOnboardingDoneText
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("debug_reset_onboarding_button"),
                ) {
                    Text(text = stringResource(R.string.debug_reset_onboarding))
                }

                FilledTonalButton(
                    onClick = {
                        haptics.confirm()
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                appContainer.sampleItemDao.deleteAll()
                            }
                            statusMessage = wipeDbDoneText
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("debug_wipe_db_button"),
                ) {
                    Text(text = stringResource(R.string.debug_wipe_db))
                }

                Button(
                    onClick = {
                        haptics.confirm()
                        throw RuntimeException("Test crash triggered from DebugPanel")
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("debug_trigger_crash_button"),
                ) {
                    Text(text = stringResource(R.string.debug_trigger_crash))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    haptics.tap()
                    onDismiss()
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("debug_panel_close_button"),
            ) {
                Text(text = stringResource(R.string.settings_dialog_close))
            }
        },
    )
}
