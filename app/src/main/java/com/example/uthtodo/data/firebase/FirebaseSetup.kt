package com.example.uthtodo.data.firebase

import android.content.Context
import com.google.firebase.FirebaseApp

/**
 * Kiểm tra Firebase đã được cấu hình chưa (có file google-services.json lúc build).
 * - Có  -> dùng Firebase Auth, Firestore, Storage, FCM, Analytics, Crashlytics, Remote Config.
 * - Chưa -> app tự chuyển sang chế độ offline: tài khoản và công việc lưu ngay trên máy.
 */
object FirebaseSetup {
    fun isEnabled(context: Context): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
}
