package com.example.uthtodo.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Thống kê công việc cho Trang chủ và Hồ sơ.
 * Toàn bộ phép tính nằm trong lớp này (đóng gói), màn hình chỉ việc đọc kết quả.
 */
class TaskStats(private val tasks: List<Task>, private val today: LocalDate = LocalDate.now()) {

    val todayTasks: List<Task> by lazy {
        tasks.filter { it.isDueOn(today) }.sortedWith(compareBy<Task> { it.isDone }.thenBy { it.time })
    }
    val todayDone: Int get() = todayTasks.count { it.isDone }
    val todayTotal: Int get() = todayTasks.size
    val todayProgress: Float get() = if (todayTotal == 0) 0f else todayDone.toFloat() / todayTotal

    fun remaining(category: Category): Int = tasks.count { it.category == category && !it.isDone }

    val totalDone: Int get() = tasks.count { it.isDone }
    val pendingCount: Int get() = tasks.count { !it.isDone }

    /** Tỉ lệ việc đã xong trên tổng số việc đã tới hạn (gần đúng "đúng hạn"). */
    fun onTimeRate(now: LocalDateTime = LocalDateTime.now()): Int {
        val due = tasks.filter { !it.dueAt.isAfter(now) || it.isDone }
        if (due.isEmpty()) return 0
        return (due.count { it.isDone } * 100f / due.size).toInt()
    }

    /** Số ngày liên tiếp (tính đến hôm nay) có ít nhất 1 việc xong. */
    val streakDays: Int
        get() {
            val doneDays = tasks.filter { it.isDone }.map { it.date }.toSet()
            var day = today
            var count = 0
            while (day in doneDays) { count++; day = day.minusDays(1) }
            return count
        }

    /** Số việc đã xong theo từng ngày trong tuần hiện tại (T2 -> CN). */
    fun weekDoneCounts(): List<Int> {
        val monday = today.with(DayOfWeek.MONDAY)
        return (0..6).map { offset ->
            val day = monday.plusDays(offset.toLong())
            tasks.count { it.isDone && it.date == day }
        }
    }

    val weekDoneTotal: Int get() = weekDoneCounts().sum()
    val weekTotal: Int
        get() {
            val monday = today.with(DayOfWeek.MONDAY)
            val sunday = monday.plusDays(6)
            return tasks.count { !it.date.isBefore(monday) && !it.date.isAfter(sunday) }
        }
}
