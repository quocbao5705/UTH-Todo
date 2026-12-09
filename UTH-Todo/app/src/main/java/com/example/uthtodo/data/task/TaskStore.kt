package com.example.uthtodo.data.task

import com.example.uthtodo.domain.model.Task
import kotlinx.coroutines.flow.Flow

/**
 * Nơi LƯU công việc của một người dùng.
 * Có 2 bản: [LocalTaskStore] (file trên máy) và FirestoreTaskStore (Firebase).
 */
interface TaskStore {
    val tasks: Flow<List<Task>>
    suspend fun snapshot(): List<Task>
    suspend fun upsert(task: Task)
    suspend fun delete(id: Int)
    suspend fun replaceAll(tasks: List<Task>)
    /** Đã từng nạp dữ liệu mẫu chưa (để không nạp lại khi người dùng xóa hết việc). */
    suspend fun isSeeded(): Boolean
}
