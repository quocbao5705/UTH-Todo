package com.example.uthtodo.data.firebase

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Cấu hình đổi từ xa, không cần cập nhật app.
 * Đổi trong Firebase Console -> Remote Config:
 *   home_motivation : câu động viên trên Trang chủ (để trống = dùng câu mặc định theo tiến độ)
 *   home_greeting   : lời chào, ví dụ "Chào" / "Xin chào"
 */
interface RemoteConfigRepository {
    val motivation: StateFlow<String?>
    val greeting: StateFlow<String>

    object Default : RemoteConfigRepository {
        override val motivation: StateFlow<String?> = MutableStateFlow(null)
        override val greeting: StateFlow<String> = MutableStateFlow(DEFAULT_GREETING)
    }

    companion object {
        const val KEY_MOTIVATION = "home_motivation"
        const val KEY_GREETING = "home_greeting"
        const val DEFAULT_GREETING = "Chào"
    }
}

class FirebaseRemoteConfigRepository(scope: CoroutineScope) : RemoteConfigRepository {
    private val config = FirebaseRemoteConfig.getInstance()
    private val _motivation = MutableStateFlow<String?>(null)
    private val _greeting = MutableStateFlow(RemoteConfigRepository.DEFAULT_GREETING)
    override val motivation: StateFlow<String?> = _motivation.asStateFlow()
    override val greeting: StateFlow<String> = _greeting.asStateFlow()

    init {
        scope.launch {
            runCatching {
                config.setConfigSettingsAsync(remoteConfigSettings { minimumFetchIntervalInSeconds = 3600 }).await()
                config.setDefaultsAsync(
                    mapOf(
                        RemoteConfigRepository.KEY_MOTIVATION to "",
                        RemoteConfigRepository.KEY_GREETING to RemoteConfigRepository.DEFAULT_GREETING,
                    )
                ).await()
                config.fetchAndActivate().await()
            }
            publish()
        }
    }

    private fun publish() {
        _motivation.value = config.getString(RemoteConfigRepository.KEY_MOTIVATION).ifBlank { null }
        _greeting.value = config.getString(RemoteConfigRepository.KEY_GREETING).ifBlank { RemoteConfigRepository.DEFAULT_GREETING }
    }
}
