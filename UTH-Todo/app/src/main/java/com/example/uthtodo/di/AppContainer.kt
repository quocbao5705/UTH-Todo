package com.example.uthtodo.di

import android.content.Context
import com.example.uthtodo.data.auth.AuthRepository
import com.example.uthtodo.data.auth.FirebaseAuthRepository
import com.example.uthtodo.data.auth.LocalAuthRepository
import com.example.uthtodo.data.auth.OtpService
import com.example.uthtodo.data.firebase.AppAnalytics
import com.example.uthtodo.data.firebase.FirebaseAppAnalytics
import com.example.uthtodo.data.firebase.FirebaseSetup
import com.example.uthtodo.data.firebase.FirebaseRemoteConfigRepository
import com.example.uthtodo.data.firebase.FirestoreTaskStore
import com.example.uthtodo.data.firebase.RemoteConfigRepository
import com.example.uthtodo.data.local.SettingsStore
import com.example.uthtodo.data.notification.NotificationRepository
import com.example.uthtodo.data.notification.ReminderScheduler
import com.example.uthtodo.data.remote.ApiClient
import com.example.uthtodo.data.task.DefaultTaskRepository
import com.example.uthtodo.data.task.LocalTaskStore
import com.example.uthtodo.data.task.TaskRepository
import com.example.uthtodo.data.task.TaskStore
import com.example.uthtodo.domain.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Nơi tạo và giữ các đối tượng dùng chung trong app (Dependency Injection thủ công).
 * ViewModel lấy repository từ đây, nhờ vậy màn hình không phải tự tạo dữ liệu.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    /** Coroutine sống cùng app, dùng cho việc chạy nền (gọi API, lưu dữ liệu). */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** true khi app được build kèm google-services.json. */
    val firebaseEnabled: Boolean = FirebaseSetup.isEnabled(appContext)

    val settingsStore = SettingsStore(appContext)
    val otpService = OtpService()
    val analytics: AppAnalytics = if (firebaseEnabled) FirebaseAppAnalytics(appContext) else AppAnalytics.NoOp

    private val localAuth = LocalAuthRepository(appContext)
    val authRepository: AuthRepository =
        if (firebaseEnabled) FirebaseAuthRepository(appContext, localAuth) else localAuth

    /** Mỗi người dùng một nơi lưu riêng: Firestore nếu có Firebase, ngược lại là file trên máy. */
    private fun createStore(user: UserProfile): TaskStore =
        if (firebaseEnabled && !user.uid.startsWith("local_")) FirestoreTaskStore(user.uid)
        else LocalTaskStore(appContext, user.uid)

    /** Đặt lịch nhắc việc (WorkManager) mỗi khi công việc được lưu. */
    val reminderScheduler = ReminderScheduler(appContext)

    val taskRepository: TaskRepository = DefaultTaskRepository(
        api = ApiClient.create(),
        authRepository = authRepository,
        storeFactory = ::createStore,
        appScope = appScope,
        listener = reminderScheduler,
    )

    val notificationRepository = NotificationRepository(taskRepository, settingsStore, appScope)

    val remoteConfig: RemoteConfigRepository =
        if (firebaseEnabled) FirebaseRemoteConfigRepository(appScope) else RemoteConfigRepository.Default

    /** Đăng xuất: hủy lịch nhắc của người cũ rồi mới đăng xuất. */
    suspend fun signOut() {
        reminderScheduler.cancelAll()
        analytics.logEvent("logout")
        authRepository.signOut()
    }
}
