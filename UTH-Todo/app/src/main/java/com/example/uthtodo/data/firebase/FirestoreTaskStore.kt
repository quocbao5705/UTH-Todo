package com.example.uthtodo.data.firebase

import com.example.uthtodo.data.remote.SubTaskDto
import com.example.uthtodo.data.remote.TaskDto
import com.example.uthtodo.data.remote.toDomain
import com.example.uthtodo.data.remote.toDto
import com.example.uthtodo.data.task.TaskStore
import com.example.uthtodo.domain.model.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Lưu công việc trên Cloud Firestore:
 *   users/{uid}            -> { seeded: true }
 *   users/{uid}/tasks/{id} -> dữ liệu công việc
 * Firestore tự lưu bộ đệm offline nên mất mạng vẫn dùng được, có mạng lại sẽ tự đồng bộ.
 */
class FirestoreTaskStore(uid: String) : TaskStore {
    private val userDoc = FirebaseFirestore.getInstance().collection("users").document(uid)
    private val col = userDoc.collection("tasks")

    override val tasks: Flow<List<Task>> = callbackFlow {
        val registration = col.addSnapshotListener { snap, error ->
            if (error != null) { trySend(emptyList()); return@addSnapshotListener }
            val list = snap?.documents.orEmpty().mapNotNull { it.data?.let(::fromMap)?.toDomain() }
            trySend(list.sortedBy { it.id })
        }
        awaitClose { registration.remove() }
    }

    override suspend fun snapshot(): List<Task> =
        col.get().await().documents.mapNotNull { it.data?.let(::fromMap)?.toDomain() }

    override suspend fun upsert(task: Task) {
        col.document(task.id.toString()).set(toMap(task.toDto())).await()
    }

    override suspend fun delete(id: Int) {
        col.document(id.toString()).delete().await()
    }

    override suspend fun replaceAll(tasks: List<Task>) {
        val db = FirebaseFirestore.getInstance()
        val old = col.get().await().documents
        db.runBatch { batch ->
            old.forEach { batch.delete(it.reference) }
            tasks.forEach { batch.set(col.document(it.id.toString()), toMap(it.toDto())) }
            batch.set(userDoc, mapOf("seeded" to true), SetOptions.merge())
        }.await()
    }

    override suspend fun isSeeded(): Boolean =
        runCatching { userDoc.get().await().getBoolean("seeded") == true }.getOrDefault(false)

    private fun toMap(dto: TaskDto): Map<String, Any> = mapOf(
        "id" to dto.id,
        "title" to dto.title,
        "note" to dto.note,
        "category" to dto.category,
        "date" to dto.date,
        "time" to dto.time,
        "priority" to dto.priority,
        "remind" to dto.remind,
        "done" to dto.done,
        "subtasks" to dto.subtasks.map { mapOf("id" to (it.id ?: 0), "title" to it.title, "done" to it.done) },
    )

    @Suppress("UNCHECKED_CAST")
    private fun fromMap(m: Map<String, Any?>): TaskDto = TaskDto(
        id = (m["id"] as? Number)?.toInt() ?: 0,
        title = m["title"] as? String ?: "",
        note = m["note"] as? String ?: "",
        category = m["category"] as? String ?: "study",
        date = m["date"] as? String ?: "",
        time = m["time"] as? String ?: "09:00",
        priority = m["priority"] as? String ?: "medium",
        remind = m["remind"] as? Boolean ?: true,
        done = m["done"] as? Boolean ?: false,
        subtasks = (m["subtasks"] as? List<Map<String, Any?>>).orEmpty().map {
            SubTaskDto((it["id"] as? Number)?.toInt(), it["title"] as? String ?: "", it["done"] as? Boolean ?: false)
        },
    )
}
