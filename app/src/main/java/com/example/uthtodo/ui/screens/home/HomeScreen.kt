package com.example.uthtodo.ui.screens.home

import android.widget.Toast
import com.example.uthtodo.ui.theme.softBackground
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.ui.components.EmptyState
import com.example.uthtodo.ui.components.PrimaryButton
import com.example.uthtodo.ui.components.TaskRow
import com.example.uthtodo.ui.screens.profile.Avatar
import com.example.uthtodo.ui.theme.DangerColor
import com.example.uthtodo.ui.theme.LifeColor
import com.example.uthtodo.ui.theme.LifeSoft
import com.example.uthtodo.ui.theme.StudyColor
import com.example.uthtodo.ui.theme.StudySoft
import com.example.uthtodo.util.DateFormats

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenTask: (Int) -> Unit,
    onOpenList: (Category?) -> Unit,
    onAddTask: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.notice) {
        state.notice?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show(); viewModel.consumeNotice() }
    }
    val stats = state.stats

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Lời chào + chuông thông báo
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(state.user, 40, Modifier.clip(CircleShape).clickable(onClick = onOpenProfile))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).clickable(onClick = onOpenProfile)) {
                    Text(DateFormats.header(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${state.greeting} ${state.user?.displayName?.takeIf { it.isNotBlank() } ?: "bạn"}!",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Box {
                    IconButton(onClick = onOpenNotifications) {
                        Icon(
                            if (state.unreadNotifications > 0) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsNone,
                            "Thông báo",
                            tint = if (state.unreadNotifications > 0) DangerColor else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // Thẻ tiến độ hôm nay
        item {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Tiến độ hôm nay", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(6.dp))
                        Text("${stats.todayDone}/${stats.todayTotal} việc", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(state.motivation, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                    }
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { stats.todayProgress },
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            strokeWidth = 6.dp,
                            modifier = Modifier.size(64.dp)
                        )
                        Text("${(stats.todayProgress * 100).toInt()}%", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // 2 thẻ nhóm
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryCard(Category.STUDY, Icons.Outlined.School, StudyColor, StudySoft, stats.remaining(Category.STUDY), Modifier.weight(1f)) { onOpenList(Category.STUDY) }
                CategoryCard(Category.LIFE, Icons.Outlined.Home, LifeColor, LifeSoft, stats.remaining(Category.LIFE), Modifier.weight(1f)) { onOpenList(Category.LIFE) }
            }
        }

        // Việc hôm nay
        item {
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Việc hôm nay", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = { onOpenList(null) }) { Text("Xem tất cả") }
            }
        }

        if (state.loading) {
            item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        } else if (stats.todayTasks.isEmpty()) {
            item {
                EmptyState(
                    icon = { Icon(Icons.Outlined.EventAvailable, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp)) },
                    title = "Hôm nay chưa có việc nào",
                    message = "Thêm một việc để bắt đầu ngày mới thật gọn gàng.",
                ) { PrimaryButton("+ Thêm việc", onClick = onAddTask, modifier = Modifier.padding(horizontal = 40.dp)) }
            }
        } else {
            items(stats.todayTasks, key = { it.id }) { task ->
                TaskRow(task, onToggle = { viewModel.toggle(task.id) }, onClick = { onOpenTask(task.id) })
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun CategoryCard(
    category: Category, icon: ImageVector, fg: Color, bg: Color, remaining: Int,
    modifier: Modifier, onClick: () -> Unit,
) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Box(Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(softBackground(fg, bg)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(category.label, style = MaterialTheme.typography.titleSmall)
            Text("$remaining việc còn lại", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
