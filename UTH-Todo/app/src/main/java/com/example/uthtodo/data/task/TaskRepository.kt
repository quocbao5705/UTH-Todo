package com.example.uthtodo.data.task

import com.example.uthtodo.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDateTime

/** Kết quả lần gọi API gần nhất, hiện ở Cài đặt để dễ kiểm tra khi demo. */
data class ApiCallLog(
    val method: String,
    val path: String,
    val result: String,
    val success: Boolean,
    val time: LocalDateTime = LocalDateTime.now(),
)

enum class DataSource { API, BUNDLED_SAMPLE, STORED }

/**
 * Tầng Repository trong MVVM: ViewModel chỉ gọi các hàm ở đây,
 * không cần biết dữ liệu đến từ API, file trên máy hay Firestore.
 */
interface TaskRepository {
    /** Danh sách công việc của người đang đăng nhập (tự cập nhật khi có thay đổi). */
    val tasks: Flow<List<Task>>
    val lastApiCall: StateFlow<ApiCallLog?>

    fun task(id: Int): Flow<Task?>

    /** Lần đầu mở app: nạp dữ liệu mẫu từ API (GET /mock/teach/tasks). */
    suspend fun ensureLoaded(): DataSource
    /** Nút "Đặt lại dữ liệu mẫu". */
    suspend fun resetToSample(): DataSource
    /** GET /mock/teach/tasks/{id} khi mở màn Chi tiết. */
    suspend fun fetchRemote(id: Int): Result<Task>

    suspend fun add(task: Task): Task
    suspend fun update(task: Task)
    suspend fun toggleDone(id: Int)
    suspend fun delete(id: Int)
}
