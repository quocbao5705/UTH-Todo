package com.example.uthtodo.domain.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Một công việc. Kế thừa [BaseItem].
 *
 * ĐÓNG GÓI (Encapsulation):
 * - Mọi thuộc tính là `val` (chỉ đọc), bên ngoài không sửa trực tiếp được.
 * - Muốn thay đổi phải gọi các hàm có kiểm tra như [toggleDone], [addSubtask],
 *   [toggleSubtask]... Mỗi hàm trả về một bản sao mới (an toàn cho Compose).
 * - Tiến độ [progress], trạng thái quá hạn [isOverdue] được tính bên trong lớp.
 */
data class Task(
    override val id: Int,
    override val title: String,
    val note: String = "",
    val category: Category = Category.STUDY,
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.of(9, 0),
    val priority: Priority = Priority.MEDIUM,
    val remind: Boolean = true,
    override val isDone: Boolean = false,
    val subtasks: List<SubTask> = emptyList(),
) : BaseItem() {

    init {
        require(title.isNotBlank()) { "Tên công việc không được để trống" }
    }

    val dueAt: LocalDateTime get() = LocalDateTime.of(date, time)

    /** Tỉ lệ việc nhỏ đã xong, từ 0f đến 1f. */
    val progress: Float
        get() = if (subtasks.isEmpty()) (if (isDone) 1f else 0f)
        else subtasks.count { it.isDone }.toFloat() / subtasks.size

    val doneSubtaskCount: Int get() = subtasks.count { it.isDone }

    /** Việc "Gấp": ưu tiên cao và chưa xong. */
    val isUrgent: Boolean get() = priority == Priority.HIGH && !isDone

    fun isOverdue(now: LocalDateTime = LocalDateTime.now()): Boolean = !isDone && dueAt.isBefore(now)

    fun isDueOn(day: LocalDate): Boolean = date == day

    override fun describe(): String =
        "Công việc \"$title\" (${category.label}, ưu tiên ${priority.label}) - ${statusLabel()}"

    fun toggleDone(): Task = copy(isDone = !isDone)

    fun markDone(): Task = copy(isDone = true)

    fun addSubtask(subTitle: String): Task {
        val nextId = (subtasks.maxOfOrNull { it.id } ?: 0) + 1
        return copy(subtasks = subtasks + SubTask(nextId, subTitle.trim()))
    }

    fun toggleSubtask(subId: Int): Task =
        copy(subtasks = subtasks.map { if (it.id == subId) it.toggled() else it })

    fun renameSubtask(subId: Int, newTitle: String): Task =
        copy(subtasks = subtasks.map { if (it.id == subId) it.copy(title = newTitle.trim()) else it })

    fun removeSubtask(subId: Int): Task = copy(subtasks = subtasks.filterNot { it.id == subId })
}
