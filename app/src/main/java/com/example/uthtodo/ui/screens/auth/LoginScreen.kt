package com.example.uthtodo.ui.screens.auth

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uthtodo.ui.appViewModelFactory
import com.example.uthtodo.ui.components.PrimaryButton
import com.example.uthtodo.ui.components.UthLogo
import com.example.uthtodo.ui.components.UthTextField

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = appViewModelFactory { c ->
        LoginViewModel(c.authRepository) { user, method -> c.analytics.logLogin(user, method.name.lowercase()) }
    }),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Thành công -> hiện thông báo và vào Trang chủ
    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeSuccess()
            onLoggedIn()
        }
    }
    // Lỗi -> hiện thông báo lỗi
    LaunchedEffect(state.errorToast) {
        state.errorToast?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show(); viewModel.consumeErrorToast() }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(48.dp))
        UthLogo(size = 56.dp)
        Spacer(Modifier.height(24.dp))
        Text("Chào mừng đến với UTH Todo", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Đăng nhập để lưu công việc và đồng bộ trên mọi thiết bị của bạn.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))
        Feature(Icons.Outlined.CloudDone, "Tự động sao lưu, không lo mất dữ liệu")
        Spacer(Modifier.height(8.dp))
        Feature(Icons.Outlined.Devices, "Dùng trên điện thoại và máy tính bảng")
        Spacer(Modifier.height(32.dp))

        if (!viewModel.isCloud) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Chế độ offline: chưa cấu hình Firebase nên tài khoản chỉ lưu trên máy này.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        // Nút Google
        OutlinedButton(
            onClick = { viewModel.signInWithGoogle(context) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (state.loading == LoginMethod.GOOGLE) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                GoogleMark()
                Spacer(Modifier.width(10.dp))
                Text("Tiếp tục với Google", color = MaterialTheme.colorScheme.onSurface)
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = viewModel::toggleEmailForm,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Icon(Icons.Outlined.Email, null, tint = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.width(10.dp))
            Text("Đăng nhập bằng Email", color = MaterialTheme.colorScheme.onSurface)
        }

        AnimatedVisibility(visible = state.showEmailForm) {
            Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                UthTextField(
                    value = state.email, onValueChange = viewModel::onEmailChange,
                    placeholder = "Email", leadingIcon = Icons.Outlined.Email,
                    keyboardType = KeyboardType.Email, error = state.emailError
                )
                UthTextField(
                    value = state.password, onValueChange = viewModel::onPasswordChange,
                    placeholder = "Mật khẩu", leadingIcon = Icons.Outlined.Lock,
                    isPassword = true, imeAction = ImeAction.Done, error = state.passwordError
                )
                TextButton(onClick = onForgotPassword, modifier = Modifier.align(Alignment.End)) {
                    Text("Quên mật khẩu?")
                }
                PrimaryButton(
                    "Đăng nhập", onClick = viewModel::signInWithEmail,
                    loading = state.loading == LoginMethod.EMAIL
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text("Chưa có tài khoản?", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onRegister) { Text("Đăng ký") }
                }
            }
        }

        if (state.error != null) {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(state.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f))
            Text("hoặc", Modifier.padding(horizontal = 12.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(Modifier.weight(1f))
        }
        TextButton(onClick = viewModel::signInAsGuest, modifier = Modifier.fillMaxWidth()) {
            if (state.loading == LoginMethod.GUEST) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            else Text("Dùng thử không cần tài khoản", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.weight(1f))
        Text(
            "Khi tiếp tục, bạn đồng ý với Điều khoản sử dụng và Chính sách quyền riêng tư của UTH Todo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
        )
    }
}

@Composable
private fun Feature(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Chữ "G" nhiều màu tượng trưng cho Google. */
@Composable
private fun GoogleMark() {
    Text(
        androidx.compose.ui.text.buildAnnotatedString {
            val colors = listOf(0xFF4285F4, 0xFFEA4335, 0xFFFBBC05, 0xFF34A853)
            "G".forEachIndexed { i, ch ->
                pushStyle(androidx.compose.ui.text.SpanStyle(color = androidx.compose.ui.graphics.Color(colors[i % 4]), fontWeight = FontWeight.Bold))
                append(ch); pop()
            }
        },
        style = MaterialTheme.typography.titleMedium
    )
}
