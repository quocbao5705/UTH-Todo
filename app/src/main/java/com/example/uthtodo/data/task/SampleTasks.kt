package com.example.uthtodo.data.task

import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.domain.model.Priority
import com.example.uthtodo.domain.model.SubTask
import com.example.uthtodo.domain.model.Task
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/**
 * Dữ liệu mẫu dự phòng (giống dữ liệu của API thầy) dùng khi không gọi được API,
 * ví dụ mất mạng hoặc chưa có MOCK_API_TOKEN.
 */
object SampleTasks {
    fun create(today: LocalDate = LocalDate.now()): List<Task> {
        val weekend = today.with(DayOfWeek.SUNDAY).let { if (it.isBefore(today)) today else it }
        return listOf(
            Task(
                1, "Nộp bài tập Lập trình di động",
                note = "Nộp file .zip lên hệ thống của trường. Nhớ kèm ảnh chụp màn hình app chạy trên máy ảo.",
                category = Category.STUDY, date = today, time = LocalTime.of(9, 0), priority = Priority.HIGH,
                isDone = true,
                subtasks = listOf(
                    SubTask(1, "Hoàn thiện màn hình đăng nhập", true),
                    SubTask(2, "Chụp ảnh màn hình app", true),
                    SubTask(3, "Nén file và nộp bài", false),
                )
            ),
            Task(
                2, "Ôn chương 3 – Cấu trúc dữ liệu",
                note = "Tập trung phần cây nhị phân và bảng băm.",
                category = Category.STUDY, date = today, time = LocalTime.of(14, 0), priority = Priority.MEDIUM,
                subtasks = listOf(
                    SubTask(1, "Đọc lại slide bài giảng", true),
                    SubTask(2, "Làm 10 bài tập cuối chương", false),
                )
            ),
            Task(3, "Đi chợ mua đồ cho tuần", category = Category.LIFE, date = today, time = LocalTime.of(17, 30), priority = Priority.LOW),
            Task(4, "Tập thể dục 30 phút", category = Category.LIFE, date = today, time = LocalTime.of(6, 30), isDone = true),
            Task(5, "Gọi điện về nhà", category = Category.LIFE, date = today.plusDays(1), time = LocalTime.of(21, 0), priority = Priority.LOW),
            Task(6, "Họp nhóm đồ án", category = Category.STUDY, date = weekend, time = LocalTime.of(20, 0), priority = Priority.HIGH),
        )
    }
}
