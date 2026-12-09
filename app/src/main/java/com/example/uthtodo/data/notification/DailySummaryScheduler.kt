package com.example.uthtodo.data.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.uthtodo.UthTodoApp
import com.example.uthtodo.domain.model.TaskStats
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/** "Tổng kết mỗi ngày": 20:00 hằng ngày báo số việc đã xong / còn lại. */
object DailySummaryScheduler {
    private const val NAME = "daily_summary"
    private val AT: LocalTime = LocalTime.of(20, 0)

    fun setEnabled(context: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(context.applicationContext)
        if (!enabled) { wm.cancelUniqueWork(NAME); return }
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(AT)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val request = PeriodicWorkRequestBuilder<DailySummaryWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(Duration.between(now, next).toMillis(), TimeUnit.MILLISECONDS)
            .build()
        wm.enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }
}

class DailySummaryWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as UthTodoApp).container
        val settings = container.settingsStore.current()
        if (!settings.dailySummary) return Result.success()
        val stats = TaskStats(container.taskRepository.tasks.first())
        val left = stats.todayTotal - stats.todayDone
        NotificationHelper.show(
            applicationContext,
            id = 900_001,
            title = "Tổng kết hôm nay",
            text = if (stats.todayTotal == 0) "Hôm nay bạn không có việc nào. Lên kế hoạch cho ngày mai nhé!"
            else "Bạn đã xong ${stats.todayDone}/${stats.todayTotal} việc." + if (left > 0) " Còn $left việc chưa xong." else " Tuyệt vời!",
            channel = NotificationHelper.CHANNEL_PUSH,
            silent = !settings.soundEnabled,
        )
        return Result.success()
    }
}
