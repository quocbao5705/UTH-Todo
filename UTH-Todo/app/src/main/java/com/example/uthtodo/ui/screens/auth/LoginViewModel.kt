package com.example.uthtodo.ui.screens.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.auth.AuthRepository
import com.example.uthtodo.data.auth.AuthValidator
import com.example.uthtodo.data.auth.authErrorMessage
import com.example.uthtodo.domain.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LoginMethod { EMAIL, GOOGLE, GUEST }

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val showEmailForm: Boolean = false,
    val loading: LoginMethod? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    /** Lỗi đăng nhập -> màn hình hiện thông báo lỗi. */
    val error: String? = null,
    /** Thông báo lỗi dạng Toast, chỉ hiện 1 lần (dòng [error] thì vẫn giữ trên màn hình). */
    val errorToast: String? = null,
    /** Đăng nhập thành công -> màn hình hiện thông báo và vào Trang chủ. */
    val successMessage: String? = null,
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val onLoggedIn: (UserProfile, LoginMethod) -> Unit = { _, _ -> },
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    val isCloud: Boolean get() = authRepository.isCloud

    fun onEmailChange(v: String) = _state.update { it.copy(email = v, emailError = null, error = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, passwordError = null, error = null) }
    fun toggleEmailForm() = _state.update { it.copy(showEmailForm = !it.showEmailForm, error = null) }
    fun clearError() = _state.update { it.copy(error = null) }
    fun consumeSuccess() = _state.update { it.copy(successMessage = null) }
    fun consumeErrorToast() = _state.update { it.copy(errorToast = null) }

    fun signInWithEmail() {
        val s = _state.value
        val emailError = AuthValidator.emailError(s.email)
        val passwordError = if (s.password.isEmpty()) "Vui lòng nhập mật khẩu" else null
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        run(LoginMethod.EMAIL) { authRepository.signInWithEmail(s.email, s.password) }
    }

    fun signInWithGoogle(activityContext: Context) =
        run(LoginMethod.GOOGLE) { authRepository.signInWithGoogle(activityContext) }

    fun signInAsGuest() = run(LoginMethod.GUEST) { authRepository.signInAsGuest() }

    private fun run(method: LoginMethod, block: suspend () -> Result<UserProfile>) {
        if (_state.value.loading != null) return
        _state.update { it.copy(loading = method, error = null) }
        viewModelScope.launch {
            block()
                .onSuccess { user ->
                    onLoggedIn(user, method)
                    val msg = if (method == LoginMethod.GUEST) "Đang dùng thử với tư cách khách"
                    else "Đăng nhập thành công. Chào ${user.displayName}!"
                    _state.update { it.copy(loading = null, successMessage = msg) }
                }
                .onFailure { e -> val msg = authErrorMessage(e); _state.update { it.copy(loading = null, error = msg, errorToast = msg) } }
        }
    }
}
