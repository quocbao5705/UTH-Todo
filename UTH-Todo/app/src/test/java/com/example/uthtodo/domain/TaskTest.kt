package com.example.uthtodo.domain

import com.example.uthtodo.domain.model.BaseItem
import com.example.uthtodo.domain.model.Priority
import com.example.uthtodo.domain.model.SubTask
import com.example.uthtodo.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class TaskTest {
    private val day = LocalDate.of(2026, 10, 20)
    private fun task(done: Boolean = false, priority: Priority = Priority.MEDIUM) =
        Task(1, "Ôn chương 3", date = day, time = LocalTime.of(14, 0), priority = priority, isDone = done)

    @Test(expected = IllegalArgumentException::class)
    fun `title must not be blank`() { Task(1, "   ") }

    @Test
    fun `toggleDone returns a new copy and keeps the original`() {
        val original = task()
        val toggled = original.toggleDone()
        assertFalse(original.isDone)
        assertTrue(toggled.isDone)
    }

    @Test
    fun `progress follows subtasks`() {
        val t = task().addSubtask("Đọc slide").addSubtask("Làm bài tập").addSubtask("Tóm tắt")
        assertEquals(0f, t.progress, 0.001f)
        val oneDone = t.toggleSubtask(t.subtasks.first().id)
        assertEquals(1, oneDone.doneSubtaskCount)
        assertEquals(1f / 3, oneDone.progress, 0.001f)
    }

    @Test
    fun `subtask ids keep increasing after removal`() {
        val t = task().addSubtask("A").addSubtask("B").removeSubtask(1).addSubtask("C")
        assertEquals(listOf(2, 3), t.subtasks.map { it.id })
        assertEquals("C mới", t.renameSubtask(3, "  C mới ").subtasks.last().title)
    }

    @Test
    fun `overdue only when not done and past due`() {
        val after = LocalDateTime.of(day, LocalTime.of(15, 0))
        assertTrue(task().isOverdue(after))
        assertFalse(task(done = true).isOverdue(after))
        assertFalse(task().isOverdue(LocalDateTime.of(day, LocalTime.of(13, 0))))
    }

    @Test
    fun `urgent means high priority and not done`() {
        assertTrue(task(priority = Priority.HIGH).isUrgent)
        assertFalse(task(priority = Priority.HIGH, done = true).isUrgent)
        assertFalse(task(priority = Priority.LOW).isUrgent)
    }

    @Test
    fun `polymorphism - Task and SubTask are both BaseItem`() {
        val items: List<BaseItem> = listOf(task(done = true), SubTask(1, "Việc nhỏ", isDone = false))
        assertEquals(listOf(true, false), items.map { it.isDone })
        assertTrue(items[0].describe().contains("Ôn chương 3"))
    }
}
