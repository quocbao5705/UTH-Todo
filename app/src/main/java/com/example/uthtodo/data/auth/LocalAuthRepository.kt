package com.example.uthtodo.data.auth

import android.content.Context
import android.net.Uri
import com.example.uthtodo.domain.model.AuthProvider
import com.example.uthtodo.domain.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest

/**
 * Đăng nhập chế độ offline (chưa cấu hình Firebase): tài khoản lưu trong máy.
 * Mật khẩu không lưu thẳng mà lưu dạng băm SHA-256.
 */
class LocalAuthRepository(private val context: Context) : AuthRepository {

    @Serializable
    private data class LocalAccount(val name: String, val email: String, val passwordHash: String, val photo: String? = null)

    @Serializable
    private data class SavedUser(val uid: String, val name: String, val email: String, val photo: String?, val provider: String)

    private val prefs = context.getSharedPreferences("uth_local_auth", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    private val _currentUser = MutableStateFlow(loadSavedUser())
    override val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()
    override val isCloud: Boolean = false

    // ---------- Lưu trữ ----------
    private fun accounts(): MutableMap<String, LocalAccount> =
        prefs.getString(KEY_ACCOUNTS, null)
            ?.let { runCatching { json.decodeFromString<Map<String, LocalAccount>>(it) }.getOrNull() }
            ?.toMutableMap() ?: mutableMapOf()

    private fun saveAccounts(map: Map<String, LocalAccount>) {
        prefs.edit().putString(KEY_ACCOUNTS, json.encodeToString(map)).apply()
    }

    private fun loadSavedUser(): UserProfile? =
        prefs.getString(KEY_CURRENT, null)
            ?.let { runCatching { json.decodeFromString<SavedUser>(it) }.getOrNull() }
            ?.let { UserProfile(it.uid, it.name, it.email, it.photo, AuthProvider.valueOf(it.provider)) }

    private fun setCurrent(user: UserProfile?) {
        if (user == null) prefs.edit().remove(KEY_CURRENT).apply()
        else prefs.edit().putString(
            KEY_CURRENT,
            json.encodeToString(SavedUser(user.uid, user.displayName, user.email, user.photoUrl, user.provider.name))
        ).apply()
        _currentUser.value = user
    }

    private fun hash(text: String): String =
        MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }

    private fun uidFor(email: String) = "local_" + hash(email.lowercase()).take(16)

    private fun LocalAccount.toProfile() = UserProfile(uidFor(email), name, email, photo, AuthProvider.EMAIL)

    // ---------- Chức năng ----------
    override suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> = runCatching {
        val account = accounts()[email.trim().lowercase()] ?: throw AuthException("Tài khoản không tồn tại. Hãy đăng ký trước.")
        if (account.passwordHash != hash(password)) throw AuthException("Email hoặc mật khẩu không đúng.")
        account.toProfile().also(::setCurrent)
    }

    override suspend fun register(name: String, email: String, password: String): Result<UserProfile> = runCatching {
        val key = email.trim().lowercase()
        val map = accounts()
        if (map.containsKey(key)) throw AuthException("Email này đã được dùng cho một tài khoản khác.")
        val account = LocalAccount(name.trim(), email.trim(), hash(password))
        map[key] = account
        saveAccounts(map)
        account.toProfile().also(::setCurrent)
    }

    override suspend fun signInWithGoogle(activityContext: Context): Result<UserProfile> =
        Result.failure(AuthException("Đăng nhập Google cần cấu hình Firebase (thêm file google-services.json)."))

    override suspend fun signInAsGuest(): Result<UserProfile> = runCatching {
        guestProfile().also(::setCurrent)
    }

    fun guestProfile() = UserProfile(GUEST_UID, "Khách", "Chưa đăng nhập", null, AuthProvider.GUEST)

    override suspend fun resetPassword(email: String, newPassword: String): Result<String> = runCatching {
        val key = email.trim().lowercase()
        val map = accounts()
        val account = map[key] ?: throw AuthException("Không tìm thấy tài khoản với email này.")
        map[key] = account.copy(passwordHash = hash(newPassword))
        saveAccounts(map)
        "Đổi mật khẩu thành công. Hãy đăng nhập bằng mật khẩu mới."
    }

    override suspend fun updateDisplayName(name: String): Result<UserProfile> = runCatching {
        val user = _currentUser.value ?: throw AuthException("Bạn chưa đăng nhập")
        val updated = user.copy(displayName = name.trim())
        updateAccount(updated)
        updated.also(::setCurrent)
    }

    override suspend fun updateAvatar(jpegBytes: ByteArray): Result<UserProfile> = runCatching {
        val user = _currentUser.value ?: throw AuthException("Bạn chưa đăng nhập")
        val updated = user.copy(photoUrl = saveAvatarFile(context, user.uid, jpegBytes))
        updateAccount(updated)
        updated.also(::setCurrent)
    }

    private fun updateAccount(user: UserProfile) {
        val key = user.email.lowercase()
        val map = accounts()
        map[key]?.let { map[key] = it.copy(name = user.displayName, photo = user.photoUrl); saveAccounts(map) }
    }

    override suspend fun signOut() = setCurrent(null)

    companion object {
        private const val KEY_ACCOUNTS = "accounts"
        private const val KEY_CURRENT = "current_user"
        const val GUEST_UID = "local_guest"

        /** Lưu ảnh đại diện vào bộ nhớ app, tên file có thời gian để ảnh mới không bị cache cũ. */
        suspend fun saveAvatarFile(context: Context, uid: String, bytes: ByteArray): String =
            withContext(Dispatchers.IO) {
                val dir = File(context.filesDir, "avatars").apply { mkdirs() }
                dir.listFiles { f -> f.name.startsWith(uid) }?.forEach { it.delete() }
                val file = File(dir, "${uid}_${System.currentTimeMillis()}.jpg")
                file.writeBytes(bytes)
                Uri.fromFile(file).toString()
            }

        /** Ảnh đại diện đang lưu trên máy của [uid], nếu có. */
        fun findAvatarFile(context: Context, uid: String): String? =
            File(context.filesDir, "avatars").listFiles { f -> f.name.startsWith("${uid}_") }
                ?.maxByOrNull { it.lastModified() }
                ?.let { Uri.fromFile(it).toString() }

        fun deleteAvatarFiles(context: Context, uid: String) {
            File(context.filesDir, "avatars").listFiles { f -> f.name.startsWith("${uid}_") }?.forEach { it.delete() }
        }
    }
}
