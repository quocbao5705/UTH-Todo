package com.example.uthtodo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Thanh tiêu đề kiểu iOS như Figma: "< Quay lại" bên trái, tiêu đề ở giữa, nút chữ bên phải.
 */
@Composable
fun TextTopBar(
    title: String,
    backLabel: String? = null,
    onBack: (() -> Unit)? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionEnabled: Boolean = true,
) {
    Box(Modifier.fillMaxWidth().statusBarsPadding().height(52.dp).padding(horizontal = 4.dp)) {
        if (onBack != null) {
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                if (backLabel == null || backLabel.startsWith("<")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, null, modifier = Modifier.size(16.dp))
                }
                Text(backLabel?.removePrefix("<")?.trim() ?: "")
            }
        }
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Center))
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction, enabled = actionEnabled, modifier = Modifier.align(Alignment.CenterEnd)) {
                Text(actionLabel)
            }
        }
    }
}

