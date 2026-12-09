package com.example.uthtodo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.data.notification.NotificationHelper
import com.example.uthtodo.domain.model.AppSettings
import com.example.uthtodo.ui.navigation.AppNavHost
import com.example.uthtodo.ui.theme.UTHTodoTheme

class MainActivity : ComponentActivity() {
    /** Mã công việc khi người dùng bấm vào thông báo nhắc việc. */
    private val pendingTaskId = mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        readTaskId(intent)
        val container = (application as UthTodoApp).container
        setContent {
            val settings by container.settingsStore.settings
                .collectAsStateWithLifecycle(initialValue = AppSettings())
            val openTaskId by pendingTaskId
            UTHTodoTheme(
                themeMode = settings.themeMode,
                accent = settings.accent,
                fontScale = settings.fontScale,
            ) {
                AppNavHost(openTaskId = openTaskId, onTaskOpened = { pendingTaskId.value = null })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readTaskId(intent)
    }

    private fun readTaskId(intent: Intent?) {
        intent?.getIntExtra(NotificationHelper.EXTRA_TASK_ID, -1)?.takeIf { it >= 0 }?.let { pendingTaskId.value = it }
    }
}
