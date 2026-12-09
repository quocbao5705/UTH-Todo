package com.example.uthtodo.ui.screens.list

import com.example.uthtodo.util.TextSearch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.task.TaskRepository
import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.domain.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TaskListUiState(
    val loading: Boolean = true,
    val query: String = "",
    val filter: Category? = null,
    val pending: List<Task> = emptyList(),
    val done: List<Task> = emptyList(),
    val pendingTotal: Int = 0,
)

class TaskListViewModel(
    private val taskRepository: TaskRepository,
    initialFilter: Category? = null,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(initialFilter)
    private val loading = MutableStateFlow(true)

    val state: StateFlow<TaskListUiState> =
        combine(taskRepository.tasks, query, filter, loading) { tasks, q, f, isLoading ->
            val visible = tasks
                .filter { f == null || it.category == f }
                .filter { q.isBlank() || TextSearch.matches(it.title, q) || TextSearch.matches(it.note, q) }
            TaskListUiState(
                loading = isLoading,
                query = q,
                filter = f,
                // Việc cần làm: hạn sớm lên trước, cùng hạn thì việc gấp trước
                pending = visible.filter { !it.isDone }.sortedWith(compareBy<Task> { it.dueAt }.thenByDescending { it.priority.weight }),
                done = visible.filter { it.isDone }.sortedByDescending { it.dueAt },
                // Đếm theo nhóm đang lọc (không tính ô tìm kiếm)
                pendingTotal = tasks.count { !it.isDone && (f == null || it.category == f) },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskListUiState(filter = initialFilter))

    init {
        viewModelScope.launch { taskRepository.ensureLoaded(); loading.value = false }
    }

    fun onQuery(q: String) { query.value = q }
    fun onFilter(c: Category?) { filter.value = c }
    fun toggle(id: Int) = viewModelScope.launch { taskRepository.toggleDone(id) }
}
