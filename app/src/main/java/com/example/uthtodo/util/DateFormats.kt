package com.example.uthtodo.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/** Định dạng ngày giờ kiểu Việt Nam dùng trong giao diện. */
object DateFormats {
    fun dayName(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "Thứ Hai"
        DayOfWeek.TUESDAY -> "Thứ Ba"
        DayOfWeek.WEDNESDAY -> "Thứ Tư"
        DayOfWeek.THURSDAY -> "Thứ Năm"
        DayOfWeek.FRIDAY -> "Thứ Sáu"
        DayOfWeek.SATURDAY -> "Thứ Bảy"
        DayOfWeek.SUNDAY -> "Chủ Nhật"
    }

    /** "Thứ Ba, 20 tháng 10" */
    fun header(date: LocalDate = LocalDate.now()): String =
        "${dayName(date.dayOfWeek)}, ${date.dayOfMonth} tháng ${date.monthValue}"

    /** "Hôm nay" / "Ngày mai" / "Thứ Năm" / "20/10" */
    fun relativeDay(date: LocalDate, today: LocalDate = LocalDate.now()): String = when {
        date == today -> "Hôm nay"
        date == today.plusDays(1) -> "Ngày mai"
        date == today.minusDays(1) -> "Hôm qua"
        date.isAfter(today) && date.isBefore(today.plusDays(7)) -> dayName(date.dayOfWeek)
        date.year == today.year -> "%02d/%02d".format(date.dayOfMonth, date.monthValue)
        else -> "%02d/%02d/%d".format(date.dayOfMonth, date.monthValue, date.year)
    }

    fun time(t: LocalTime): String = "%02d:%02d".format(t.hour, t.minute)

    /** "Hôm nay, 14:00" */
    fun dayTime(date: LocalDate, t: LocalTime): String = "${relativeDay(date)}, ${time(t)}"

    /** "T4 09/12" / "CN 13/12" (dùng trên nút chọn ngày) */
    fun short(date: LocalDate): String {
        val d = if (date.dayOfWeek == DayOfWeek.SUNDAY) "CN" else "T${date.dayOfWeek.value + 1}"
        return "$d %02d/%02d".format(date.dayOfMonth, date.monthValue)
    }
}
