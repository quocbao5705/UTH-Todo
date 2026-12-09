package com.example.uthtodo.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.firebase.AppAnalytics
import com.example.uthtodo.data.local.SettingsStore
import com.example.uthtodo.data.task.ApiCallLog
import com.example.uthtodo.data.task.DataSource
import com.example.uthtodo.data.task.TaskRepository
import com.example.uthtodo.domain.model.AccentColor
import com.example.uthtodo.domain.model.AppSettings
import com.example.uthtodo.domain.model.ThemeMode
import com.example.uthtodo.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val user: UserProfile? = null,
    val lastApiCall: ApiCallLog? = null,
    val isCloud: Boolean = false,
)

class SettingsViewModel(
    private val settingsStore: SettingsStore,
    user: Flow<UserProfile?>,
    private val taskRepository: TaskRepository,
    private val isCloud: Boolean,
    private val analytics: AppAnalytics,
    private val onDailySummaryChanged: (Boolean) -> Unit,
    private val signOutAction: suspend () -> Unit,
) : ViewModel() {

    val state: StateFlow<SettingsUiState> =
        combine(settingsStore.settings, user, taskRepository.lastApiCall) { s, u, api ->
            SettingsUiState(s, u, api, isCloud)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState(isCloud = isCloud))

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    fun consumeMessage() { _message.value = null }

    fun setTheme(mode: ThemeMode) = launchAndLog("theme", mode.name) { settingsStore.setThemeMode(mode) }
    fun setAccent(accent: AccentColor) = launchAndLog("accent", accent.name) { settingsStore.setAccent(accent) }
    fun setFontScale(scale: Float) = viewModelScope.launch { settingsStore.setFontScale(scale) }
    fun setRemind(v: Boolean) = launchAndLog("remind", v.toString()) { settingsStore.setRemindEnabled(v) }
    fun setSound(v: Boolean) = launchAndLog("sound", v.toString()) { settingsStore.setSoundEnabled(v) }
    fun setDailySummary(v: Boolean) = launchAndLog("daily_summary", v.toString()) {
        settingsStore.setDailySummary(v)
        onDailySummaryChanged(v)
    }

    fun resetSample() {
        viewModelScope.launch {
            _busy.value = true
            val source = taskRepository.resetToSample()
            _busy.value = false
            _message.value = when (source) {
                DataSource.API -> "Đã tải lại dữ liệu mẫu từ API"
                else -> "Không gọi được API, đã dùng dữ liệu mẫu có sẵn"
            }
            analytics.logEvent("reset_sample", mapOf("source" to source.name))
        }
    }

    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch { signOutAction(); onDone() }
    }

    private fun launchAndLog(setting: String, value: String, block: suspend () -> Unit) = viewModelScope.launch {
        block()
        analytics.logEvent("change_setting", mapOf("setting" to setting, "value" to value))
    }
}
