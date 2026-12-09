package com.example.uthtodo.data.notification

import com.example.uthtodo.data.local.SettingsStore
import com.example.uthtodo.data.task.TaskRepository
import com.example.uthtodo.domain.model.AppNotification
import com.example.uthtodo.domain.model.NotificationGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDateTime

data class NotificationItem(val notification: AppNotification, val isRead: Boolean)

/** Gom công việc + trạng thái đã đọc/đã xóa thành danh sách thông báo hiển thị. */
class NotificationRepository(
    taskRepository: TaskRepository,
    private val settingsStore: SettingsStore,
    scope: CoroutineScope,
) {
    /** Mỗi phút cập nhật "bây giờ" một lần để thông báo quá hạn / sắp đến hạn tự đổi. */
    private val clock: Flow<LocalDateTime> = flow {
        while (true) { emit(LocalDateTime.now()); delay(60_000) }
    }

    val items: StateFlow<List<NotificationItem>> = combine(
        taskRepository.tasks, settingsStore.readNotificationKeys, settingsStore.dismissedNotificationKeys, clock
    ) { tasks, read, dismissed, now ->
        NotificationGenerator.generate(tasks, now)
            .filter { it.key !in dismissed }
            .map { NotificationItem(it, it.key in read) }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    val unreadCount: Flow<Int> = items.map { list -> list.count { !it.isRead } }

    suspend fun markRead(keys: Collection<String>) = settingsStore.markNotificationsRead(keys)
    suspend fun markAllRead() = markRead(items.value.map { it.notification.key })
    suspend fun dismiss(key: String) = settingsStore.dismissNotifications(listOf(key))
}
