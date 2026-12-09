package com.example.uthtodo.di

import android.content.Context
import com.example.uthtodo.data.auth.AuthRepository
import com.example.uthtodo.data.auth.FirebaseAuthRepository
import com.example.uthtodo.data.auth.LocalAuthRepository
import com.example.uthtodo.data.auth.OtpService
import com.example.uthtodo.data.firebase.AppAnalytics
import com.example.uthtodo.data.firebase.FirebaseAppAnalytics
import com.example.uthtodo.data.firebase.FirebaseSetup
import com.example.uthtodo.data.local.SettingsStore

/**
 * Nơi tạo và giữ các đối tượng dùng chung trong app (Dependency Injection thủ công).
 * ViewModel lấy repository từ đây, nhờ vậy màn hình không phải tự tạo dữ liệu.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    /** true khi app được build kèm google-services.json. */
    val firebaseEnabled: Boolean = FirebaseSetup.isEnabled(appContext)

    val settingsStore = SettingsStore(appContext)
    val otpService = OtpService()
    val analytics: AppAnalytics = if (firebaseEnabled) FirebaseAppAnalytics(appContext) else AppAnalytics.NoOp

    private val localAuth = LocalAuthRepository(appContext)
    val authRepository: AuthRepository =
        if (firebaseEnabled) FirebaseAuthRepository(appContext, localAuth) else localAuth
}
