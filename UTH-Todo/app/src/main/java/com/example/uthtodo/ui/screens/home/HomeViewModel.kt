package com.example.uthtodo.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.auth.AuthRepository
import com.example.uthtodo.data.task.DataSource
import com.example.uthtodo.data.task.TaskRepository
import com.example.uthtodo.domain.model.TaskStats
import com.example.uthtodo.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val user: UserProfile? = null,
    val stats: TaskStats = TaskStats(emptyList()),
    val motivation: String = "",
    val unreadNotifications: Int = 0,
    val notice: String? = null,
    val greeting: String = "Chào",
)

/** MVVM: ViewModel của Trang chủ, gom dữ liệu từ Repository thành 1 trạng thái cho giao diện. */
class HomeViewModel(
    private val taskRepository: TaskRepository,
    authRepository: AuthRepository,
    unreadCount: Flow<Int> = flowOf(0),
    /** Từ Firebase Remote Config: có giá trị thì thay câu động viên mặc định. */
    motivationOverride: Flow<String?> = flowOf(null),
    greeting: Flow<String> = flowOf("Chào"),
    private val motivationFor: (Float) -> String = ::defaultMotivation,
) : ViewModel() {

    private val loading = MutableStateFlow(true)
    private val notice = MutableStateFlow<String?>(null)

    val state: StateFlow<HomeUiState> = combine(
        taskRepository.tasks, authRepository.currentUser, unreadCount, loading, notice
    ) { tasks, user, unread, isLoading, msg ->
        val stats = TaskStats(tasks)
        HomeUiState(isLoading, user, stats, motivationFor(stats.todayProgress), unread, msg)
    }.combine(combine(motivationOverride, greeting, ::Pair)) { s, (override, hello) ->
        s.copy(motivation = override ?: s.motivation, greeting = hello)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch {
            val source = taskRepository.ensureLoaded()
            if (source == DataSource.BUNDLED_SAMPLE) {
                notice.value = "Chưa gọi được API, đang dùng dữ liệu mẫu có sẵn."
            }
            loading.value = false
        }
    }

    fun toggle(id: Int) = viewModelScope.launch { taskRepository.toggleDone(id) }
    fun consumeNotice() { notice.value = null }

    companion object {
        fun defaultMotivation(progress: Float): String = when {
            progress >= 1f -> "Tuyệt vời! Bạn đã xong hết việc hôm nay."
            progress >= 0.5f -> "Đã hơn nửa chặng, cố lên!"
            progress > 0f -> "Khởi đầu tốt, tiếp tục nhé!"
            else -> "Bắt đầu từ việc nhỏ nhất nhé."
        }
    }
}
