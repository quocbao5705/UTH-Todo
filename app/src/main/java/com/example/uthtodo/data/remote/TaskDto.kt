package com.example.uthtodo.data.remote

import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.domain.model.Priority
import com.example.uthtodo.domain.model.SubTask
import com.example.uthtodo.domain.model.Task
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalTime

/**
 * Dữ liệu đúng như API của thầy trả về (JSON). Ví dụ:
 * { "id": 4, "title": "Tập thể dục 30 phút", "note": "", "category": "life",
 *   "date": "2026-10-20", "time": "06:30", "priority": "medium",
 *   "remind": true, "done": true, "subtasks": [] }
 * DTO tách riêng với lớp [Task] để nếu API đổi tên trường thì chỉ sửa ở đây.
 */
@Serializable
data class TaskDto(
    val id: Int = 0,
    val title: String = "",
    val note: String = "",
    val category: String = "study",
    val date: String = "",
    val time: String = "09:00",
    val priority: String = "medium",
    val remind: Boolean = true,
    val done: Boolean = false,
    val subtasks: List<SubTaskDto> = emptyList(),
)

@Serializable
data class SubTaskDto(
    val id: Int? = null,
    val title: String = "",
    val done: Boolean = false,
)

fun TaskDto.toDomain(shiftDays: Long = 0): Task? {
    if (title.isBlank()) return null
    val parsedDate = runCatching { LocalDate.parse(date) }.getOrDefault(LocalDate.now()).plusDays(shiftDays)
    val parsedTime = runCatching { LocalTime.parse(time) }.getOrDefault(LocalTime.of(9, 0))
    return Task(
        id = id,
        title = title,
        note = note,
        category = Category.fromApi(category),
        date = parsedDate,
        time = parsedTime,
        priority = Priority.fromApi(priority),
        remind = remind,
        isDone = done,
        subtasks = subtasks.filter { it.title.isNotBlank() }
            .mapIndexed { i, s -> SubTask(s.id ?: (i + 1), s.title, s.done) },
    )
}

fun Task.toDto(): TaskDto = TaskDto(
    id = id,
    title = title,
    note = note,
    category = category.apiValue,
    date = date.toString(),
    time = "%02d:%02d".format(time.hour, time.minute),
    priority = priority.apiValue,
    remind = remind,
    done = isDone,
    subtasks = subtasks.map { SubTaskDto(it.id, it.title, it.isDone) },
)
