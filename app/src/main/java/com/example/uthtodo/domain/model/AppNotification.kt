package com.example.uthtodo.domain.model

import java.time.LocalDateTime

/**
 * Thông báo trong app.
 *
 * TRỪU TƯỢNG + KẾ THỪA + ĐA HÌNH:
 * Lớp cha [AppNotification] khai báo thông báo nào cũng có tiêu đề, nội dung, loại.
 * Mỗi lớp con tự `override` tiêu đề/nội dung/loại riêng. Màn hình chỉ gọi
 * `notification.title`, `notification.message`... mà không cần biết là loại nào.
 */
sealed class AppNotification {
    abstract val key: String
    abstract val time: LocalDateTime
    abstract val title: String
    abstract val message: String
    abstract val kind: NotificationKind
    open val taskId: Int? = null

    class DueSoon(private val task: Task) : AppNotification() {
        override val key = "due_${task.id}_${task.dueAt}"
        override val time: LocalDateTime = task.dueAt.minusMinutes(15)
        override val title = "Sắp đến hạn"
        override val message = "${task.title} lúc ${"%02d:%02d".format(task.time.hour, task.time.minute)}."
        override val kind = NotificationKind.DUE_SOON
        override val taskId: Int = task.id
    }

    class Overdue(private val task: Task) : AppNotification() {
        override val key = "overdue_${task.id}_${task.dueAt}"
        override val time: LocalDateTime = task.dueAt
        override val title = "Đã quá hạn"
        override val message = "${task.title} vẫn chưa xong."
        override val kind = NotificationKind.OVERDUE
        override val taskId: Int = task.id
    }

    class Congrats(private val doneCount: Int, private val categoryLabel: String, override val time: LocalDateTime) :
        AppNotification() {
        override val key = "congrats_${categoryLabel}_${time.toLocalDate()}_$doneCount"
        override val title = "Làm tốt lắm!"
        override val message = "Bạn đã xong $doneCount việc ${categoryLabel.lowercase()} hôm nay."
        override val kind = NotificationKind.CONGRATS
    }

    class Reminder(private val task: Task) : AppNotification() {
        override val key = "remind_${task.id}_${task.date}"
        /** Nhắc từ 8 giờ sáng hôm trước. */
        override val time: LocalDateTime = task.date.minusDays(1).atTime(8, 0)
        override val title = "Nhắc việc"
        override val message = "${task.title} vào ${task.date.dayOfMonth}/${task.date.monthValue}."
        override val kind = NotificationKind.REMINDER
        override val taskId: Int = task.id
    }
}

enum class NotificationKind { DUE_SOON, OVERDUE, CONGRATS, REMINDER }
