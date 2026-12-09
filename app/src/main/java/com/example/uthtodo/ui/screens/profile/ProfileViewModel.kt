package com.example.uthtodo.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.auth.AuthRepository
import com.example.uthtodo.data.auth.authErrorMessage
import com.example.uthtodo.domain.model.Task
import com.example.uthtodo.domain.model.TaskStats
import com.example.uthtodo.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserProfile? = null,
    val stats: TaskStats = TaskStats(emptyList()),
    val isCloud: Boolean = false,
)

class ProfileViewModel(
    private val authRepository: AuthRepository,
    tasks: Flow<List<Task>> = flowOf(emptyList()),
    private val onSignedOut: suspend () -> Unit = {},
) : ViewModel() {

    val state: StateFlow<ProfileUiState> =
        combine(authRepository.currentUser, tasks) { user, list ->
            ProfileUiState(user, TaskStats(list), authRepository.isCloud)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState(user = authRepository.currentUser.value))

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    fun consumeMessage() = _message.update { null }

    fun rename(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            authRepository.updateDisplayName(name)
                .onSuccess { _message.value = "Đã cập nhật tên" }
                .onFailure { _message.value = authErrorMessage(it) }
        }
    }

    fun uploadAvatar(bytes: ByteArray?) {
        if (bytes == null) { _message.value = "Không đọc được ảnh"; return }
        _busy.value = true
        viewModelScope.launch {
            authRepository.updateAvatar(bytes)
                .onSuccess { _message.value = "Đã cập nhật ảnh đại diện" }
                .onFailure { _message.value = authErrorMessage(it) }
            _busy.value = false
        }
    }

    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch {
            onSignedOut()
            authRepository.signOut()
            onDone()
        }
    }
}
