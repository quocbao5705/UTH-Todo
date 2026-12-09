package com.example.uthtodo.domain

import com.example.uthtodo.domain.model.AppNotification
import com.example.uthtodo.domain.model.NotificationGenerator
import com.example.uthtodo.domain.model.NotificationKind
import com.example.uthtodo.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class NotificationGeneratorTest {
    private val today = LocalDate.of(2026, 10, 20)
    private val now = LocalDateTime.of(today, LocalTime.of(15, 0))

    @Test
    fun `no tasks means empty notifications`() {
        assertTrue(NotificationGenerator.generate(emptyList(), now).isEmpty())
    }

    @Test
    fun `creates overdue, due soon, reminder and congrats`() {
        val tasks = listOf(
            Task(1, "Quá hạn", date = today, time = LocalTime.of(14, 0)),
            Task(2, "Sắp tới", date = today, time = LocalTime.of(16, 0)),
            Task(3, "Ngày mai", date = today.plusDays(1), time = LocalTime.of(9, 0)),
            Task(4, "Xong 1", date = today, time = LocalTime.of(8, 0), isDone = true),
            Task(5, "Xong 2", date = today, time = LocalTime.of(10, 0), isDone = true),
            Task(6, "Còn xa", date = today.plusDays(5)),
        )
        val kinds = NotificationGenerator.generate(tasks, now).map { it.kind }.toSet()
        assertEquals(
            setOf(NotificationKind.OVERDUE, NotificationKind.DUE_SOON, NotificationKind.REMINDER, NotificationKind.CONGRATS),
            kinds
        )
    }

    @Test
    fun `tasks with reminders off do not create due soon`() {
        val list = NotificationGenerator.generate(listOf(Task(1, "A", date = today, time = LocalTime.of(16, 0), remind = false)), now)
        assertTrue(list.isEmpty())
    }

    @Test
    fun `each subclass overrides its own title (polymorphism)`() {
        val t = Task(1, "Bài tập", date = today, time = LocalTime.of(14, 0))
        val list: List<AppNotification> = listOf(AppNotification.Overdue(t), AppNotification.DueSoon(t))
        assertEquals(listOf("Đã quá hạn", "Sắp đến hạn"), list.map { it.title })
    }
}
