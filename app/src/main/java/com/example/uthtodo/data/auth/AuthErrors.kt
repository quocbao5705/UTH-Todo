package com.example.uthtodo.data.auth

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.FirebaseTooManyRequestsException

/** Lỗi do chính app tạo ra, câu thông báo đã là tiếng Việt. */
class AuthException(message: String) : Exception(message)

/** Đổi lỗi kỹ thuật thành câu dễ hiểu cho người dùng. */
fun authErrorMessage(e: Throwable): String = when (e) {
    is AuthException -> e.message ?: "Có lỗi xảy ra"
    is FirebaseAuthWeakPasswordException -> "Mật khẩu quá yếu, cần ít nhất 6 ký tự."
    is FirebaseAuthUserCollisionException -> "Email này đã được dùng cho một tài khoản khác."
    is FirebaseAuthInvalidUserException -> "Tài khoản không tồn tại hoặc đã bị khóa."
    is FirebaseAuthInvalidCredentialsException -> "Email hoặc mật khẩu không đúng."
    is FirebaseTooManyRequestsException -> "Bạn thử quá nhiều lần, vui lòng đợi một lúc."
    is FirebaseNetworkException -> "Không có kết nối mạng."
    is GetCredentialCancellationException -> "Bạn đã hủy đăng nhập Google."
    is NoCredentialException -> "Không tìm thấy tài khoản Google trên máy."
    else -> e.message ?: "Có lỗi xảy ra, vui lòng thử lại."
}

object AuthValidator {
    private val EMAIL_REGEX = Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")

    fun emailError(email: String): String? = when {
        email.isBlank() -> "Vui lòng nhập email"
        !EMAIL_REGEX.matches(email.trim()) -> "Email không hợp lệ"
        else -> null
    }

    fun passwordError(password: String): String? = when {
        password.isEmpty() -> "Vui lòng nhập mật khẩu"
        password.length < 6 -> "Mật khẩu cần ít nhất 6 ký tự"
        else -> null
    }
}
