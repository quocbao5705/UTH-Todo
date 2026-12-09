package com.example.uthtodo.data

import com.example.uthtodo.data.remote.ApiClient
import com.example.uthtodo.data.remote.TaskDto
import com.example.uthtodo.data.remote.toDomain
import com.example.uthtodo.data.remote.toDto
import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.domain.model.Priority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class TaskDtoTest {
    private val json = """
        {"id":3,"title":"Đi chợ","category":"life","date":"2026-10-20","time":"17:30",
         "priority":"high","remind":false,"done":true,
         "subtasks":[{"id":1,"title":"Rau","done":true},{"title":"Thịt"}],"extra":"bỏ qua"}
    """.trimIndent()

    @Test
    fun `parse api json into domain task`() {
        val task = ApiClient.json.decodeFromString<TaskDto>(json).toDomain()!!
        assertEquals(3, task.id)
        assertEquals(Category.LIFE, task.category)
        assertEquals(Priority.HIGH, task.priority)
        assertEquals(LocalDate.of(2026, 10, 20), task.date)
        assertEquals(LocalTime.of(17, 30), task.time)
        assertEquals(listOf(1, 2), task.subtasks.map { it.id })
    }

    @Test
    fun `shift days moves sample data to today`() {
        val task = ApiClient.json.decodeFromString<TaskDto>(json).toDomain(shiftDays = 2)!!
        assertEquals(LocalDate.of(2026, 10, 22), task.date)
    }

    @Test
    fun `round trip keeps data`() {
        val task = ApiClient.json.decodeFromString<TaskDto>(json).toDomain()!!
        assertEquals(task, task.toDto().toDomain())
    }

    @Test
    fun `blank title is skipped`() {
        assertNull(TaskDto(id = 1, title = " ").toDomain())
    }
}
