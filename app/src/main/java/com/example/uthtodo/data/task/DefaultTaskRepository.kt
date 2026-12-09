package com.example.uthtodo.data.task

import com.example.uthtodo.data.auth.AuthRepository
import com.example.uthtodo.data.remote.TaskApi
import com.example.uthtodo.data.remote.toDomain
import com.example.uthtodo.data.remote.toDto
import com.example.uthtodo.domain.model.Task
import com.example.uthtodo.domain.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Response
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Cách dữ liệu chạy:
 * - ĐỌC: luôn đọc từ [TaskStore] (file trên máy hoặc Firestore) -> màn hình cập nhật ngay.
 * - GHI: lưu vào [TaskStore] trước, sau đó gọi API của thầy (POST/PATCH/DELETE) ở nền.
 *   Mock API trả về dữ liệu mẫu cố định nên không dùng làm nơi lưu thật.
 * - NẠP LẦN ĐẦU: GET /mock/teach/tasks, lỗi thì dùng [SampleTasks].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DefaultTaskRepository(
    private val api: TaskApi,
    authRepository: AuthRepository,
    private val storeFactory: (UserProfile) -> TaskStore,
    private val appScope: CoroutineScope,
    private val listener: TaskChangeListener = TaskChangeListener.None,
) : TaskRepository {

    /** Đổi người dùng (đăng nhập / đăng xuất) thì đổi nơi lưu tương ứng. */
    private val currentStore: StateFlow<TaskStore?> = authRepository.currentUser
        .distinctUntilChangedBy { it?.uid }
        .map { user -> user?.let(storeFactory) }
        .stateIn(appScope, SharingStarted.Eagerly, null)

    override val tasks: Flow<List<Task>> = currentStore.flatMapLatest { it?.tasks ?: flowOf(emptyList()) }

    private val _lastApiCall = MutableStateFlow<ApiCallLog?>(null)
    override val lastApiCall: StateFlow<ApiCallLog?> = _lastApiCall.asStateFlow()

    private suspend fun store(): TaskStore = currentStore.filterNotNull().first()

    override fun task(id: Int): Flow<Task?> = tasks.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun ensureLoaded(): DataSource {
        val store = store()
        if (store.isSeeded()) return DataSource.STORED
        return seed(store)
    }

    override suspend fun resetToSample(): DataSource = seed(store())

    private suspend fun seed(store: TaskStore): DataSource {
        val (list, source) = try {
            val dtos = api.getTasks()
            log("GET", "/mock/teach/tasks", "200 OK · ${dtos.size} việc", true)
            // Dữ liệu mẫu của API có ngày cố định (vd 2026-10-20) -> dời về hôm nay để demo
            val anchor = dtos.mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
                .groupingBy { it }.eachCount().maxByOrNull { it.value }?.key
            val shift = anchor?.let { ChronoUnit.DAYS.between(it, LocalDate.now()) } ?: 0L
            dtos.mapNotNull { it.toDomain(shift) } to DataSource.API
        } catch (e: Exception) {
            log("GET", "/mock/teach/tasks", describe(e), false)
            SampleTasks.create() to DataSource.BUNDLED_SAMPLE
        }
        store.replaceAll(list)
        list.forEach(listener::onTaskSaved)
        return source
    }

    override suspend fun fetchRemote(id: Int): Result<Task> = try {
        val dto = api.getTask(id)
        log("GET", "/mock/teach/tasks/$id", "200 OK", true)
        dto.toDomain()?.let { Result.success(it) } ?: Result.failure(IllegalStateException("Dữ liệu rỗng"))
    } catch (e: Exception) {
        log("GET", "/mock/teach/tasks/$id", describe(e), false)
        Result.failure(e)
    }

    override suspend fun add(task: Task): Task {
        val store = store()
        val newId = (store.snapshot().maxOfOrNull { it.id } ?: 0) + 1
        val saved = task.copy(id = newId)
        store.upsert(saved)
        listener.onTaskSaved(saved)
        callApi("POST", "/mock/teach/tasks") { api.createTask(saved.toDto()) }
        return saved
    }

    override suspend fun update(task: Task) {
        store().upsert(task)
        listener.onTaskSaved(task)
        callApi("PATCH", "/mock/teach/tasks/${task.id}") { api.updateTask(task.id, task.toDto()) }
    }

    override suspend fun toggleDone(id: Int) {
        val task = store().snapshot().firstOrNull { it.id == id } ?: return
        update(task.toggleDone())
    }

    override suspend fun delete(id: Int) {
        store().delete(id)
        listener.onTaskDeleted(id)
        callApi("DELETE", "/mock/teach/tasks/$id") { api.deleteTask(id) }
    }

    /** Gọi API ở nền, không bắt người dùng chờ. Kết quả ghi vào [lastApiCall]. */
    private fun callApi(method: String, path: String, call: suspend () -> Response<*>) {
        appScope.launch {
            try {
                val res = call()
                log(method, path, "${res.code()} ${res.message()}".trim(), res.isSuccessful)
            } catch (e: Exception) {
                log(method, path, describe(e), false)
            }
        }
    }

    private fun log(method: String, path: String, result: String, ok: Boolean) {
        _lastApiCall.value = ApiCallLog(method, path, result, ok)
    }

    private fun describe(e: Exception): String = when (e) {
        is HttpException -> when (e.code()) {
            401 -> "401 Unauthorized · thiếu hoặc sai MOCK_API_TOKEN"
            else -> "${e.code()} ${e.message()}"
        }
        is java.io.IOException -> "Không kết nối được máy chủ"
        else -> e.message ?: e.javaClass.simpleName
    }
}

/** Báo cho phần khác của app (đặt lịch nhắc việc) khi công việc thay đổi. */
interface TaskChangeListener {
    fun onTaskSaved(task: Task)
    fun onTaskDeleted(id: Int)

    object None : TaskChangeListener {
        override fun onTaskSaved(task: Task) = Unit
        override fun onTaskDeleted(id: Int) = Unit
    }
}
