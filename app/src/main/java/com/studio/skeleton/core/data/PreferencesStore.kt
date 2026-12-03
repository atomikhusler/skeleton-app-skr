package com.studio.skeleton.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.studio.skeleton.config.AppConfig
import com.studio.skeleton.core.ui.theme.AppAccent
import com.studio.skeleton.core.ui.theme.ThemeMode
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.skeletonDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "skeleton_preferences",
)

class PreferencesStore(context: Context) {
    private val dataStore: DataStore<Preferences> = context.applicationContext.skeletonDataStore

    private val defaultThemeMode: ThemeMode =
        if (AppConfig.defaultAmoledDark) ThemeMode.AMOLED_DARK else ThemeMode.SYSTEM

    private val safePreferences: Flow<Preferences> = dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }

    val themeMode: Flow<ThemeMode> = safePreferences.map { preferences ->
        val rawValue = preferences[KEY_THEME_MODE]
        rawValue?.let { stored ->
            ThemeMode.entries.firstOrNull { it.name == stored }
        } ?: defaultThemeMode
    }

    val accentColor: Flow<AppAccent> = safePreferences.map { preferences ->
        val rawValue = preferences[KEY_ACCENT_COLOR]
        rawValue?.let { stored ->
            AppAccent.entries.firstOrNull { it.name == stored }
        } ?: AppAccent.OCEAN_BLUE
    }

    val useDynamicColor: Flow<Boolean> = safePreferences.map { preferences ->
        preferences[KEY_USE_DYNAMIC_COLOR] ?: false
    }

    val highContrast: Flow<Boolean> = safePreferences.map { preferences ->
        preferences[KEY_HIGH_CONTRAST] ?: false
    }

    val reducedMotion: Flow<Boolean> = safePreferences.map { preferences ->
        preferences[KEY_REDUCED_MOTION] ?: false
    }

    val hapticsEnabled: Flow<Boolean> = safePreferences.map { preferences ->
        preferences[KEY_HAPTICS_ENABLED] ?: true
    }

    val privacyShieldEnabled: Flow<Boolean> = safePreferences.map { preferences ->
        preferences[KEY_PRIVACY_SHIELD_ENABLED] ?: false
    }

    val hasCompletedOnboarding: Flow<Boolean> = safePreferences.map { preferences ->
        preferences[KEY_HAS_COMPLETED_ONBOARDING] ?: false
    }

    val lastBackupEpochMs: Flow<Long> = safePreferences.map { preferences ->
        preferences[KEY_LAST_BACKUP_EPOCH_MS] ?: 0L
    }

    suspend fun setThemeMode(mode: ThemeMode): SafeResult<Unit> = runSafe {
        dataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = mode.name
        }
    }

    suspend fun setAccentColor(accent: AppAccent): SafeResult<Unit> = runSafe {
        dataStore.edit { preferences ->
            preferences[KEY_ACCENT_COLOR] = accent.name
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean): SafeResult<Unit> = runSafe {
        dataStore.edit { preferences ->
            preferences[KEY_USE_DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun setHighContrast(enabled: Boolean): SafeResult<Unit> = runSafe {
        dataStore.edit { preferences ->
            preferences[KEY_HIGH_CONTRAST] = enabled
        }
    }

    suspend fun setReducedMotion(enabled: Boolean): SafeResult<Unit> = runSafe {
        dataStore.edit { preferences ->
            preferences[KEY_REDUCED_MOTION] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean): SafeResult<Unit> = runSafe {
        dataStore.edit { preferences ->
            preferences[KEY_HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setPrivacyShieldEnabled(enabled: Boolean): SafeResult<Unit> = runSafe {
        dataStore.edit { preferences ->
            preferences[KEY_PRIVACY_SHIELD_ENABLED] = enabled
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean): SafeResult<Unit> = runSafe {
        dataStore.edit { preferences ->
            preferences[KEY_HAS_COMPLETED_ONBOARDING] = completed
        }
    }

    suspend fun setLastBackupEpochMs(epochMs: Long): SafeResult<Unit> = runSafe {
        dataStore.edit { preferences ->
            preferences[KEY_LAST_BACKUP_EPOCH_MS] = epochMs
        }
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_ACCENT_COLOR = stringPreferencesKey("accent_color")
        val KEY_USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val KEY_HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val KEY_REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val KEY_HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val KEY_PRIVACY_SHIELD_ENABLED = booleanPreferencesKey("privacy_shield_enabled")
        val KEY_HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val KEY_LAST_BACKUP_EPOCH_MS = longPreferencesKey("last_backup_epoch_ms")
    }
}
