package com.example.uthtodo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.uthtodo.domain.model.Task
import com.example.uthtodo.ui.theme.DangerColor
import com.example.uthtodo.ui.theme.DangerSoft
import com.example.uthtodo.util.DateFormats

/** Ô tròn tick hoàn thành. */
@Composable
fun RoundCheck(checked: Boolean, onToggle: () -> Unit, size: Int = 22) {
    val bg by animateColorAsState(if (checked) MaterialTheme.colorScheme.primary else Color.Transparent, label = "check")
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape)
            .checkClickable(onToggle),
        contentAlignment = Alignment.Center
    ) {
        if (checked) Icon(Icons.Rounded.Check, "Đã xong", tint = Color.White, modifier = Modifier.size((size * 0.65f).dp))
    }
}

/** Ô vuông tick dùng cho việc nhỏ. */
@Composable
fun SquareCheck(checked: Boolean, onToggle: () -> Unit) {
    Box(
        Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(if (checked) MaterialTheme.colorScheme.primary else Color.Transparent)
            .border(1.5.dp, if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(5.dp))
            .checkClickable(onToggle),
        contentAlignment = Alignment.Center
    ) {
        if (checked) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
    }
}

private fun Modifier.checkClickable(onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(role = Role.Checkbox, onClick = onClick))

/**
 * Một dòng công việc dùng ở Trang chủ và Danh sách.
 * [showDate] = true thì hiện "Hôm nay, 14:00", false thì chỉ hiện giờ.
 */
@Composable
fun TaskRow(
    task: Task,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDate: Boolean = false,
    showChevron: Boolean = true,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundCheck(task.isDone, onToggle)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (task.isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!task.isDone || showChevron) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CategoryTag(task.category)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (showDate) DateFormats.dayTime(task.date, task.time) else DateFormats.time(task.time),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (task.isOverdue()) DangerColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (task.isUrgent) {
                Pill("Gấp", DangerColor, DangerSoft)
            } else if (showChevron) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.outline)
            }
        }
    }
}
