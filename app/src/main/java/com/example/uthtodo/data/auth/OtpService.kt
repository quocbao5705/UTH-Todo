package com.example.uthtodo.data.auth

import kotlin.random.Random

/**
 * Tạo và kiểm tra mã OTP cho luồng Quên mật khẩu.
 * Firebase không gửi OTP dạng số qua email, nên mã được tạo ngay trong app
 * và hiện lên màn hình để demo luồng truyền dữ liệu giữa các màn.
 */
class OtpService(private val clock: () -> Long = System::currentTimeMillis) {
    private data class Entry(val code: String, val expiresAt: Long)

    private val codes = mutableMapOf<String, Entry>()

    fun send(email: String): String {
        val code = (1..OTP_LENGTH).joinToString("") { Random.nextInt(0, 10).toString() }
        codes[email.lowercase()] = Entry(code, clock() + VALID_MILLIS)
        return code
    }

    fun verify(email: String, code: String): Boolean {
        val entry = codes[email.lowercase()] ?: return false
        return entry.code == code && clock() <= entry.expiresAt
    }

    companion object {
        const val OTP_LENGTH = 5
        private const val VALID_MILLIS = 5 * 60 * 1000L
    }
}
