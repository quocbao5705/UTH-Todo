package com.example.uthtodo.ui.screens.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.notification.NotificationItem
import com.example.uthtodo.data.notification.NotificationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class NotificationsUiState(
    val today: List<NotificationItem> = emptyList(),
    val earlier: List<NotificationItem> = emptyList(),
) {
    val isEmpty get() = today.isEmpty() && earlier.isEmpty()
    val unread get() = (today + earlier).count { !it.isRead }
}

/** MVVM cho màn Thông báo: View chỉ hiển thị [state] và gọi các hàm bên dưới. */
class NotificationsViewModel(private val repository: NotificationRepository) : ViewModel() {

    val state: StateFlow<NotificationsUiState> = repository.items.map { items ->
        val today = LocalDate.now()
        val (t, e) = items.partition { !it.notification.time.toLocalDate().isBefore(today) }
        NotificationsUiState(t, e)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotificationsUiState())

    fun open(item: NotificationItem) = viewModelScope.launch { repository.markRead(listOf(item.notification.key)) }
    fun markAllRead() = viewModelScope.launch { repository.markAllRead() }
    fun dismiss(item: NotificationItem) = viewModelScope.launch { repository.dismiss(item.notification.key) }
}
