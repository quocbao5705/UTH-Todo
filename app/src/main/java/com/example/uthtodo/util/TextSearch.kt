package com.example.uthtodo.util

import java.text.Normalizer

/** Tìm kiếm không phân biệt hoa thường và dấu tiếng Việt: "lap trinh" khớp "Lập trình". */
object TextSearch {
    private val marks = "\\p{Mn}+".toRegex()

    fun fold(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(marks, "")
            .replace('đ', 'd')

    fun matches(text: String, query: String): Boolean = fold(text).contains(fold(query.trim()))
}
