package com.example.uthtodo.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/** Lựa chọn nhanh ngày ở màn Thêm việc. */
enum class QuickDate(val label: String) {
    TODAY("Hôm nay"), TOMORROW("Ngày mai"), THIS_WEEK("Tuần này");

    fun resolve(today: LocalDate = LocalDate.now()): LocalDate = when (this) {
        TODAY -> today
        TOMORROW -> today.plusDays(1)
        // "Tuần này" = Chủ Nhật của tuần hiện tại
        THIS_WEEK -> today.with(DayOfWeek.SUNDAY).let { if (it.isBefore(today)) today else it }
    }
}

/**
 * Bản nháp của form Thêm / Sửa việc.
 * Tách riêng khỏi [Task] vì khi đang nhập, tên có thể còn trống (Task thì không được trống).
 */
data class TaskDraft(
    val id: Int = NEW_ID,
    val title: String = "",
    val note: String = "",
    val category: Category = Category.STUDY,
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = defaultTime(),
    val remind: Boolean = true,
    val priority: Priority = Priority.MEDIUM,
    private val keepDone: Boolean = false,
    private val keepSubtasks: List<SubTask> = emptyList(),
) {
    val isNew: Boolean get() = id == NEW_ID
    val canSave: Boolean get() = title.isNotBlank()

    fun quickDate(today: LocalDate = LocalDate.now()): QuickDate? =
        QuickDate.entries.firstOrNull { it.resolve(today) == date }

    /** Chuyển bản nháp thành [Task] thật. Giữ nguyên trạng thái xong và việc nhỏ khi sửa. */
    fun toTask(): Task = Task(
        id = if (isNew) 0 else id,
        title = title.trim(),
        note = note.trim(),
        category = category,
        date = date,
        time = time,
        priority = priority,
        remind = remind,
        isDone = keepDone,
        subtasks = keepSubtasks,
    )

    companion object {
        const val NEW_ID = -1

        fun from(task: Task) = TaskDraft(
            task.id, task.title, task.note, task.category, task.date, task.time,
            task.remind, task.priority, task.isDone, task.subtasks
        )

        /** Giờ mặc định: tròn giờ kế tiếp (vd bây giờ 14:20 -> 15:00). */
        fun defaultTime(now: LocalTime = LocalTime.now()): LocalTime =
            if (now.hour >= 23) LocalTime.of(23, 0) else LocalTime.of(now.hour + 1, 0)
    }
}
