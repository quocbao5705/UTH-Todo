package com.example.uthtodo.data.auth

import android.content.Context
import com.example.uthtodo.domain.model.UserProfile
import kotlinx.coroutines.flow.StateFlow

/**
 * TRỪU TƯỢNG: interface chỉ nói "đăng nhập được những gì".
 * ĐA HÌNH: app dùng [FirebaseAuthRepository] hoặc [LocalAuthRepository] thay thế cho nhau,
 * màn hình không cần biết đang dùng bản nào.
 */
interface AuthRepository {
    val currentUser: StateFlow<UserProfile?>

    /** true nếu tài khoản được lưu trên Firebase (đồng bộ nhiều máy). */
    val isCloud: Boolean

    suspend fun signInWithEmail(email: String, password: String): Result<UserProfile>
    suspend fun register(name: String, email: String, password: String): Result<UserProfile>
    /** [activityContext] phải là Activity vì Credential Manager cần hiện hộp chọn tài khoản. */
    suspend fun signInWithGoogle(activityContext: Context): Result<UserProfile>
    suspend fun signInAsGuest(): Result<UserProfile>

    /** Đặt lại mật khẩu. Trả về câu thông báo hiển thị cho người dùng. */
    suspend fun resetPassword(email: String, newPassword: String): Result<String>

    suspend fun updateDisplayName(name: String): Result<UserProfile>
    suspend fun updateAvatar(jpegBytes: ByteArray): Result<UserProfile>

    suspend fun signOut()
}
