package com.example.uthtodo.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.task.TaskRepository
import com.example.uthtodo.domain.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskDetailViewModel(
    private val taskId: Int,
    private val taskRepository: TaskRepository,
) : ViewModel() {

    /** null khi chưa tải xong hoặc việc đã bị xóa. */
    val task: StateFlow<Task?> = taskRepository.task(taskId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    fun consumeMessage() { _message.value = null }

    init {
        // GET /mock/teach/tasks/{id}: theo bài tập "Mở khi bấm một việc"
        viewModelScope.launch { taskRepository.fetchRemote(taskId) }
    }

    private fun edit(transform: (Task) -> Task) {
        val current = task.value ?: return
        viewModelScope.launch {
            runCatching { taskRepository.update(transform(current)) }
                .onFailure { _message.value = it.message }
        }
    }

    fun toggleDone() {
        val wasDone = task.value?.isDone ?: return
        edit { it.toggleDone() }
        _message.value = if (wasDone) "Đã chuyển về chưa xong" else "Đã hoàn thành công việc"
    }

    fun toggleSubtask(subId: Int) = edit { it.toggleSubtask(subId) }

    fun addSubtask(title: String) {
        if (title.isBlank()) return
        edit { it.addSubtask(title) }
    }

    fun renameSubtask(subId: Int, title: String) {
        if (title.isBlank()) return
        edit { it.renameSubtask(subId, title) }
    }

    fun removeSubtask(subId: Int) = edit { it.removeSubtask(subId) }

    fun delete() {
        viewModelScope.launch {
            taskRepository.delete(taskId)
            _deleted.value = true
        }
    }
}
