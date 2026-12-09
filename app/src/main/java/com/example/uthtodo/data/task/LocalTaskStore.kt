package com.example.uthtodo.data.task

import android.content.Context
import com.example.uthtodo.data.remote.ApiClient
import com.example.uthtodo.data.remote.TaskDto
import com.example.uthtodo.data.remote.toDomain
import com.example.uthtodo.data.remote.toDto
import com.example.uthtodo.domain.model.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

/** Lưu công việc vào file JSON trong bộ nhớ riêng của app (chế độ offline / khách). */
class LocalTaskStore(context: Context, uid: String) : TaskStore {
    private val file = File(File(context.filesDir, "tasks").apply { mkdirs() }, "$uid.json")
    private val mutex = Mutex()
    private val state = MutableStateFlow<List<Task>?>(null)

    override val tasks: Flow<List<Task>> = flow {
        load()
        emitAll(state.filterNotNull())
    }

    private suspend fun ensureLoaded(): List<Task> {
        state.value?.let { return it }
        val loaded = withContext(Dispatchers.IO) {
            if (!file.exists()) emptyList()
            else runCatching {
                ApiClient.json.decodeFromString<List<TaskDto>>(file.readText()).mapNotNull { it.toDomain() }
            }.getOrDefault(emptyList())
        }
        state.value = loaded
        return loaded
    }

    suspend fun load() { mutex.withLock { ensureLoaded() } }

    private suspend fun save(list: List<Task>) {
        state.value = list.sortedBy { it.id }
        withContext(Dispatchers.IO) {
            file.writeText(ApiClient.json.encodeToString(list.map { it.toDto() }))
        }
    }

    override suspend fun snapshot(): List<Task> = mutex.withLock { ensureLoaded() }

    override suspend fun upsert(task: Task) = mutex.withLock {
        val list = ensureLoaded()
        save(if (list.any { it.id == task.id }) list.map { if (it.id == task.id) task else it } else list + task)
    }

    override suspend fun delete(id: Int) = mutex.withLock {
        save(ensureLoaded().filterNot { it.id == id })
    }

    override suspend fun replaceAll(tasks: List<Task>) = mutex.withLock { save(tasks) }

    override suspend fun isSeeded(): Boolean = withContext(Dispatchers.IO) { file.exists() }
}
