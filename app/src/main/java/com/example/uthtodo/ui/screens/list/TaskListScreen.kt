package com.example.uthtodo.ui.screens.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.ui.components.EmptyState
import com.example.uthtodo.ui.components.PrimaryButton
import com.example.uthtodo.ui.components.SectionLabel
import com.example.uthtodo.ui.components.TaskRow

@Composable
fun TaskListScreen(
    viewModel: TaskListViewModel,
    onOpenTask: (Int) -> Unit,
    onAddTask: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Danh sách", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                Text("${state.pendingTotal} việc chưa xong", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            TextField(
                value = state.query,
                onValueChange = viewModel::onQuery,
                placeholder = { Text("Tìm công việc") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = if (state.query.isNotEmpty()) {
                    { IconButton(onClick = { viewModel.onQuery("") }) { Icon(Icons.Outlined.Close, "Xóa tìm kiếm") } }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterOption("Tất cả", state.filter == null) { viewModel.onFilter(null) }
                Category.entries.forEach { c -> FilterOption(c.label, state.filter == c) { viewModel.onFilter(c) } }
            }
        }

        if (state.loading && state.pending.isEmpty() && state.done.isEmpty()) {
            item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        } else if (state.pending.isEmpty() && state.done.isEmpty()) {
            item {
                EmptyState(
                    icon = { Icon(Icons.Outlined.Inbox, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp)) },
                    title = if (state.query.isNotBlank()) "Không tìm thấy việc nào" else "Chưa có công việc",
                    message = if (state.query.isNotBlank()) "Thử từ khóa khác xem sao." else "Bấm nút + để thêm việc đầu tiên.",
                ) {
                    if (state.query.isBlank()) PrimaryButton("+ Thêm việc", onClick = onAddTask)
                }
            }
        } else {
            if (state.pending.isNotEmpty()) {
                item { SectionLabel("Cần làm") }
                items(state.pending, key = { "p${it.id}" }) { task ->
                    TaskRow(task, onToggle = { viewModel.toggle(task.id) }, onClick = { onOpenTask(task.id) }, showDate = true, showChevron = false)
                }
            }
            if (state.done.isNotEmpty()) {
                item { SectionLabel("Đã xong") }
                items(state.done, key = { "d${it.id}" }) { task ->
                    TaskRow(task, onToggle = { viewModel.toggle(task.id) }, onClick = { onOpenTask(task.id) }, showDate = true, showChevron = false)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun FilterOption(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.onSurface,
            selectedLabelColor = MaterialTheme.colorScheme.surface,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true, selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
        )
    )
}
