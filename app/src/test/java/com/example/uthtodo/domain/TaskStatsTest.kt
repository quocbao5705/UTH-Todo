package com.example.uthtodo.domain

import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.domain.model.Task
import com.example.uthtodo.domain.model.TaskStats
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class TaskStatsTest {
    // Thứ Ba 20/10/2026
    private val today = LocalDate.of(2026, 10, 20)
    private val tasks = listOf(
        Task(1, "A", category = Category.STUDY, date = today, time = LocalTime.of(9, 0), isDone = true),
        Task(2, "B", category = Category.STUDY, date = today, time = LocalTime.of(14, 0)),
        Task(3, "C", category = Category.LIFE, date = today, time = LocalTime.of(7, 0), isDone = true),
        Task(4, "D", category = Category.LIFE, date = today.minusDays(1), isDone = true),
        Task(5, "E", category = Category.LIFE, date = today.plusDays(1)),
    )
    private val stats = TaskStats(tasks, today)

    @Test
    fun `today progress`() {
        assertEquals(3, stats.todayTotal)
        assertEquals(2, stats.todayDone)
        assertEquals(2f / 3, stats.todayProgress, 0.001f)
    }

    @Test
    fun `today list shows pending first then by time`() {
        assertEquals(listOf(2, 3, 1), stats.todayTasks.map { it.id })
    }

    @Test
    fun `remaining per category`() {
        assertEquals(1, stats.remaining(Category.STUDY))
        assertEquals(1, stats.remaining(Category.LIFE))
    }

    @Test
    fun `streak counts consecutive done days`() {
        assertEquals(2, stats.streakDays)
    }

    @Test
    fun `week chart starts on Monday`() {
        // T2 19/10 có 1 việc xong (D), T3 20/10 có 2 việc xong
        assertEquals(listOf(1, 2, 0, 0, 0, 0, 0), stats.weekDoneCounts())
        assertEquals(5, stats.weekTotal)
    }

    @Test
    fun `empty list gives zero progress`() {
        assertEquals(0f, TaskStats(emptyList(), today).todayProgress, 0f)
    }
}
