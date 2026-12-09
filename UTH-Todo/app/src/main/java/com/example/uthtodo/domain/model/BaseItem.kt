package com.example.uthtodo.domain.model

/**
 * TRỪU TƯỢNG (Abstraction) + KẾ THỪA (Inheritance)
 *
 * Lớp cha chung cho mọi "việc" trong app (việc lớn [Task] và việc nhỏ [SubTask]).
 * Lớp trừu tượng chỉ nói một việc CÓ GÌ (id, tiêu đề, đã xong chưa),
 * còn chi tiết thế nào do lớp con tự quyết định.
 */
abstract class BaseItem {
    abstract val id: Int
    abstract val title: String
    abstract val isDone: Boolean

    /** ĐA HÌNH: mỗi lớp con mô tả bản thân theo cách riêng. */
    abstract fun describe(): String

    /** Hàm dùng chung cho mọi lớp con, không cần viết lại. */
    fun statusLabel(): String = if (isDone) "Đã xong" else "Chưa xong"
}
