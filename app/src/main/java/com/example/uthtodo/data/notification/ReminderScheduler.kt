package com.example.uthtodo.data.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.uthtodo.UthTodoApp
import com.example.uthtodo.data.task.TaskChangeListener
import com.example.uthtodo.domain.model.Task
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/**
 * Đặt lịch nhắc việc bằng WorkManager: báo trước 15 phút so với hạn chót.
 * Mỗi công việc một lịch riêng (tên "remind_{id}"), sửa việc thì lịch được thay mới.
 */
class ReminderScheduler(context: Context) : TaskChangeListener {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    override fun onTaskSaved(task: Task) {
        val fireAt = task.dueAt.minusMinutes(REMIND_BEFORE_MINUTES)
        val delay = Duration.between(LocalDateTime.now(), fireAt)
        if (task.isDone || !task.remind || delay.isNegative) {
            cancel(task.id)
            return
        }
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_ID to task.id, KEY_TITLE to task.title, KEY_TIME to "%02d:%02d".format(task.time.hour, task.time.minute)))
            .addTag(TAG)
            .build()
        workManager.enqueueUniqueWork(name(task.id), ExistingWorkPolicy.REPLACE, request)
    }

    override fun onTaskDeleted(id: Int) = cancel(id)

    fun cancel(id: Int) { workManager.cancelUniqueWork(name(id)) }
    fun cancelAll() { workManager.cancelAllWorkByTag(TAG) }

    companion object {
        const val REMIND_BEFORE_MINUTES = 15L
        const val TAG = "uth_reminder"
        const val KEY_ID = "id"
        const val KEY_TITLE = "title"
        const val KEY_TIME = "time"
        private fun name(id: Int) = "remind_$id"
    }
}

/** Chạy khi tới giờ nhắc: kiểm tra cài đặt rồi hiện thông báo. */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as UthTodoApp).container
        val settings = container.settingsStore.current()
        if (!settings.remindEnabled) return Result.success()
        val id = inputData.getInt(ReminderScheduler.KEY_ID, -1)
        // Việc có thể đã xong hoặc bị xóa sau khi đặt lịch
        val task = container.taskRepository.task(id).first()
        if (task == null || task.isDone) return Result.success()
        NotificationHelper.show(
            applicationContext,
            id = id,
            title = "Sắp đến hạn: ${task.title}",
            text = "Còn ${ReminderScheduler.REMIND_BEFORE_MINUTES} phút nữa (lúc ${inputData.getString(ReminderScheduler.KEY_TIME)}). Cố lên nhé!",
            taskId = id,
            silent = !settings.soundEnabled,
        )
        return Result.success()
    }
}
