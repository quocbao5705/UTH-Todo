package com.example.uthtodo.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.auth.AuthRepository
import com.example.uthtodo.data.auth.AuthValidator
import com.example.uthtodo.data.auth.OtpService
import com.example.uthtodo.data.auth.authErrorMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Luồng Quên mật khẩu 4 màn (bài tập Data Flow Navigation):
 *   1. Email  ->  2. Mã OTP  ->  3. Mật khẩu mới  ->  4. Xác nhận
 * Dữ liệu (email, otp, mật khẩu) KHÔNG lưu chung ở đây mà được TRUYỀN QUA ROUTE
 * từ màn này sang màn kia (xem Route.ForgotOtp, ForgotNewPassword, ForgotConfirm).
 * Mỗi màn có một ViewModel riêng của lớp này để giữ ô nhập và kiểm tra lỗi.
 */
data class ForgotUiState(
    val input: String = "",
    val input2: String = "",
    val error: String? = null,
    val info: String? = null,
    val loading: Boolean = false,
    /** Giá trị đã kiểm tra hợp lệ, màn hình dùng để chuyển sang màn kế tiếp. */
    val next: String? = null,
)

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository,
    private val otpService: OtpService,
) : ViewModel() {

    private val _state = MutableStateFlow(ForgotUiState())
    val state: StateFlow<ForgotUiState> = _state.asStateFlow()

    fun onInput(v: String) = _state.update { it.copy(input = v, error = null) }
    fun onInput2(v: String) = _state.update { it.copy(input2 = v, error = null) }
    fun consumeNext() = _state.update { it.copy(next = null) }
    fun consumeInfo() = _state.update { it.copy(info = null) }

    /** Màn 1: kiểm tra email rồi "gửi" mã OTP. */
    fun submitEmail() {
        val email = _state.value.input.trim()
        AuthValidator.emailError(email)?.let { err -> _state.update { it.copy(error = err) }; return }
        val code = otpService.send(email)
        _state.update { it.copy(info = "Mã xác thực (demo): $code", next = email) }
    }

    /** Màn 2: gửi lại mã. */
    fun resend(email: String) {
        val code = otpService.send(email)
        _state.update { it.copy(info = "Mã xác thực mới (demo): $code", input = "") }
    }

    /** Màn 2: kiểm tra mã OTP người dùng nhập. */
    fun submitOtp(email: String) {
        val code = _state.value.input
        when {
            code.length < OtpService.OTP_LENGTH -> _state.update { it.copy(error = "Nhập đủ ${OtpService.OTP_LENGTH} số") }
            !otpService.verify(email, code) -> _state.update { it.copy(error = "Mã không đúng hoặc đã hết hạn") }
            else -> _state.update { it.copy(next = code) }
        }
    }

    /** Màn 3: kiểm tra mật khẩu mới và nhập lại. */
    fun submitNewPassword() {
        val s = _state.value
        val err = AuthValidator.passwordError(s.input)
            ?: if (s.input != s.input2) "Mật khẩu nhập lại không khớp" else null
        if (err != null) _state.update { it.copy(error = err) } else _state.update { it.copy(next = s.input) }
    }

    /** Màn 4: gửi yêu cầu đặt lại mật khẩu với dữ liệu nhận từ 3 màn trước. */
    fun confirm(email: String, password: String) {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            authRepository.resetPassword(email, password)
                .onSuccess { msg -> _state.update { it.copy(loading = false, info = msg, next = "done") } }
                .onFailure { e -> _state.update { it.copy(loading = false, error = authErrorMessage(e)) } }
        }
    }
}
