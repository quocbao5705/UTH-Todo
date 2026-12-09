package com.example.uthtodo.ui.screens.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.data.firebase.AppAnalytics
import com.example.uthtodo.data.task.TaskRepository
import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.domain.model.Priority
import com.example.uthtodo.domain.model.QuickDate
import com.example.uthtodo.domain.model.TaskDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class TaskEditUiState(
    val draft: TaskDraft = TaskDraft(),
    val loading: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,
)

/**
 * MVVM cho màn Thêm mới / Sửa việc.
 * View chỉ gửi sự kiện (đổi tên, chọn nhóm...) -> ViewModel cập nhật [TaskDraft]
 * -> Lưu: gọi Repository (lưu + POST/PATCH lên API).
 */
class TaskEditViewModel(
    private val taskId: Int,
    private val taskRepository: TaskRepository,
    private val analytics: AppAnalytics = AppAnalytics.NoOp,
) : ViewModel() {

    private val _state = MutableStateFlow(TaskEditUiState(loading = taskId != TaskDraft.NEW_ID))
    val state: StateFlow<TaskEditUiState> = _state.asStateFlow()

    init {
        if (taskId != TaskDraft.NEW_ID) {
            viewModelScope.launch {
                val task = taskRepository.task(taskId).first()
                _state.update {
                    if (task == null) it.copy(loading = false, error = "Không tìm thấy công việc")
                    else it.copy(loading = false, draft = TaskDraft.from(task))
                }
            }
        }
    }

    private fun change(block: (TaskDraft) -> TaskDraft) = _state.update { it.copy(draft = block(it.draft), error = null) }

    fun onTitle(v: String) = change { it.copy(title = v) }
    fun onNote(v: String) = change { it.copy(note = v) }
    fun onCategory(c: Category) = change { it.copy(category = c) }
    fun onQuickDate(q: QuickDate) = change { it.copy(date = q.resolve()) }
    fun onDate(d: LocalDate) = change { it.copy(date = d) }
    fun onTime(t: LocalTime) = change { it.copy(time = t) }
    fun onRemind(v: Boolean) = change { it.copy(remind = v) }
    fun onPriority(p: Priority) = change { it.copy(priority = p) }

    fun save() {
        val draft = _state.value.draft
        if (!draft.canSave) { _state.update { it.copy(error = "Vui lòng nhập tên công việc") }; return }
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            runCatching {
                if (draft.isNew) {
                    taskRepository.add(draft.toTask())
                    analytics.logEvent("task_add", mapOf("category" to draft.category.apiValue, "priority" to draft.priority.apiValue))
                } else {
                    taskRepository.update(draft.toTask())
                    analytics.logEvent("task_edit")
                }
            }.onSuccess { _state.update { it.copy(saving = false, saved = true) } }
                .onFailure { e -> _state.update { it.copy(saving = false, error = e.message ?: "Không lưu được") } }
        }
    }
}
