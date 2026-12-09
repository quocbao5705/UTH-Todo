package com.example.uthtodo.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.local.SettingsStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Màn Splash chờ một chút rồi quyết định đi tới đâu. */
class SplashViewModel(
    private val settingsStore: SettingsStore,
    private val isLoggedIn: suspend () -> Boolean = { true },
) : ViewModel() {

    enum class Destination { ONBOARDING, LOGIN, HOME }

    private val _destination = MutableStateFlow<Destination?>(null)
    val destination: StateFlow<Destination?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            delay(1200)
            val settings = settingsStore.current()
            _destination.value = when {
                !settings.onboardingDone -> Destination.ONBOARDING
                !isLoggedIn() -> Destination.LOGIN
                else -> Destination.HOME
            }
        }
    }
}
