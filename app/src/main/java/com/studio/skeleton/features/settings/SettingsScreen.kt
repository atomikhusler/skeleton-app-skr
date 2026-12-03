package com.studio.skeleton.features.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studio.skeleton.BuildConfig
import com.studio.skeleton.R
import com.studio.skeleton.config.AppConfig
import com.studio.skeleton.core.app.AppContainer
import com.studio.skeleton.core.data.SafeResult
import com.studio.skeleton.core.ui.components.LocalBottomBarClearance
import com.studio.skeleton.core.ui.haptics.rememberAppHaptics
import com.studio.skeleton.core.ui.theme.AppAccent
import com.studio.skeleton.core.ui.theme.AppTheme
import com.studio.skeleton.core.ui.theme.LocalBorderAlpha
import com.studio.skeleton.core.ui.theme.ThemeMode
import com.studio.skeleton.debug.DebugPanel
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.launch

private const val DefaultBackupFilename = "skeleton-backup.json"
private const val DebugPanelTapThreshold = 7

@Immutable
private data class LegalDialogState(
    val title: String,
    val body: String,
    val externalUrl: String?,
)

@Composable
fun SettingsScreen(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
) {
    val preferencesStore = appContainer.preferencesStore
    val backupManager = appContainer.backupManager
    val defaultTheme = if (AppConfig.defaultAmoledDark) ThemeMode.AMOLED_DARK else ThemeMode.SYSTEM
    val themeMode by preferencesStore.themeMode
        .collectAsStateWithLifecycle(initialValue = defaultTheme)
    val accentColor by preferencesStore.accentColor
        .collectAsStateWithLifecycle(initialValue = AppAccent.OCEAN_BLUE)
    val useDynamicColor by preferencesStore.useDynamicColor
        .collectAsStateWithLifecycle(initialValue = false)
    val highContrast by preferencesStore.highContrast
        .collectAsStateWithLifecycle(initialValue = false)
    val reducedMotion by preferencesStore.reducedMotion
        .collectAsStateWithLifecycle(initialValue = false)
    val hapticsEnabled by preferencesStore.hapticsEnabled
        .collectAsStateWithLifecycle(initialValue = true)
    val privacyShieldEnabled by preferencesStore.privacyShieldEnabled
        .collectAsStateWithLifecycle(initialValue = false)
    val lastBackupEpochMs by preferencesStore.lastBackupEpochMs
        .collectAsStateWithLifecycle(initialValue = 0L)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberAppHaptics()

    var statusFeedback by remember { mutableStateOf<String?>(null) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var versionTapCount by remember { mutableIntStateOf(0) }
    var showDebugPanel by remember { mutableStateOf(false) }
    var currentLanguageTag by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                readCurrentLanguageTag(context)
            } else {
                null
            },
        )
    }
    var activeLegalDialog by remember { mutableStateOf<LegalDialogState?>(null) }

    val exportSuccessText = stringResource(R.string.settings_backup_export_success)
    val exportErrorText = stringResource(R.string.settings_backup_export_error)
    val importSuccessText = stringResource(R.string.settings_backup_import_success)
    val importErrorText = stringResource(R.string.settings_backup_import_error)
    val noEmailAppText = stringResource(R.string.settings_feedback_no_email_app)

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                when (backupManager.exportToUri(uri)) {
                    is SafeResult.Success -> {
                        preferencesStore.setLastBackupEpochMs(System.currentTimeMillis())
                        haptics.confirm()
                        statusFeedback = exportSuccessText
                    }
                    is SafeResult.Error -> {
                        statusFeedback = exportErrorText
                    }
                    SafeResult.Loading -> Unit
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            pendingImportUri = uri
        }
    }

    SettingsScreenContent(
        themeMode = themeMode,
        accentColor = accentColor,
        useDynamicColor = useDynamicColor,
        highContrast = highContrast,
        reducedMotion = reducedMotion,
        hapticsEnabled = hapticsEnabled,
        privacyShieldEnabled = privacyShieldEnabled,
        lastBackupEpochMs = lastBackupEpochMs,
        currentLanguageTag = currentLanguageTag,
        statusFeedback = statusFeedback,
        onThemeSelected = { selected ->
            haptics.tap()
            scope.launch { preferencesStore.setThemeMode(selected) }
        },
        onAccentSelected = { selectedAccent ->
            haptics.tap()
            scope.launch {
                preferencesStore.setAccentColor(selectedAccent)
                preferencesStore.setUseDynamicColor(false)
            }
        },
        onDynamicColorChanged = { enabled ->
            haptics.toggle(enabled)
            scope.launch { preferencesStore.setUseDynamicColor(enabled) }
        },
        onHighContrastChanged = { enabled ->
            haptics.toggle(enabled)
            scope.launch { preferencesStore.setHighContrast(enabled) }
        },
        onReducedMotionChanged = { enabled ->
            haptics.toggle(enabled)
            scope.launch { preferencesStore.setReducedMotion(enabled) }
        },
        onHapticsChanged = { enabled ->
            haptics.toggle(enabled)
            scope.launch { preferencesStore.setHapticsEnabled(enabled) }
        },
        onPrivacyShieldChanged = { enabled ->
            haptics.toggle(enabled)
            scope.launch { preferencesStore.setPrivacyShieldEnabled(enabled) }
        },
        onLanguageClick = {
            haptics.tap()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                currentLanguageTag = readCurrentLanguageTag(context)
                showLanguageDialog = true
            } else {
                openAppSystemSettings(context)
            }
        },
        onExportClick = {
            haptics.tap()
            exportLauncher.launch(DefaultBackupFilename)
        },
        onImportClick = {
            haptics.tap()
            importLauncher.launch(arrayOf("application/json", "text/plain"))
        },
        onSupportClick = {
            haptics.tap()
            if (AppConfig.donationUrl.isNotBlank()) {
                openExternalUrl(context, AppConfig.donationUrl)
            } else {
                activeLegalDialog = LegalDialogState(
                    title = context.getString(R.string.settings_support_dialog_title),
                    body = context.getString(R.string.settings_support_not_configured),
                    externalUrl = null,
                )
            }
        },
        onPrivacyClick = {
            haptics.tap()
            activeLegalDialog = LegalDialogState(
                title = context.getString(R.string.settings_privacy_policy),
                body = context.getString(R.string.settings_privacy_policy_body),
                externalUrl = AppConfig.privacyPolicyUrl.ifBlank { null },
            )
        },
        onTermsClick = {
            haptics.tap()
            activeLegalDialog = LegalDialogState(
                title = context.getString(R.string.settings_terms),
                body = context.getString(R.string.settings_terms_body),
                externalUrl = AppConfig.termsUrl.ifBlank { null },
            )
        },
        onLicensesClick = {
            haptics.tap()
            activeLegalDialog = LegalDialogState(
                title = context.getString(R.string.settings_licenses),
                body = context.getString(R.string.settings_licenses_body),
                externalUrl = AppConfig.sourceRepoUrl.ifBlank { null },
            )
        },
        onFeedbackClick = {
            haptics.tap()
            val launched = launchFeedbackEmail(context)
            if (!launched) {
                statusFeedback = noEmailAppText
            }
        },
        onVersionTap = {
            val nextCount = versionTapCount + 1
            if (nextCount >= DebugPanelTapThreshold) {
                versionTapCount = 0
                haptics.confirm()
                showDebugPanel = true
            } else {
                versionTapCount = nextCount
                haptics.tap()
            }
        },
        modifier = modifier,
    )

    DebugPanel(
        visible = showDebugPanel,
        onDismiss = { showDebugPanel = false },
        appContainer = appContainer,
    )

    if (showLanguageDialog && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        LanguagePickerDialog(
            selectedTag = currentLanguageTag,
            onSelect = { tag ->
                haptics.confirm()
                applyLanguageTag(context, tag)
                currentLanguageTag = tag
                showLanguageDialog = false
            },
            onDismiss = {
                haptics.tap()
                showLanguageDialog = false
            },
        )
    }

    val uriToImport = pendingImportUri
    if (uriToImport != null) {
        ImportConfirmationDialog(
            onConfirm = {
                pendingImportUri = null
                scope.launch {
                    when (backupManager.importFromUri(uriToImport)) {
                        is SafeResult.Success -> {
                            haptics.confirm()
                            statusFeedback = importSuccessText
                        }
                        is SafeResult.Error -> {
                            statusFeedback = importErrorText
                        }
                        SafeResult.Loading -> Unit
                    }
                }
            },
            onDismiss = {
                haptics.tap()
                pendingImportUri = null
            },
        )
    }

    val legalDialog = activeLegalDialog
    if (legalDialog != null) {
        LegalInfoDialog(
            title = legalDialog.title,
            body = legalDialog.body,
            externalUrl = legalDialog.externalUrl,
            onOpenUrl = { url ->
                haptics.tap()
                openExternalUrl(context, url)
            },
            onDismiss = {
                haptics.tap()
                activeLegalDialog = null
            },
        )
    }
}

@Composable
internal fun SettingsScreenContent(
    themeMode: ThemeMode,
    accentColor: AppAccent = AppAccent.OCEAN_BLUE,
    useDynamicColor: Boolean,
    highContrast: Boolean = false,
    reducedMotion: Boolean = false,
    hapticsEnabled: Boolean,
    privacyShieldEnabled: Boolean = false,
    lastBackupEpochMs: Long,
    currentLanguageTag: String?,
    statusFeedback: String?,
    onThemeSelected: (ThemeMode) -> Unit,
    onAccentSelected: (AppAccent) -> Unit = {},
    onDynamicColorChanged: (Boolean) -> Unit,
    onHighContrastChanged: (Boolean) -> Unit = {},
    onReducedMotionChanged: (Boolean) -> Unit = {},
    onHapticsChanged: (Boolean) -> Unit,
    onPrivacyShieldChanged: (Boolean) -> Unit = {},
    onLanguageClick: () -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    onSupportClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onTermsClick: () -> Unit,
    onLicensesClick: () -> Unit,
    onFeedbackClick: () -> Unit,
    onVersionTap: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val borderAlpha = LocalBorderAlpha.current
    val bottomBarClearance = LocalBottomBarClearance.current
    val dynamicColorSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val dateFormatter = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }
    val lastBackupLabel = if (lastBackupEpochMs <= 0L) {
        stringResource(R.string.settings_backup_last_never)
    } else {
        val formatted = remember(lastBackupEpochMs) { dateFormatter.format(Date(lastBackupEpochMs)) }
        stringResource(R.string.settings_backup_last_format, formatted)
    }

    val languageSubtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val matched = SupportedLanguages.firstOrNull { it.tag == currentLanguageTag }
        stringResource(matched?.labelRes ?: R.string.settings_language_system)
    } else {
        stringResource(R.string.settings_language_system_subtitle)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = bottomBarClearance + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "settings_header") {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                )
            }

            if (!statusFeedback.isNullOrBlank()) {
                item(key = "settings_feedback_banner") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_status_banner"),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = borderAlpha),
                        ),
                    ) {
                        Text(
                            text = statusFeedback,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                }
            }

            item(key = "section_appearance") {
                SettingsSectionGroup(title = stringResource(R.string.settings_section_appearance)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_theme_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        val options = ThemeMode.entries
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_theme_selector"),
                        ) {
                            options.forEachIndexed { index, mode ->
                                val labelRes = when (mode) {
                                    ThemeMode.SYSTEM -> R.string.settings_theme_system
                                    ThemeMode.LIGHT -> R.string.settings_theme_light
                                    ThemeMode.AMOLED_DARK -> R.string.settings_theme_amoled
                                }
                                SegmentedButton(
                                    selected = themeMode == mode,
                                    onClick = { onThemeSelected(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = options.size,
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_theme_${mode.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = stringResource(labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    SettingsDivider()

                    AccentSwatchPicker(
                        selectedAccent = accentColor,
                        isDynamicColorActive = useDynamicColor && dynamicColorSupported,
                        onAccentSelected = onAccentSelected,
                    )

                    SettingsDivider()

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_dynamic_color_title),
                        subtitle = stringResource(
                            if (dynamicColorSupported) {
                                R.string.settings_dynamic_color_subtitle
                            } else {
                                R.string.settings_dynamic_color_unavailable
                            },
                        ),
                        checked = useDynamicColor && dynamicColorSupported,
                        enabled = dynamicColorSupported,
                        onCheckedChange = onDynamicColorChanged,
                        tag = "settings_dynamic_color_switch",
                    )

                    SettingsDivider()

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_high_contrast_title),
                        subtitle = stringResource(R.string.settings_high_contrast_subtitle),
                        checked = highContrast,
                        enabled = true,
                        onCheckedChange = onHighContrastChanged,
                        tag = "settings_high_contrast_switch",
                    )

                    SettingsDivider()

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_reduced_motion_title),
                        subtitle = stringResource(R.string.settings_reduced_motion_subtitle),
                        checked = reducedMotion,
                        enabled = true,
                        onCheckedChange = onReducedMotionChanged,
                        tag = "settings_reduced_motion_switch",
                    )

                    SettingsDivider()

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_haptics_title),
                        subtitle = stringResource(R.string.settings_haptics_subtitle),
                        checked = hapticsEnabled,
                        enabled = true,
                        onCheckedChange = onHapticsChanged,
                        tag = "settings_haptics_switch",
                    )

                    SettingsDivider()

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_privacy_shield_title),
                        subtitle = stringResource(R.string.settings_privacy_shield_subtitle),
                        checked = privacyShieldEnabled,
                        enabled = true,
                        onCheckedChange = onPrivacyShieldChanged,
                        tag = "settings_privacy_shield_switch",
                    )
                }
            }

            item(key = "section_language") {
                SettingsSectionGroup(title = stringResource(R.string.settings_section_language)) {
                    SettingsActionRow(
                        title = stringResource(R.string.settings_language_title),
                        subtitle = languageSubtitle,
                        onClick = onLanguageClick,
                        tag = "settings_language_row",
                    )
                }
            }

            item(key = "section_backup") {
                SettingsSectionGroup(title = stringResource(R.string.settings_section_backup)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = lastBackupLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("settings_last_backup_text"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onExportClick,
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_export_json_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.settings_backup_export),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            FilledTonalButton(
                                onClick = onImportClick,
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_import_json_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.settings_backup_import),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "section_about") {
                SettingsSectionGroup(title = stringResource(R.string.settings_section_about)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = AppConfig.developerName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = AppConfig.developerTagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FilledTonalButton(
                            onClick = onSupportClick,
                            shape = CircleShape,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .heightIn(min = 48.dp)
                                .testTag("settings_support_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.settings_support_button))
                        }
                    }

                    SettingsDivider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onVersionTap)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("settings_version_row"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_version_format, BuildConfig.VERSION_NAME),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    SettingsDivider()

                    SettingsActionRow(
                        title = stringResource(R.string.settings_privacy_policy),
                        leadingIcon = Icons.Rounded.Lock,
                        onClick = onPrivacyClick,
                        tag = "settings_privacy_row",
                    )

                    SettingsDivider()

                    SettingsActionRow(
                        title = stringResource(R.string.settings_terms),
                        leadingIcon = Icons.Rounded.Info,
                        onClick = onTermsClick,
                        tag = "settings_terms_row",
                    )

                    SettingsDivider()

                    SettingsActionRow(
                        title = stringResource(R.string.settings_licenses),
                        leadingIcon = Icons.Rounded.Info,
                        onClick = onLicensesClick,
                        tag = "settings_licenses_row",
                    )

                    SettingsDivider()

                    SettingsActionRow(
                        title = stringResource(R.string.settings_send_feedback),
                        subtitle = stringResource(R.string.settings_send_feedback_subtitle),
                        leadingIcon = Icons.Rounded.Email,
                        onClick = onFeedbackClick,
                        tag = "settings_feedback_row",
                    )
                }
            }
        }
    }
}

@Composable
private fun AccentSwatchPicker(
    selectedAccent: AppAccent,
    isDynamicColorActive: Boolean,
    onAccentSelected: (AppAccent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_accent_color_label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .testTag("settings_accent_swatch_row"),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(
                items = AppAccent.entries,
                key = { it.name },
            ) { accent ->
                val isSelected = !isDynamicColorActive && selectedAccent == accent
                val label = stringResource(accent.labelRes)
                val checkTint = if (accent.swatchColor.luminance() > 0.5f) {
                    Color(0xFF0B0D12)
                } else {
                    Color.White
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .selectable(
                            selected = isSelected,
                            onClick = { onAccentSelected(accent) },
                            role = Role.RadioButton,
                        )
                        .semantics { contentDescription = label }
                        .testTag("settings_accent_${accent.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        shape = CircleShape,
                                    )
                                } else {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(
                                            alpha = LocalBorderAlpha.current,
                                        ),
                                        shape = CircleShape,
                                    )
                                },
                            )
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(accent.swatchColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = checkTint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val borderAlpha = LocalBorderAlpha.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = borderAlpha),
            ),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content,
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(tag),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    onClick: () -> Unit,
    tag: String,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(tag),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = LocalBorderAlpha.current),
    )
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

private fun openAppSystemSettings(context: Context) {
    runCatching {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

private fun launchFeedbackEmail(context: Context): Boolean {
    val deviceModel = listOf(Build.MANUFACTURER, Build.MODEL)
        .filter { it.isNotBlank() }
        .joinToString(" ")
    val subject = context.getString(
        R.string.settings_feedback_subject,
        AppConfig.appName,
        BuildConfig.VERSION_NAME,
    )
    val body = context.getString(
        R.string.settings_feedback_body,
        BuildConfig.VERSION_NAME,
        Build.VERSION.RELEASE,
        Build.VERSION.SDK_INT,
        deviceModel,
    )
    val mailtoUri = Uri.parse(
        "mailto:${Uri.encode(AppConfig.supportEmail)}" +
            "?subject=${Uri.encode(subject)}" +
            "&body=${Uri.encode(body)}",
    )
    val intent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return runCatching {
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

@Preview(showBackground = true, name = "Settings - AMOLED")
@Composable
private fun SettingsAmoledPreview() {
    AppTheme(themeMode = ThemeMode.AMOLED_DARK, useDynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsScreenContent(
                themeMode = ThemeMode.AMOLED_DARK,
                accentColor = AppAccent.OCEAN_BLUE,
                useDynamicColor = false,
                highContrast = false,
                reducedMotion = false,
                hapticsEnabled = true,
                lastBackupEpochMs = 0L,
                currentLanguageTag = null,
                statusFeedback = null,
                onThemeSelected = {},
                onAccentSelected = {},
                onDynamicColorChanged = {},
                onHighContrastChanged = {},
                onReducedMotionChanged = {},
                onHapticsChanged = {},
                onLanguageClick = {},
                onExportClick = {},
                onImportClick = {},
                onSupportClick = {},
                onPrivacyClick = {},
                onTermsClick = {},
                onLicensesClick = {},
                onFeedbackClick = {},
            )
        }
    }
}
