package com.example.uthtodo.domain.model

enum class ThemeMode(val label: String) { LIGHT("Sáng"), DARK("Tối"), SYSTEM("Tự động") }

enum class AccentColor(val label: String, val argb: Long) {
    BLUE("Xanh dương", 0xFF2F5BEA),
    GREEN("Xanh lá", 0xFF1E8A5C),
    ORANGE("Cam", 0xFFD9480F),
    PURPLE("Tím", 0xFF7B3FE4),
}

/** Toàn bộ cài đặt người dùng, lưu bằng DataStore. */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accent: AccentColor = AccentColor.BLUE,
    val fontScale: Float = 1f,
    val remindEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val dailySummary: Boolean = false,
    val onboardingDone: Boolean = false,
    val permissionsAsked: Boolean = false,
)
