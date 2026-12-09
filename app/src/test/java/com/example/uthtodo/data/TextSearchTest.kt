package com.example.uthtodo.data

import com.example.uthtodo.util.TextSearch
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextSearchTest {
    @Test
    fun `search ignores Vietnamese accents and case`() {
        assertTrue(TextSearch.matches("Nộp bài tập Lập trình di động", "lap trinh"))
        assertTrue(TextSearch.matches("Đi chợ mua đồ", "di cho"))
        assertTrue(TextSearch.matches("Ôn chương 3", "ÔN"))
        assertFalse(TextSearch.matches("Gọi điện về nhà", "toan"))
    }
}
