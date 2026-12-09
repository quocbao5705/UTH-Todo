package com.example.uthtodo.data

import com.example.uthtodo.data.auth.AuthValidator
import com.example.uthtodo.data.auth.OtpService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OtpAndValidatorTest {
    @Test
    fun `otp has 5 digits and verifies`() {
        val otp = OtpService()
        val code = otp.send("SV@ut.edu.vn")
        assertEquals(OtpService.OTP_LENGTH, code.length)
        assertTrue(code.all { it.isDigit() })
        assertTrue(otp.verify("sv@ut.edu.vn", code))
        assertFalse(otp.verify("sv@ut.edu.vn", "00000".takeIf { it != code } ?: "11111"))
    }

    @Test
    fun `otp expires after 5 minutes`() {
        var time = 0L
        val otp = OtpService { time }
        val code = otp.send("a@b.co")
        time = 5 * 60 * 1000L + 1
        assertFalse(otp.verify("a@b.co", code))
    }

    @Test
    fun `email validation`() {
        assertNotNull(AuthValidator.emailError(""))
        assertNotNull(AuthValidator.emailError("abc"))
        assertNull(AuthValidator.emailError("sinhvien@ut.edu.vn"))
    }

    @Test
    fun `password needs at least 6 characters`() {
        assertNotNull(AuthValidator.passwordError("12345"))
        assertNull(AuthValidator.passwordError("123456"))
    }
}
