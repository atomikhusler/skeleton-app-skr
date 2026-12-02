package com.studio.skeleton.core.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.studio.skeleton.MainActivity
import com.studio.skeleton.R
import com.studio.skeleton.core.ui.haptics.rememberAppHaptics
import com.studio.skeleton.core.ui.theme.AppTheme
import com.studio.skeleton.core.ui.theme.ThemeMode

private const val CardBorderAlpha = 0.25f

class CrashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val darkBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        enableEdgeToEdge(
            statusBarStyle = darkBarStyle,
            navigationBarStyle = darkBarStyle,
        )

        val stackTrace = intent.getStringExtra(EXTRA_STACK_TRACE).orEmpty()

        setContent {
            AppTheme(
                themeMode = ThemeMode.AMOLED_DARK,
                useDynamicColor = false,
            ) {
                CrashRecoveryScreen(
                    stackTrace = stackTrace,
                    onCopyDetails = { details -> copyToClipboard(details) },
                    onRestartApp = { restartApp() },
                )
            }
        }
    }

    private fun copyToClipboard(details: String) {
        val clipboard = getSystemService(ClipboardManager::class.java) ?: return
        val label = getString(R.string.crash_clipboard_label)
        clipboard.setPrimaryClip(ClipData.newPlainText(label, details))
    }

    private fun restartApp() {
        val restartIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(restartIntent)
        finish()
    }

    companion object {
        const val EXTRA_STACK_TRACE: String = "extra_stack_trace"
    }
}

@Composable
private fun CrashRecoveryScreen(
    stackTrace: String,
    onCopyDetails: (String) -> Unit,
    onRestartApp: () -> Unit,
) {
    val haptics = rememberAppHaptics()
    var copied by remember { mutableStateOf(false) }
    val resolvedTrace = stackTrace.ifBlank { stringResource(R.string.crash_no_details) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("crash_recovery_screen"),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = CardBorderAlpha),
                    ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.crash_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = stringResource(R.string.crash_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 96.dp, max = 220.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = CardBorderAlpha),
                    ),
                ) {
                    Text(
                        text = resolvedTrace,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                            .testTag("crash_stack_trace"),
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        haptics.confirm()
                        onRestartApp()
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("crash_restart_button"),
                ) {
                    Text(text = stringResource(R.string.crash_restart_app))
                }

                FilledTonalButton(
                    onClick = {
                        haptics.tap()
                        onCopyDetails(resolvedTrace)
                        copied = true
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("crash_copy_button"),
                ) {
                    Text(
                        text = stringResource(
                            if (copied) {
                                R.string.crash_copied_confirmation
                            } else {
                                R.string.crash_copy_details
                            },
                        ),
                    )
                }
            }
        }
    }
}
