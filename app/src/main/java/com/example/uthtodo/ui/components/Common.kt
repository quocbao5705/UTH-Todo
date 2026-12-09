package com.example.uthtodo.ui.components

import androidx.compose.foundation.Canvas
import com.example.uthtodo.ui.theme.softBackground
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.ui.theme.LifeColor
import com.example.uthtodo.ui.theme.LifeSoft
import com.example.uthtodo.ui.theme.StudyColor
import com.example.uthtodo.ui.theme.StudySoft

/** Logo UTH Todo vẽ bằng Canvas: ô vuông bo góc + 1 dòng đã tick + 1 dòng chưa làm. */
@Composable
fun UthLogo(
    size: Dp = 56.dp,
    background: Color = MaterialTheme.colorScheme.primary,
    foreground: Color = Color.White,
) {
    Box(
        Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(background)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val r = w * 0.085f
            val c1 = Offset(w * 0.32f, w * 0.40f)
            val c2 = Offset(w * 0.32f, w * 0.62f)
            drawCircle(foreground, radius = r, center = c1)
            // dấu tick
            val tick = androidx.compose.ui.graphics.Path().apply {
                moveTo(c1.x - r * 0.45f, c1.y)
                lineTo(c1.x - r * 0.1f, c1.y + r * 0.38f)
                lineTo(c1.x + r * 0.5f, c1.y - r * 0.35f)
            }
            drawPath(tick, background, style = Stroke(width = r * 0.32f, cap = StrokeCap.Round))
            drawRoundRect(
                foreground, topLeft = Offset(w * 0.48f, c1.y - r * 0.4f),
                size = Size(w * 0.26f, r * 0.8f), cornerRadius = CornerRadius(r)
            )
            drawCircle(foreground.copy(alpha = 0.6f), radius = r * 0.85f, center = c2, style = Stroke(width = r * 0.3f))
            drawRoundRect(
                foreground.copy(alpha = 0.6f), topLeft = Offset(w * 0.48f, c2.y - r * 0.4f),
                size = Size(w * 0.19f, r * 0.8f), cornerRadius = CornerRadius(r)
            )
        }
    }
}

/** Chữ "UTH Todo": "UTH" đậm, "Todo" màu nhạt hơn. */
@Composable
fun UthWordmark(
    fontSize: TextUnit = 18.sp,
    uthColor: Color = MaterialTheme.colorScheme.onSurface,
    todoColor: Color = MaterialTheme.colorScheme.primary,
) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = uthColor)) { append("UTH ") }
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = todoColor)) { append("Todo") }
        },
        fontSize = fontSize
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.primary,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        modifier = modifier.fillMaxWidth().height(52.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Nhãn nhóm công việc: "Học tập" xanh, "Cuộc sống" cam. */
@Composable
fun CategoryTag(category: Category, modifier: Modifier = Modifier) {
    val (fg, bg) = categoryColors(category)
    Text(
        category.label,
        color = fg,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(softBackground(fg, bg))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

fun categoryColors(category: Category): Pair<Color, Color> = when (category) {
    Category.STUDY -> StudyColor to StudySoft
    Category.LIFE -> LifeColor to LifeSoft
}

/** Nhãn nhỏ dạng viên thuốc, ví dụ "Gấp". */
@Composable
fun Pill(text: String, fg: Color, bg: Color, modifier: Modifier = Modifier) {
    Text(
        text,
        color = fg,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(softBackground(fg, bg))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

/** Tiêu đề nhỏ in hoa của từng nhóm, ví dụ "CẦN LÀM". */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(vertical = 8.dp)
    )
}

/** Avatar tròn có chữ viết tắt (dùng khi chưa có ảnh). */
@Composable
fun InitialsAvatar(initials: String, size: Dp = 40.dp, modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                initials,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp
            )
        }
    }
}

/** Các chấm chỉ trang (Onboarding). */
@Composable
fun PageDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { i ->
            Box(
                Modifier
                    .height(6.dp)
                    .width(if (i == current) 20.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (i == current) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline
                    )
            )
        }
    }
}

/** Giao diện trống chung (danh sách rỗng, không có thông báo...). */
@Composable
fun EmptyState(
    icon: @Composable () -> Unit,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        icon()
        Spacer(Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        actions()
    }
}
