package com.example.uthtodo.data.firebase

import android.content.Context
import android.os.Bundle
import com.example.uthtodo.domain.model.UserProfile
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Ghi lại hành vi người dùng (Firebase Analytics) và gắn người dùng vào báo cáo lỗi (Crashlytics).
 * Khi chưa có Firebase thì dùng [NoOp] - không làm gì cả.
 */
interface AppAnalytics {
    fun logEvent(name: String, params: Map<String, String> = emptyMap())
    fun logLogin(user: UserProfile, method: String)
    fun logError(error: Throwable)

    object NoOp : AppAnalytics {
        override fun logEvent(name: String, params: Map<String, String>) = Unit
        override fun logLogin(user: UserProfile, method: String) = Unit
        override fun logError(error: Throwable) = Unit
    }
}

class FirebaseAppAnalytics(context: Context) : AppAnalytics {
    private val analytics = FirebaseAnalytics.getInstance(context)
    private val crashlytics = FirebaseCrashlytics.getInstance()

    override fun logEvent(name: String, params: Map<String, String>) {
        val bundle = Bundle().apply { params.forEach { (k, v) -> putString(k, v) } }
        analytics.logEvent(name, bundle)
    }

    override fun logLogin(user: UserProfile, method: String) {
        analytics.setUserId(user.uid)
        crashlytics.setUserId(user.uid)
        analytics.logEvent(FirebaseAnalytics.Event.LOGIN, Bundle().apply { putString(FirebaseAnalytics.Param.METHOD, method) })
    }

    override fun logError(error: Throwable) = crashlytics.recordException(error)
}
