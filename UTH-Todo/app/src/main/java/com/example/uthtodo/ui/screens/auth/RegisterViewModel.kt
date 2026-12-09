package com.example.uthtodo.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.auth.AuthRepository
import com.example.uthtodo.data.auth.AuthValidator
import com.example.uthtodo.data.auth.authErrorMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirm: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onName(v: String) = _state.update { it.copy(name = v, nameError = null) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, emailError = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, passwordError = null) }
    fun onConfirm(v: String) = _state.update { it.copy(confirm = v, confirmError = null) }
    fun consumeSuccess() = _state.update { it.copy(successMessage = null) }

    fun register() {
        val s = _state.value
        val nameError = if (s.name.isBlank()) "Vui lòng nhập họ tên" else null
        val emailError = AuthValidator.emailError(s.email)
        val passwordError = AuthValidator.passwordError(s.password)
        val confirmError = if (s.confirm != s.password) "Mật khẩu nhập lại không khớp" else null
        if (listOf(nameError, emailError, passwordError, confirmError).any { it != null }) {
            _state.update { it.copy(nameError = nameError, emailError = emailError, passwordError = passwordError, confirmError = confirmError) }
            return
        }
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            authRepository.register(s.name, s.email, s.password)
                .onSuccess { user -> _state.update { it.copy(loading = false, successMessage = "Tạo tài khoản thành công. Chào ${user.displayName}!") } }
                .onFailure { e -> _state.update { it.copy(loading = false, error = authErrorMessage(e)) } }
        }
    }
}
