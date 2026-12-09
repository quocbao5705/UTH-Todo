package com.example.uthtodo.data.local

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.uthtodo.domain.model.AccentColor
import com.example.uthtodo.domain.model.AppSettings
import com.example.uthtodo.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "uth_settings")

/** Lưu cài đặt của người dùng bằng Jetpack DataStore. */
class SettingsStore(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val REMIND = booleanPreferencesKey("remind_enabled")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val DAILY_SUMMARY = booleanPreferencesKey("daily_summary")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val PERMISSIONS_ASKED = booleanPreferencesKey("permissions_asked")
        val READ_NOTIFICATIONS = stringSetPreferencesKey("read_notifications")
        val DISMISSED_NOTIFICATIONS = stringSetPreferencesKey("dismissed_notifications")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            themeMode = p[Keys.THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            accent = p[Keys.ACCENT]?.let { runCatching { AccentColor.valueOf(it) }.getOrNull() } ?: AccentColor.BLUE,
            fontScale = p[Keys.FONT_SCALE] ?: 1f,
            remindEnabled = p[Keys.REMIND] ?: true,
            soundEnabled = p[Keys.SOUND] ?: true,
            dailySummary = p[Keys.DAILY_SUMMARY] ?: false,
            onboardingDone = p[Keys.ONBOARDING_DONE] ?: false,
            permissionsAsked = p[Keys.PERMISSIONS_ASKED] ?: false,
        )
    }

    suspend fun current(): AppSettings = settings.first()

    val readNotificationKeys: Flow<Set<String>> =
        context.dataStore.data.map { it[Keys.READ_NOTIFICATIONS] ?: emptySet() }
    val dismissedNotificationKeys: Flow<Set<String>> =
        context.dataStore.data.map { it[Keys.DISMISSED_NOTIFICATIONS] ?: emptySet() }

    private suspend fun edit(block: (MutablePreferences) -> Unit) {
        context.dataStore.edit { block(it) }
    }

    suspend fun setThemeMode(mode: ThemeMode) = edit { it[Keys.THEME] = mode.name }
    suspend fun setAccent(accent: AccentColor) = edit { it[Keys.ACCENT] = accent.name }
    suspend fun setFontScale(scale: Float) = edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.3f) }
    suspend fun setRemindEnabled(value: Boolean) = edit { it[Keys.REMIND] = value }
    suspend fun setSoundEnabled(value: Boolean) = edit { it[Keys.SOUND] = value }
    suspend fun setDailySummary(value: Boolean) = edit { it[Keys.DAILY_SUMMARY] = value }
    suspend fun setOnboardingDone() = edit { it[Keys.ONBOARDING_DONE] = true }
    suspend fun setPermissionsAsked() = edit { it[Keys.PERMISSIONS_ASKED] = true }

    suspend fun markNotificationsRead(keys: Collection<String>) = edit {
        it[Keys.READ_NOTIFICATIONS] = (it[Keys.READ_NOTIFICATIONS] ?: emptySet()) + keys
    }

    suspend fun dismissNotifications(keys: Collection<String>) = edit {
        it[Keys.DISMISSED_NOTIFICATIONS] = (it[Keys.DISMISSED_NOTIFICATIONS] ?: emptySet()) + keys
    }
}
