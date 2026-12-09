package com.example.uthtodo.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.local.SettingsStore
import com.example.uthtodo.domain.model.OnboardingPage
import kotlinx.coroutines.launch

class OnboardingViewModel(private val settingsStore: SettingsStore) : ViewModel() {

    /** Dữ liệu các trang lấy từ lớp [OnboardingPage] (OOP), không viết cứng trong giao diện. */
    val pages: List<OnboardingPage> = OnboardingPage.pages

    fun finish(onDone: () -> Unit) {
        viewModelScope.launch {
            settingsStore.setOnboardingDone()
            onDone()
        }
    }
}
