package com.example.uthtodo.ui.screens.detail

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.domain.model.Priority
import com.example.uthtodo.domain.model.SubTask
import com.example.uthtodo.domain.model.Task
import com.example.uthtodo.ui.components.CategoryTag
import com.example.uthtodo.ui.components.Pill
import com.example.uthtodo.ui.components.PrimaryButton
import com.example.uthtodo.ui.components.SquareCheck
import com.example.uthtodo.ui.components.TextTopBar
import com.example.uthtodo.ui.theme.DangerColor
import com.example.uthtodo.ui.theme.DangerSoft
import com.example.uthtodo.ui.theme.SuccessColor
import com.example.uthtodo.ui.theme.WarningColor
import com.example.uthtodo.util.DateFormats

@Composable
fun TaskDetailScreen(
    viewModel: TaskDetailViewModel,
    backLabel: String,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
) {
    val task by viewModel.task.collectAsStateWithLifecycle()
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(deleted) {
        if (deleted) { Toast.makeText(context, "Đã xóa công việc", Toast.LENGTH_SHORT).show(); onBack() }
    }
    LaunchedEffect(message) { message?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show(); viewModel.consumeMessage() } }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TextTopBar(
            title = "", backLabel = "< $backLabel", onBack = onBack,
            actionLabel = "Sửa", onAction = { task?.let { onEdit(it.id) } }, actionEnabled = task != null
        )
        val t = task
        if (t == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LinearProgressIndicator() }
            return@Column
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CategoryTag(t.category)
                PriorityTag(t.priority)
                if (t.isDone) Pill("Đã xong", SuccessColor, SuccessColor.copy(alpha = 0.12f))
                else if (t.isOverdue()) Pill("Quá hạn", DangerColor, DangerSoft)
            }
            Spacer(Modifier.height(10.dp))
            Text(t.title, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            Card {
                InfoLine(Icons.Outlined.CalendarToday, "Hạn chót", DateFormats.dayTime(t.date, t.time))
                HorizontalDivider(Modifier.padding(start = 44.dp), color = MaterialTheme.colorScheme.outlineVariant)
                InfoLine(Icons.Outlined.NotificationsNone, "Nhắc nhở", if (t.remind) "Trước 15 phút" else "Tắt")
            }

            if (t.note.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                Label("Ghi chú")
                Card { Text(t.note, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp)) }
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Label("Việc nhỏ", Modifier.weight(1f))
                Text("${t.doneSubtaskCount}/${t.subtasks.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (t.subtasks.isNotEmpty()) {
                LinearProgressIndicator(
                    progress = { t.progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp).padding(bottom = 0.dp),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
            }
            Card {
                t.subtasks.forEach { sub ->
                    SubtaskLine(
                        sub,
                        onToggle = { viewModel.toggleSubtask(sub.id) },
                        onRename = { viewModel.renameSubtask(sub.id, it) },
                        onDelete = { viewModel.removeSubtask(sub.id) },
                    )
                    HorizontalDivider(Modifier.padding(start = 44.dp), color = MaterialTheme.colorScheme.outlineVariant)
                }
                AddSubtaskLine(onAdd = viewModel::addSubtask)
            }
            Spacer(Modifier.height(24.dp))
        }

        Column(Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
            PrimaryButton(if (t.isDone) "Đánh dấu chưa xong" else "Đánh dấu hoàn thành", onClick = viewModel::toggleDone)
            TextButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Xóa công việc", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Xóa công việc?") },
            text = { Text("\"${task?.title}\" sẽ bị xóa và không khôi phục được.") },
            confirmButton = { TextButton(onClick = { confirmDelete = false; viewModel.delete() }) { Text("Xóa", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Hủy") } }
        )
    }
}

@Composable
private fun PriorityTag(priority: Priority) {
    val color = when (priority) {
        Priority.HIGH -> DangerColor
        Priority.MEDIUM -> WarningColor
        Priority.LOW -> SuccessColor
    }
    Pill("Ưu tiên ${priority.label.lowercase()}", color, color.copy(alpha = 0.12f))
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column { content() }
    }
}

@Composable
private fun Label(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = modifier.padding(bottom = 6.dp))
}

@Composable
private fun InfoLine(icon: ImageVector, label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SubtaskLine(sub: SubTask, onToggle: () -> Unit, onRename: (String) -> Unit, onDelete: () -> Unit) {
    var editing by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        SquareCheck(sub.isDone, onToggle)
        Spacer(Modifier.width(12.dp))
        Text(
            sub.title,
            style = MaterialTheme.typography.bodyMedium,
            textDecoration = if (sub.isDone) TextDecoration.LineThrough else null,
            color = if (sub.isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { editing = true }) { Icon(Icons.Outlined.Edit, "Sửa việc nhỏ", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) }
        IconButton(onClick = onDelete) { Icon(Icons.Outlined.DeleteOutline, "Xóa việc nhỏ", tint = DangerColor, modifier = Modifier.size(18.dp)) }
    }
    if (editing) {
        var text by remember { mutableStateOf(sub.title) }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("Sửa việc nhỏ") },
            text = { OutlinedTextField(text, { text = it }, singleLine = true) },
            confirmButton = { TextButton(onClick = { onRename(text); editing = false }) { Text("Lưu") } },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Hủy") } }
        )
    }
}

@Composable
private fun AddSubtaskLine(onAdd: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    val submit = { if (text.isNotBlank()) { onAdd(text); text = "" } }
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            if (text.isEmpty()) Text("Thêm việc nhỏ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
        TextButton(onClick = submit, enabled = text.isNotBlank()) { Text("Thêm") }
    }
}
