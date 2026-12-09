package com.example.uthtodo.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.domain.model.AccentColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.example.uthtodo.domain.model.ThemeMode
import com.example.uthtodo.ui.components.SectionLabel
import com.example.uthtodo.ui.screens.profile.Avatar
import com.example.uthtodo.ui.theme.DangerColor
import com.example.uthtodo.ui.theme.SuccessColor
import com.example.uthtodo.ui.theme.UthDark

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onOpenProfile: () -> Unit, onSignedOut: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val s = state.settings
    var confirmReset by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    // Kéo thanh cỡ chữ: chỉ lưu khi thả tay để chữ không nhảy liên tục
    var fontDraft by remember(s.fontScale) { mutableFloatStateOf(s.fontScale) }

    LaunchedEffect(message) { message?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show(); viewModel.consumeMessage() } }

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Text("Cài đặt", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 8.dp)) }

        // Hồ sơ
        item {
            Surface(onClick = onOpenProfile, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(state.user, 48)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(state.user?.displayName ?: "Khách", style = MaterialTheme.typography.titleMedium)
                        Text(
                            state.user?.email?.takeIf { it.isNotBlank() } ?: "Đang dùng chế độ khách",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.outline)
                }
            }
        }

        // Giao diện
        item { SectionLabel("Giao diện", Modifier.padding(top = 12.dp)) }
        item {
            Card {
                Column(Modifier.padding(14.dp)) {
                    Text("Chế độ", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            ThemePreview(mode, selected = s.themeMode == mode, modifier = Modifier.weight(1f)) { viewModel.setTheme(mode) }
                        }
                    }
                }
                Divider()
                Column(Modifier.padding(14.dp)) {
                    Text("Màu chủ đạo", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        AccentColor.entries.forEach { accent ->
                            val selected = s.accent == accent
                            Box(
                                Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(accent.argb))
                                    .border(if (selected) 3.dp else 0.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                    .clickable { viewModel.setAccent(accent) }
                                    .semantics {
                                        contentDescription = accent.label
                                        this.selected = selected
                                    },
                                contentAlignment = Alignment.Center
                            ) { if (selected) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                        }
                    }
                }
                Divider()
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Cỡ chữ", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text("${(fontDraft * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("A", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Slider(
                            value = fontDraft,
                            onValueChange = { fontDraft = it },
                            onValueChangeFinished = { viewModel.setFontScale(fontDraft) },
                            valueRange = 0.85f..1.3f,
                            steps = 8,
                            modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                        )
                        Text("A", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Thông báo
        item { SectionLabel("Thông báo", Modifier.padding(top = 12.dp)) }
        item {
            Card {
                SwitchRow(Icons.Outlined.NotificationsNone, "Nhắc việc", "Báo trước 15 phút khi sắp đến hạn", s.remindEnabled, viewModel::setRemind)
                Divider()
                SwitchRow(Icons.Outlined.VolumeUp, "Âm thanh", null, s.soundEnabled, viewModel::setSound)
                Divider()
                SwitchRow(Icons.Outlined.Summarize, "Tổng kết mỗi ngày", "Lúc 20:00 hằng ngày", s.dailySummary, viewModel::setDailySummary)
            }
        }

        // Dữ liệu
        item { SectionLabel("Dữ liệu", Modifier.padding(top = 12.dp)) }
        item {
            Card {
                ValueRow(
                    if (state.isCloud) Icons.Outlined.Cloud else Icons.Outlined.CloudOff,
                    "Đồng bộ",
                    if (state.isCloud && state.user?.uid?.startsWith("local_") == false) "Firebase Cloud" else "Chỉ trên máy này"
                )
                Divider()
                val api = state.lastApiCall
                ValueRow(
                    Icons.Outlined.Wifi, "Kết nối API",
                    api?.let { "${it.method} ${it.path}\n${it.result}" } ?: "Chưa gọi lần nào",
                    valueColor = when (api?.success) { true -> SuccessColor; false -> DangerColor; null -> null }
                )
                Divider()
                ActionRow(Icons.Outlined.Refresh, "Đặt lại dữ liệu mẫu", trailing = {
                    if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                }) { if (!busy) confirmReset = true }
            }
        }

        // Khác
        item { SectionLabel("Khác", Modifier.padding(top = 12.dp)) }
        item {
            Card {
                ValueRow(Icons.Outlined.Language, "Ngôn ngữ", "Tiếng Việt")
                Divider()
                ValueRow(Icons.Outlined.Info, "Phiên bản", "1.0")
                Divider()
                ActionRow(Icons.AutoMirrored.Outlined.Logout, "Đăng xuất", color = DangerColor) { confirmLogout = true }
            }
        }
        item {
            Text(
                "UTH Todo · Đồ án giữa kỳ Lập trình di động",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Đặt lại dữ liệu mẫu?") },
            text = { Text("Toàn bộ công việc hiện tại sẽ bị thay bằng dữ liệu mẫu lấy từ API.") },
            confirmButton = { TextButton(onClick = { confirmReset = false; viewModel.resetSample() }) { Text("Đặt lại", color = DangerColor) } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Hủy") } }
        )
    }
    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Đăng xuất?") },
            text = { Text(if (state.user?.isGuest == true) "Dữ liệu chế độ khách vẫn được giữ trên máy này." else "Bạn có thể đăng nhập lại bất cứ lúc nào.") },
            confirmButton = { TextButton(onClick = { confirmLogout = false; viewModel.signOut(onSignedOut) }) { Text("Đăng xuất", color = DangerColor) } },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Hủy") } }
        )
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column { content() }
    }
}

@Composable
private fun Divider() = HorizontalDivider(Modifier.padding(start = 14.dp), color = MaterialTheme.colorScheme.outlineVariant)

/** Ô xem trước giao diện Sáng / Tối / Tự động. */
@Composable
private fun ThemePreview(mode: ThemeMode, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val (bg, fg) = when (mode) {
        ThemeMode.LIGHT -> Color(0xFFF4F5F9) to Color.White
        ThemeMode.DARK -> UthDark to Color(0xFF2A2D3A)
        ThemeMode.SYSTEM -> Color(0xFFF4F5F9) to Color(0xFF2A2D3A)
    }
    Column(modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = bg,
            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().height(64.dp)
        ) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth(0.7f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.primary))
                Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(fg))
                Box(Modifier.fillMaxWidth(0.5f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(fg))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            mode.label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun SwitchRow(icon: ImageVector, label: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ValueRow(icon: ImageVector, label: String, value: String, valueColor: Color? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(
            value, style = MaterialTheme.typography.labelMedium,
            color = valueColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            modifier = Modifier.weight(1.4f)
        )
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector, label: String, color: Color? = null,
    trailing: @Composable () -> Unit = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.outline) },
    onClick: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = color ?: MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = color ?: MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        trailing()
    }
}
