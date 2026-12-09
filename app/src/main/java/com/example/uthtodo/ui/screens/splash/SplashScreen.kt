package com.example.uthtodo.ui.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uthtodo.BuildConfig
import com.example.uthtodo.ui.appViewModelFactory
import com.example.uthtodo.ui.components.UthLogo
import com.example.uthtodo.ui.components.UthWordmark
import com.example.uthtodo.ui.screens.splash.SplashViewModel.Destination
import com.example.uthtodo.ui.theme.UthBlue

@Composable
fun SplashScreen(
    onFinished: (Destination) -> Unit,
    viewModel: SplashViewModel = viewModel(factory = appViewModelFactory {
        SplashViewModel(it.settingsStore) { it.authRepository.currentUser.value != null }
    }),
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    LaunchedEffect(destination) { destination?.let(onFinished) }

    Box(Modifier.fillMaxSize().background(UthBlue)) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            UthLogo(size = 88.dp, background = Color.White, foreground = UthBlue)
            Spacer(Modifier.height(20.dp))
            UthWordmark(fontSize = 32.sp, uthColor = Color.White, todoColor = Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(6.dp))
            Text(
                "Việc học, việc nhà — gọn gàng mỗi ngày",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Column(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f),
                modifier = Modifier.width(72.dp).height(3.dp).clip(RoundedCornerShape(2.dp))
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Phiên bản ${BuildConfig.VERSION_NAME}",
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
