package com.example.uthtodo.ui.screens.edit

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.domain.model.Priority
import com.example.uthtodo.domain.model.QuickDate
import com.example.uthtodo.ui.components.PrimaryButton
import com.example.uthtodo.ui.components.TextTopBar
import com.example.uthtodo.util.DateFormats
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@Composable
fun TaskEditScreen(viewModel: TaskEditViewModel, onClose: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val draft = state.draft
    val context = LocalContext.current
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            Toast.makeText(context, if (draft.isNew) "Đã thêm công việc" else "Đã lưu thay đổi", Toast.LENGTH_SHORT).show()
            onClose()
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TextTopBar(
            title = if (draft.isNew) "Việc mới" else "Sửa việc",
            backLabel = "Hủy", onBack = onClose,
            actionLabel = "Lưu", onAction = viewModel::save, actionEnabled = draft.canSave && !state.saving
        )
        if (state.loading) { LinearProgressIndicator(Modifier.fillMaxWidth()); return@Column }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 20.dp)
        ) {
            // Tên + ghi chú
            Card {
                Column(Modifier.padding(14.dp)) {
                    Text("Tên công việc", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    PlainField(draft.title, viewModel::onTitle, "Ví dụ: Ôn chương 4 – Giải thuật", MaterialTheme.typography.titleMedium)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(Modifier.padding(14.dp)) {
                    Text("Ghi chú", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    PlainField(draft.note, viewModel::onNote, "Thêm ghi chú (không bắt buộc)", MaterialTheme.typography.bodyMedium, singleLine = false)
                }
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp)) }

            // Nhóm
            SectionTitle("Nhóm")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Category.entries.forEach { c ->
                    ToggleBox(c.label, draft.category == c, Modifier.weight(1f)) { viewModel.onCategory(c) }
                }
            }

            // Ngày
            SectionTitle("Ngày")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickDate.entries.forEach { q ->
                    ToggleBox(q.label, draft.quickDate() == q, Modifier.weight(1f), compact = true) { viewModel.onQuickDate(q) }
                }
            }
            Spacer(Modifier.height(10.dp))
            Card {
                SettingLine(Icons.Outlined.CalendarMonth, "Ngày", onClick = { showDatePicker = true }) { ValueChip(DateFormats.short(draft.date)) }
                HorizontalDivider(Modifier.padding(start = 44.dp), color = MaterialTheme.colorScheme.outlineVariant)
                SettingLine(Icons.Outlined.Schedule, "Giờ", onClick = { showTimePicker = true }) { ValueChip(DateFormats.time(draft.time)) }
                HorizontalDivider(Modifier.padding(start = 44.dp), color = MaterialTheme.colorScheme.outlineVariant)
                SettingLine(Icons.Outlined.NotificationsNone, "Nhắc tôi", subtitle = "Trước 15 phút") {
                    Switch(checked = draft.remind, onCheckedChange = viewModel::onRemind)
                }
            }

            // Mức ưu tiên
            SectionTitle("Mức ưu tiên")
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(4.dp)) {
                    Priority.entries.forEach { p ->
                        val selected = draft.priority == p
                        Surface(
                            onClick = { viewModel.onPriority(p) },
                            shape = RoundedCornerShape(9.dp),
                            color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                            shadowElevation = if (selected) 1.dp else 0.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                p.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        Box(Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
            PrimaryButton(if (draft.isNew) "Lưu công việc" else "Lưu thay đổi", onClick = viewModel::save, enabled = draft.canSave, loading = state.saving)
        }
    }

    if (showDatePicker) DatePickerSheet(draft.date, onDismiss = { showDatePicker = false }) { viewModel.onDate(it); showDatePicker = false }
    if (showTimePicker) TimePickerSheet(draft.time, onDismiss = { showTimePicker = false }) { viewModel.onTime(it); showTimePicker = false }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerSheet(initial: LocalDate, onDismiss: () -> Unit, onPick: (LocalDate) -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initial.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli())
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) } ?: onDismiss()
            }) { Text("Chọn") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    ) { DatePicker(state = state) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerSheet(initial: LocalTime, onDismiss: () -> Unit, onPick: (LocalTime) -> Unit) {
    val state = rememberTimePickerState(initialHour = initial.hour, initialMinute = initial.minute, is24Hour = true)
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Chọn giờ", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
                Spacer(Modifier.height(16.dp))
                TimePicker(state = state)
                Row(Modifier.align(Alignment.End)) {
                    TextButton(onClick = onDismiss) { Text("Hủy") }
                    TextButton(onClick = { onPick(LocalTime.of(state.hour, state.minute)) }) { Text("Chọn") }
                }
            }
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column { content() }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
}

@Composable
private fun PlainField(
    value: String, onValueChange: (String) -> Unit, placeholder: String,
    style: androidx.compose.ui.text.TextStyle, singleLine: Boolean = true,
) {
    Box(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        if (value.isEmpty()) Text(placeholder, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = style.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ToggleBox(label: String, selected: Boolean, modifier: Modifier, compact: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(vertical = if (compact) 10.dp else 14.dp)
        )
    }
}

@Composable
private fun SettingLine(
    icon: ImageVector, label: String, subtitle: String? = null,
    onClick: (() -> Unit)? = null, trailing: @Composable () -> Unit,
) {
    val rowModifier = Modifier.fillMaxWidth().let { if (onClick != null) it.then(Modifier.background(MaterialTheme.colorScheme.surface)) else it }
    Surface(onClick = onClick ?: {}, enabled = onClick != null, color = MaterialTheme.colorScheme.surface) {
        Row(rowModifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyMedium)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            trailing()
        }
    }
}

@Composable
private fun ValueChip(text: String) {
    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Text(text, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
    }
}
