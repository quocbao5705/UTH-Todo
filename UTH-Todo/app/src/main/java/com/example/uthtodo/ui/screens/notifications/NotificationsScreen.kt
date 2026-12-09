package com.example.uthtodo.ui.screens.notifications

import androidx.compose.foundation.background
import com.example.uthtodo.ui.theme.softBackground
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.data.notification.NotificationItem
import com.example.uthtodo.domain.model.NotificationKind
import com.example.uthtodo.ui.components.EmptyState
import com.example.uthtodo.ui.components.PrimaryButton
import com.example.uthtodo.ui.components.SectionLabel
import com.example.uthtodo.ui.theme.DangerColor
import com.example.uthtodo.ui.theme.DangerSoft
import com.example.uthtodo.ui.theme.LifeColor
import com.example.uthtodo.ui.theme.LifeSoft
import com.example.uthtodo.ui.theme.StudyColor
import com.example.uthtodo.ui.theme.StudySoft
import com.example.uthtodo.ui.theme.SuccessColor
import com.example.uthtodo.ui.theme.SuccessSoft
import com.example.uthtodo.util.DateFormats

@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel,
    onOpenTask: (Int) -> Unit,
    onAddTask: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Thông báo", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            if (state.unread > 0) TextButton(onClick = { viewModel.markAllRead() }) { Text("Đánh dấu đã đọc") }
        }

        if (state.isEmpty) {
            // Empty view theo yêu cầu bài tập
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = {
                        Box(Modifier.size(88.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.NotificationsOff, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                        }
                    },
                    title = "Chưa có thông báo nào",
                    message = "Khi công việc sắp đến hạn, quá hạn hoặc bạn hoàn thành tốt, thông báo sẽ hiện ở đây.",
                ) {
                    Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryButton("Thêm việc cần làm", onClick = onAddTask)
                        OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)) {
                            Text("Cài đặt nhắc việc")
                        }
                    }
                }
            }
            return@Column
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.today.isNotEmpty()) {
                item { SectionLabel("Hôm nay") }
                items(state.today, key = { it.notification.key }) { item ->
                    NotificationCard(item, onClick = {
                        viewModel.open(item); item.notification.taskId?.let(onOpenTask)
                    }, onDismiss = { viewModel.dismiss(item) })
                }
            }
            if (state.earlier.isNotEmpty()) {
                item { SectionLabel("Trước đó") }
                items(state.earlier, key = { it.notification.key }) { item ->
                    NotificationCard(item, onClick = {
                        viewModel.open(item); item.notification.taskId?.let(onOpenTask)
                    }, onDismiss = { viewModel.dismiss(item) })
                }
            }
        }
    }
}

private fun style(kind: NotificationKind): Triple<ImageVector, Color, Color> = when (kind) {
    NotificationKind.DUE_SOON -> Triple(Icons.Outlined.Alarm, LifeColor, LifeSoft)
    NotificationKind.OVERDUE -> Triple(Icons.Outlined.ErrorOutline, DangerColor, DangerSoft)
    NotificationKind.CONGRATS -> Triple(Icons.Outlined.EmojiEvents, SuccessColor, SuccessSoft)
    NotificationKind.REMINDER -> Triple(Icons.Outlined.EventNote, StudyColor, StudySoft)
}

@Composable
private fun NotificationCard(item: NotificationItem, onClick: () -> Unit, onDismiss: () -> Unit) {
    val n = item.notification
    val (icon, fg, bg) = style(n.kind)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (item.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary.copy(alpha = 0.07f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(38.dp).background(softBackground(fg, bg), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(n.title, style = MaterialTheme.typography.titleSmall, fontWeight = if (item.isRead) FontWeight.Medium else FontWeight.Bold)
                    if (!item.isRead) {
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.size(7.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(n.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text(DateFormats.dayTime(n.time.toLocalDate(), n.time.toLocalTime()), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Outlined.Close, "Xóa thông báo", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(18.dp))
            }
        }
    }
}
