package com.studio.skeleton.features.settings

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.studio.skeleton.R

@Immutable
internal data class LanguageOption(
    val tag: String?,
    @StringRes val labelRes: Int,
)

internal val SupportedLanguages: List<LanguageOption> = listOf(
    LanguageOption(tag = null, labelRes = R.string.settings_language_system),
    LanguageOption(tag = "en", labelRes = R.string.settings_language_english),
    LanguageOption(tag = "hi", labelRes = R.string.settings_language_hindi),
    LanguageOption(tag = "or", labelRes = R.string.settings_language_odia),
)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun readCurrentLanguageTag(context: Context): String? {
    val localeManager = context.getSystemService(LocaleManager::class.java) ?: return null
    val locales = localeManager.applicationLocales
    return if (locales.isEmpty) null else locales[0]?.language
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun applyLanguageTag(context: Context, languageTag: String?) {
    val localeManager = context.getSystemService(LocaleManager::class.java) ?: return
    localeManager.applicationLocales = if (languageTag.isNullOrBlank()) {
        LocaleList.getEmptyLocaleList()
    } else {
        LocaleList.forLanguageTags(languageTag)
    }
}

@Composable
internal fun LanguagePickerDialog(
    selectedTag: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        title = {
            Text(
                text = stringResource(R.string.settings_language_dialog_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SupportedLanguages.forEach { option ->
                    val isSelected = option.tag == selectedTag
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .selectable(
                                selected = isSelected,
                                onClick = { onSelect(option.tag) },
                                role = Role.RadioButton,
                            )
                            .padding(horizontal = 8.dp)
                            .testTag("language_option_${option.tag ?: "system"}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null,
                        )
                        Text(
                            text = stringResource(option.labelRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("language_dialog_close_button"),
            ) {
                Text(text = stringResource(R.string.settings_dialog_close))
            }
        },
    )
}

@Composable
internal fun ImportConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        title = {
            Text(
                text = stringResource(R.string.settings_import_confirm_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.settings_import_confirm_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("settings_import_confirm_button"),
            ) {
                Text(text = stringResource(R.string.settings_import_confirm_action))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("settings_import_cancel_button"),
            ) {
                Text(text = stringResource(R.string.settings_dialog_cancel))
            }
        },
    )
}

@Composable
internal fun LegalInfoDialog(
    title: String,
    body: String,
    externalUrl: String?,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.verticalScroll(rememberScrollState()),
            )
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("legal_dialog_close_button"),
            ) {
                Text(text = stringResource(R.string.settings_dialog_close))
            }
        },
        dismissButton = if (!externalUrl.isNullOrBlank()) {
            {
                TextButton(
                    onClick = { onOpenUrl(externalUrl) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("legal_dialog_open_link_button"),
                ) {
                    Text(text = stringResource(R.string.settings_open_link))
                }
            }
        } else {
            null
        },
    )
}
