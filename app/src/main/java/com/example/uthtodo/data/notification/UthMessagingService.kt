package com.example.uthtodo.data.notification

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Firebase Cloud Messaging: nhận thông báo đẩy gửi từ Firebase Console
 * (Messaging -> New campaign -> chủ đề "uth_todo_all").
 * Khi app đang mở, Android không tự hiện thông báo nên ta tự hiện ở đây.
 */
class UthMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: "UTH Todo"
        val body = message.notification?.body ?: message.data["body"] ?: return
        NotificationHelper.show(
            applicationContext,
            id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
            title = title,
            text = body,
            channel = NotificationHelper.CHANNEL_PUSH,
            taskId = message.data["taskId"]?.toIntOrNull(),
        )
    }

    override fun onNewToken(token: String) {
        // App không có máy chủ riêng nên chỉ cần đăng ký chủ đề chung
        PushTopics.subscribe()
    }
}

object PushTopics {
    const val ALL = "uth_todo_all"
    fun subscribe() {
        runCatching { com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic(ALL) }
    }
}
