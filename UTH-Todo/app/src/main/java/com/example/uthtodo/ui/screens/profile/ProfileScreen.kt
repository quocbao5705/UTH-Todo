package com.example.uthtodo.ui.screens.profile

import android.Manifest
import com.example.uthtodo.ui.theme.softBackground
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.uthtodo.domain.model.AuthProvider
import com.example.uthtodo.domain.model.TaskStats
import com.example.uthtodo.domain.model.UserProfile
import com.example.uthtodo.ui.components.InitialsAvatar
import com.example.uthtodo.ui.components.TextTopBar
import com.example.uthtodo.ui.theme.SuccessColor
import com.example.uthtodo.ui.theme.SuccessSoft
import com.example.uthtodo.util.ImageUtils
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
    onSignedOut: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showRename by remember { mutableStateOf(false) }
    var showPhotoPicker by remember { mutableStateOf(false) }
    var showPrivacy by remember { mutableStateOf(false) }
    var showLogout by remember { mutableStateOf(false) }

    LaunchedEffect(message) { message?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show(); viewModel.consumeMessage() } }

    // Chọn ảnh từ thư viện
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { viewModel.uploadAvatar(ImageUtils.uriToJpeg(context, uri)) }
    }
    // Chụp ảnh bằng camera
    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) viewModel.uploadAvatar(ImageUtils.bitmapToJpeg(bmp))
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) takePhoto.launch(null)
        else Toast.makeText(context, "Cần quyền Camera để chụp ảnh đại diện", Toast.LENGTH_SHORT).show()
    }
    fun openCamera() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (granted) takePhoto.launch(null) else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    val user = state.user
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TextTopBar(
            title = "Hồ sơ", backLabel = "< Cài đặt", onBack = onBack,
            actionLabel = "Sửa", onAction = { showRename = true }, actionEnabled = user?.isGuest == false
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Box {
                Avatar(user, 88)
                if (busy) CircularProgressIndicator(Modifier.size(88.dp), strokeWidth = 3.dp)
                Surface(
                    onClick = { showPhotoPicker = true },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.BottomEnd).size(28.dp)
                ) {
                    Icon(Icons.Outlined.PhotoCamera, "Đổi ảnh đại diện", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(5.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(user?.displayName ?: "", style = MaterialTheme.typography.titleLarge)
            Text(user?.email ?: "", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            ProviderBadge(user)

            Spacer(Modifier.height(20.dp))
            StatsRow(state.stats)
            Spacer(Modifier.height(12.dp))
            WeekChart(state.stats)
            Spacer(Modifier.height(12.dp))

            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Column {
                    InfoRow(Icons.Outlined.Sync, "Đồng bộ dữ liệu", if (state.isCloud && user?.uid?.startsWith("local_") == false) "Đang bật" else "Chỉ trên máy")
                    HorizontalDivider(Modifier.padding(start = 48.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    InfoRow(Icons.Outlined.Lock, "Quyền riêng tư", null, onClick = { showPrivacy = true })
                }
            }
            Spacer(Modifier.height(16.dp))
            Surface(
                onClick = { showLogout = true },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Đăng xuất", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showRename && user != null) {
        var name by remember { mutableStateOf(user.displayName) }
        AlertDialog(
            onDismissRequest = { showRename = false },
            title = { Text("Đổi tên hiển thị") },
            text = { OutlinedTextField(name, { name = it }, singleLine = true) },
            confirmButton = { TextButton(onClick = { viewModel.rename(name); showRename = false }) { Text("Lưu") } },
            dismissButton = { TextButton(onClick = { showRename = false }) { Text("Hủy") } }
        )
    }
    if (showPhotoPicker) {
        AlertDialog(
            onDismissRequest = { showPhotoPicker = false },
            title = { Text("Ảnh đại diện") },
            text = {
                Column {
                    InfoRow(Icons.Outlined.PhotoCamera, "Chụp ảnh", null, onClick = { showPhotoPicker = false; openCamera() })
                    InfoRow(Icons.Outlined.PhotoLibrary, "Chọn từ thư viện", null, onClick = {
                        showPhotoPicker = false
                        pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    })
                }
            },
            confirmButton = { TextButton(onClick = { showPhotoPicker = false }) { Text("Đóng") } }
        )
    }
    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            title = { Text("Quyền riêng tư") },
            text = {
                Text(
                    if (state.isCloud) "Công việc của bạn được lưu trong Firebase Firestore, chỉ tài khoản của bạn đọc và sửa được. Ảnh đại diện lưu trên Firebase Storage."
                    else "Bạn đang ở chế độ offline: mọi dữ liệu chỉ lưu trên máy này và không gửi đi đâu, trừ các lệnh gọi tới API bài tập của thầy."
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacy = false }) { Text("Đã hiểu") } }
        )
    }
    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            title = { Text("Đăng xuất?") },
            text = { Text(if (user?.isGuest == true) "Dữ liệu của chế độ khách vẫn được giữ trên máy." else "Bạn có thể đăng nhập lại bất cứ lúc nào.") },
            confirmButton = { TextButton(onClick = { showLogout = false; viewModel.signOut(onSignedOut) }) { Text("Đăng xuất", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { showLogout = false }) { Text("Hủy") } }
        )
    }
}

@Composable
fun Avatar(user: UserProfile?, sizeDp: Int, modifier: Modifier = Modifier) {
    val photo = user?.photoUrl
    if (photo != null) {
        AsyncImage(
            model = photo,
            contentDescription = "Ảnh đại diện",
            contentScale = ContentScale.Crop,
            modifier = modifier.size(sizeDp.dp).clip(CircleShape)
        )
    } else {
        InitialsAvatar(user?.initials ?: "U", size = sizeDp.dp, modifier = modifier)
    }
}

@Composable
private fun ProviderBadge(user: UserProfile?) {
    val text = when (user?.provider) {
        AuthProvider.GOOGLE -> "Đã liên kết tài khoản Google"
        AuthProvider.EMAIL -> "Tài khoản Email"
        AuthProvider.GUEST -> "Đang dùng chế độ khách"
        null -> return
    }
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(softBackground(SuccessColor, SuccessSoft)).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.CheckCircle, null, tint = SuccessColor, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, color = SuccessColor, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun StatsRow(stats: TaskStats) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatCard("${stats.totalDone}", "Việc đã xong", Modifier.weight(1f))
        StatCard("${stats.streakDays} ngày", "Chuỗi liên tiếp", Modifier.weight(1f))
        StatCard("${stats.onTimeRate()}%", "Đúng hạn", Modifier.weight(1f))
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun WeekChart(stats: TaskStats) {
    val counts = stats.weekDoneCounts()
    val maxCount = (counts.maxOrNull() ?: 0).coerceAtLeast(1)
    val todayIndex = java.time.LocalDate.now().dayOfWeek.value - 1
    val labels = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row {
                Text("Tuần này", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.weight(1f))
                Text("${stats.weekDoneTotal}/${stats.weekTotal} việc", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().height(90.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                counts.forEachIndexed { i, c ->
                    val fraction = (c.toFloat() / maxCount).coerceAtLeast(0.08f)
                    Box(
                        Modifier
                            .width(22.dp)
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when {
                                    i == todayIndex -> MaterialTheme.colorScheme.primary
                                    c > 0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                labels.forEachIndexed { i, l ->
                    Text(
                        l, Modifier.width(22.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (i == todayIndex) FontWeight.Bold else FontWeight.Normal,
                        color = if (i == todayIndex) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun InfoRow(icon: ImageVector, label: String, value: String?, onClick: (() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        if (value != null) Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (onClick != null) Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
    }
}
