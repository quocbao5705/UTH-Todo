package com.example.uthtodo.di

import android.content.Context
import com.example.uthtodo.data.local.SettingsStore

/**
 * Nơi tạo và giữ các đối tượng dùng chung trong app (Dependency Injection thủ công).
 * ViewModel lấy repository từ đây, nhờ vậy màn hình không phải tự tạo dữ liệu.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val settingsStore = SettingsStore(appContext)
}
