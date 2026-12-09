package com.example.uthtodo.domain.model

/** Người dùng đang đăng nhập. */
data class UserProfile(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String? = null,
    val provider: AuthProvider = AuthProvider.EMAIL,
) {
    /** Chữ cái viết tắt hiển thị trên avatar, ví dụ "Minh Anh" -> "MA". */
    val initials: String
        get() {
            val source = displayName.ifBlank { email.substringBefore('@') }
            val words = source.trim().split(" ").filter { it.isNotBlank() }
            return when {
                words.isEmpty() -> "U"
                words.size == 1 -> words[0].take(2).uppercase()
                else -> (words.first().take(1) + words.last().take(1)).uppercase()
            }
        }

    val isGuest: Boolean get() = provider == AuthProvider.GUEST
}

enum class AuthProvider(val label: String) {
    GOOGLE("Google"),
    EMAIL("Email"),
    GUEST("Khách"),
}
