package com.example.uthtodo.domain.model

import java.time.LocalDateTime

/**
 * Tạo danh sách thông báo từ công việc thật của người dùng (không phải dữ liệu giả).
 * Hàm thuần, không phụ thuộc Android nên dễ viết unit test.
 */
object NotificationGenerator {
    private const val DUE_SOON_HOURS = 3L
    private const val OVERDUE_DAYS = 7L
    private const val CONGRATS_MIN = 2

    fun generate(tasks: List<Task>, now: LocalDateTime = LocalDateTime.now()): List<AppNotification> {
        val result = mutableListOf<AppNotification>()
        tasks.filter { !it.isDone }.forEach { task ->
            when {
                task.dueAt.isBefore(now) && task.dueAt.isAfter(now.minusDays(OVERDUE_DAYS)) ->
                    result += AppNotification.Overdue(task)
                task.remind && !task.dueAt.isBefore(now) && !task.dueAt.isAfter(now.plusHours(DUE_SOON_HOURS)) ->
                    result += AppNotification.DueSoon(task)
                task.remind && task.date == now.toLocalDate().plusDays(1) ->
                    AppNotification.Reminder(task).takeIf { !it.time.isAfter(now) }?.let(result::add)
            }
        }
        // Khen khi xong từ 2 việc trở lên trong cùng một nhóm hôm nay
        tasks.filter { it.isDone && it.isDueOn(now.toLocalDate()) }
            .groupBy { it.category }
            .filterValues { it.size >= CONGRATS_MIN }
            .forEach { (category, done) ->
                result += AppNotification.Congrats(done.size, category.label, done.maxOf { it.dueAt }.coerceAtMost(now))
            }
        return result.sortedByDescending { it.time }
    }

    private fun LocalDateTime.coerceAtMost(max: LocalDateTime) = if (isAfter(max)) max else this
}
