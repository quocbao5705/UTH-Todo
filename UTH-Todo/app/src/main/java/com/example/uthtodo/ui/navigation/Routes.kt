package com.example.uthtodo.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Danh sách màn hình của app (Navigation Compose kiểu "type-safe").
 * Màn nào cần dữ liệu từ màn trước thì khai báo tham số ngay trong route,
 * ví dụ [ForgotOtp] nhận email từ màn [ForgotEmail].
 */
sealed interface Route {
    @Serializable data object Splash : Route
    @Serializable data object Onboarding : Route
    @Serializable data object Permissions : Route

    // Tài khoản
    @Serializable data object Login : Route
    @Serializable data object Register : Route
    @Serializable data object ForgotEmail : Route
    @Serializable data class ForgotOtp(val email: String) : Route
    @Serializable data class ForgotNewPassword(val email: String, val otp: String) : Route
    @Serializable data class ForgotConfirm(val email: String, val otp: String, val password: String) : Route
    @Serializable data object Profile : Route

    // 4 tab chính
    @Serializable data object Home : Route
    /** [category] = "study" / "life" để mở sẵn bộ lọc, null = tất cả. */
    @Serializable data class TaskList(val category: String? = null) : Route
    @Serializable data object Notifications : Route
    @Serializable data object Settings : Route

    // Công việc
    @Serializable data class TaskDetail(val taskId: Int) : Route
    /** taskId = -1 nghĩa là thêm việc mới, khác -1 là sửa việc có sẵn. */
    @Serializable data class TaskEdit(val taskId: Int = -1) : Route
}
