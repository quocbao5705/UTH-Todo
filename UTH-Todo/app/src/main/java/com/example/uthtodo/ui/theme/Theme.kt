package com.example.uthtodo.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.uthtodo.domain.model.AccentColor
import com.example.uthtodo.domain.model.ThemeMode

/** true khi đang dùng giao diện tối (để các màu nhạt tự đổi cho hợp). */
val LocalDarkTheme = staticCompositionLocalOf { false }

/** Nền nhạt của nhãn / ô biểu tượng: ở chế độ tối dùng màu chính pha trong suốt thay cho màu pastel. */
@Composable
fun softBackground(fg: Color, lightBg: Color): Color = if (LocalDarkTheme.current) fg.copy(alpha = 0.18f) else lightBg

/**
 * Theme của app. Người dùng đổi được ở màn Cài đặt:
 * - [themeMode]: Sáng / Tối / Theo hệ thống
 * - [accent]: màu chủ đạo
 * - [fontScale]: cỡ chữ
 */
@Composable
fun UTHTodoTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accent: AccentColor = AccentColor.BLUE,
    fontScale: Float = 1f,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val primary = Color(accent.argb)
    val colorScheme = if (dark) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.22f),
            onPrimaryContainer = DarkTextPrimary,
            secondary = primary,
            background = DarkBackground,
            onBackground = DarkTextPrimary,
            surface = DarkSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextSecondary,
            outline = DarkOutline,
            outlineVariant = DarkOutline,
            error = DangerColor,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.10f),
            onPrimaryContainer = primary,
            secondary = primary,
            background = LightBackground,
            onBackground = TextPrimary,
            surface = LightSurface,
            onSurface = TextPrimary,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = TextSecondary,
            outline = LightOutline,
            outlineVariant = LightOutline,
            error = DangerColor,
        )
    }

    // Biểu tượng thanh trạng thái: chữ tối trên nền sáng, chữ sáng trên nền tối
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }

    val baseDensity = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(baseDensity.density, baseDensity.fontScale * fontScale),
        LocalDarkTheme provides dark,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
