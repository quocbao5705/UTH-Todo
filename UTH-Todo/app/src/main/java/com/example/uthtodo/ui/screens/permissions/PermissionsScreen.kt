package com.example.uthtodo.ui.screens.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.uthtodo.data.local.SettingsStore
import com.example.uthtodo.ui.components.PrimaryButton
import com.example.uthtodo.ui.theme.SuccessColor
import kotlinx.coroutines.launch

private fun Context.granted(permission: String) =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

private val needsNotificationPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/**
 * Xin quyền lúc chạy (runtime permission) - hiện 1 lần sau khi đăng nhập.
 * Giải thích lý do trước, người dùng bấm "Cho phép" mới hiện hộp thoại của hệ thống.
 */
@Composable
fun PermissionsScreen(settingsStore: SettingsStore, onDone: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var ready by remember { mutableStateOf(false) }
    var notifGranted by remember {
        mutableStateOf(!needsNotificationPermission || context.granted(Manifest.permission.POST_NOTIFICATIONS))
    }
    var cameraGranted by remember { mutableStateOf(context.granted(Manifest.permission.CAMERA)) }

    // Đã hỏi rồi thì bỏ qua màn này
    LaunchedEffect(Unit) {
        if (settingsStore.current().permissionsAsked || (notifGranted && cameraGranted)) onDone() else ready = true
    }
    if (!ready) return

    val finish: () -> Unit = { scope.launch { settingsStore.setPermissionsAsked(); onDone() } }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { notifGranted = it }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { cameraGranted = it }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().navigationBarsPadding().padding(24.dp)
    ) {
        Spacer(Modifier.height(32.dp))
        Text("Cho phép UTH Todo", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Để nhắc bạn đúng giờ và đổi ảnh đại diện, app cần một vài quyền. Bạn có thể đổi lại trong Cài đặt của điện thoại bất cứ lúc nào.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(28.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PermissionCard(
                Icons.Outlined.NotificationsActive, "Thông báo",
                "Nhắc trước 15 phút khi công việc sắp đến hạn.",
                notifGranted
            ) { if (needsNotificationPermission) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
            PermissionCard(
                Icons.Outlined.CameraAlt, "Máy ảnh",
                "Chụp ảnh để làm ảnh đại diện trong Hồ sơ.",
                cameraGranted
            ) { cameraLauncher.launch(Manifest.permission.CAMERA) }
        }
        Spacer(Modifier.weight(1f))
        PrimaryButton("Tiếp tục", onClick = finish)
        TextButton(onClick = finish, modifier = Modifier.fillMaxWidth()) { Text("Để sau") }
    }
}

@Composable
private fun PermissionCard(icon: ImageVector, title: String, desc: String, granted: Boolean, onAllow: () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            if (granted) Icon(Icons.Rounded.CheckCircle, "Đã cho phép", tint = SuccessColor)
            else OutlinedButton(onClick = onAllow) { Text("Cho phép") }
        }
    }
}
