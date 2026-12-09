package com.example.uthtodo.data.auth

import android.content.Context
import androidx.core.net.toUri
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.uthtodo.domain.model.AuthProvider
import com.example.uthtodo.domain.model.UserProfile
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Đăng nhập bằng Firebase Authentication: Email/Mật khẩu, Google và Khách (ẩn danh).
 * Nếu Firebase chưa bật đăng nhập ẩn danh thì chế độ Khách chuyển sang lưu trên máy.
 */
class FirebaseAuthRepository(
    private val appContext: Context,
    private val localFallback: LocalAuthRepository,
) : AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val prefs = appContext.getSharedPreferences("uth_firebase_auth", Context.MODE_PRIVATE)
    private var localGuestActive: Boolean
        get() = prefs.getBoolean("local_guest", false)
        set(value) = prefs.edit().putBoolean("local_guest", value).apply()

    private val _currentUser = MutableStateFlow(computeUser())
    override val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()
    override val isCloud: Boolean = true

    init {
        auth.addAuthStateListener { _currentUser.value = computeUser() }
    }

    private fun computeUser(): UserProfile? =
        auth.currentUser?.toProfile() ?: if (localGuestActive) localFallback.guestProfile() else null

    private fun FirebaseUser.toProfile(): UserProfile {
        val provider = when {
            isAnonymous -> AuthProvider.GUEST
            providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID } -> AuthProvider.GOOGLE
            else -> AuthProvider.EMAIL
        }
        val mail = email.orEmpty()
        val name = displayName?.takeIf { it.isNotBlank() }
            ?: if (provider == AuthProvider.GUEST) "Khách" else mail.substringBefore('@')
        // Ảnh lưu trên máy (khi chưa tải lên được Firebase Storage) được ưu tiên hiển thị
        val photo = LocalAuthRepository.findAvatarFile(appContext, uid) ?: photoUrl?.toString()
        return UserProfile(uid, name, if (provider == AuthProvider.GUEST) "Chưa liên kết tài khoản" else mail, photo, provider)
    }

    private fun publish(user: FirebaseUser): UserProfile = user.toProfile().also { _currentUser.value = it }

    override suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> = runCatching {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        publish(result.user ?: throw AuthException("Đăng nhập thất bại"))
    }

    override suspend fun register(name: String, email: String, password: String): Result<UserProfile> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: throw AuthException("Đăng ký thất bại")
        user.updateProfile(userProfileChangeRequest { displayName = name.trim() }).await()
        user.reload().await()
        publish(auth.currentUser ?: user)
    }

    override suspend fun signInWithGoogle(activityContext: Context): Result<UserProfile> = runCatching {
        // default_web_client_id được plugin google-services tự sinh từ google-services.json
        val resId = appContext.resources.getIdentifier("default_web_client_id", "string", appContext.packageName)
        if (resId == 0) throw AuthException("Chưa bật đăng nhập Google trong Firebase Console.")
        val option = GetSignInWithGoogleOption.Builder(appContext.getString(resId)).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val response = CredentialManager.create(activityContext).getCredential(activityContext, request)
        val credential = response.credential
        if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            throw AuthException("Không nhận được tài khoản Google hợp lệ.")
        }
        val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val result = auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
        localGuestActive = false
        publish(result.user ?: throw AuthException("Đăng nhập Google thất bại"))
    }

    override suspend fun signInAsGuest(): Result<UserProfile> = runCatching {
        try {
            val result = auth.signInAnonymously().await()
            localGuestActive = false
            publish(result.user ?: throw AuthException("Không vào được chế độ khách"))
        } catch (e: Exception) {
            // Firebase chưa bật "Anonymous" -> dùng khách lưu trên máy
            localGuestActive = true
            localFallback.guestProfile().also { _currentUser.value = it }
        }
    }

    override suspend fun resetPassword(email: String, newPassword: String): Result<String> = runCatching {
        // Firebase không cho đặt mật khẩu trực tiếp khi chưa đăng nhập:
        // gửi link đặt lại mật khẩu về email, người dùng mở link để hoàn tất.
        auth.sendPasswordResetEmail(email.trim()).await()
        "Đã gửi link đặt lại mật khẩu tới ${email.trim()}. Mở email và nhập mật khẩu mới để hoàn tất."
    }

    override suspend fun updateDisplayName(name: String): Result<UserProfile> = runCatching {
        val user = auth.currentUser ?: throw AuthException("Tài khoản khách không đổi tên được.")
        user.updateProfile(userProfileChangeRequest { displayName = name.trim() }).await()
        user.reload().await()
        publish(auth.currentUser ?: user)
    }

    override suspend fun updateAvatar(jpegBytes: ByteArray): Result<UserProfile> = runCatching {
        val user = auth.currentUser
        if (user == null) {
            // Khách lưu trên máy
            val path = LocalAuthRepository.saveAvatarFile(appContext, LocalAuthRepository.GUEST_UID, jpegBytes)
            return@runCatching localFallback.guestProfile().copy(photoUrl = path).also { _currentUser.value = it }
        }
        // Firebase Storage: avatars/{uid}.jpg. Nếu project chưa bật Storage hoặc mất mạng
        // thì lưu ảnh trên máy để người dùng vẫn thấy ảnh mới.
        val uploaded = runCatching {
            val ref = FirebaseStorage.getInstance().reference.child("avatars/${user.uid}.jpg")
            ref.putBytes(jpegBytes).await()
            val url = ref.downloadUrl.await().toString() + "&t=${System.currentTimeMillis()}"
            user.updateProfile(userProfileChangeRequest { photoUri = url.toUri() }).await()
            user.reload().await()
        }
        if (uploaded.isSuccess) LocalAuthRepository.deleteAvatarFiles(appContext, user.uid)
        else LocalAuthRepository.saveAvatarFile(appContext, user.uid, jpegBytes)
        publish(auth.currentUser ?: user)
    }

    override suspend fun signOut() {
        auth.signOut()
        localGuestActive = false
        _currentUser.value = null
    }
}
