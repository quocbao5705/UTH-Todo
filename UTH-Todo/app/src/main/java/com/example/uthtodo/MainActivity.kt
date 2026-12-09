package com.example.uthtodo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.domain.model.AppSettings
import com.example.uthtodo.ui.navigation.AppNavHost
import com.example.uthtodo.ui.theme.UTHTodoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as UthTodoApp).container
        setContent {
            val settings by container.settingsStore.settings
                .collectAsStateWithLifecycle(initialValue = AppSettings())
            UTHTodoTheme(
                themeMode = settings.themeMode,
                accent = settings.accent,
                fontScale = settings.fontScale,
            ) {
                AppNavHost()
            }
        }
    }
}
