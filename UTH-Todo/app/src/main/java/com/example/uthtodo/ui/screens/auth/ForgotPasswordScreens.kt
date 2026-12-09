package com.example.uthtodo.ui.screens.auth

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uthtodo.data.auth.OtpService
import com.example.uthtodo.ui.appViewModelFactory
import com.example.uthtodo.ui.components.AuthHeader
import com.example.uthtodo.ui.components.PrimaryButton
import com.example.uthtodo.ui.components.StepTopBar
import com.example.uthtodo.ui.components.UthTextField

@Composable
private fun forgotViewModel(): ForgotPasswordViewModel =
    viewModel(factory = appViewModelFactory { ForgotPasswordViewModel(it.authRepository, it.otpService) })

@Composable
private fun ForgotScaffold(step: Int, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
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
        StepTopBar(onBack = onBack, step = "Bước $step/4")
        Spacer(Modifier.height(16.dp))
        content()
        Spacer(Modifier.height(24.dp))
    }
}

/** Màn 1/4: nhập email. */
@Composable
fun ForgotEmailScreen(onBack: () -> Unit, onNext: (email: String) -> Unit) {
    val vm = forgotViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.next) {
        state.next?.let { email ->
            state.info?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
            vm.consumeNext(); vm.consumeInfo()
            onNext(email)
        }
    }
    ForgotScaffold(1, onBack) {
        AuthHeader("Quên mật khẩu?", "Nhập email của bạn, chúng tôi sẽ gửi mã xác thực.")
        Spacer(Modifier.height(28.dp))
        UthTextField(state.input, vm::onInput, "Email của bạn", Icons.Outlined.Email, keyboardType = KeyboardType.Email, imeAction = ImeAction.Done, error = state.error)
        Spacer(Modifier.height(24.dp))
        PrimaryButton("Tiếp tục", onClick = vm::submitEmail)
    }
}

/** Màn 2/4: nhập mã OTP. Nhận [email] từ màn 1. */
@Composable
fun ForgotOtpScreen(email: String, onBack: () -> Unit, onNext: (otp: String) -> Unit) {
    val vm = forgotViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.info) { state.info?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show(); vm.consumeInfo() } }
    LaunchedEffect(state.next) { state.next?.let { otp -> vm.consumeNext(); onNext(otp) } }

    ForgotScaffold(2, onBack) {
        AuthHeader("Nhập mã xác thực", "Mã gồm ${OtpService.OTP_LENGTH} số đã được gửi tới\n$email")
        Spacer(Modifier.height(28.dp))
        OtpInput(value = state.input, onValueChange = { v -> vm.onInput(v.filter { it.isDigit() }.take(OtpService.OTP_LENGTH)) })
        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = { vm.resend(email) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Chưa nhận được mã? Gửi lại")
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton("Tiếp tục", onClick = { vm.submitOtp(email) })
    }
}

/** Ô nhập OTP dạng các ô vuông. */
@Composable
private fun OtpInput(value: String, onValueChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        decorationBox = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)) {
                repeat(OtpService.OTP_LENGTH) { i ->
                    val ch = value.getOrNull(i)?.toString().orEmpty()
                    val active = i == value.length
                    Box(
                        Modifier
                            .size(52.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .border(
                                BorderStroke(if (active) 2.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) { Text(ch, style = MaterialTheme.typography.titleLarge) }
                }
            }
        }
    )
}

/** Màn 3/4: tạo mật khẩu mới. Nhận email + otp từ màn 1, 2. */
@Composable
fun ForgotNewPasswordScreen(onBack: () -> Unit, onNext: (password: String) -> Unit) {
    val vm = forgotViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.next) { state.next?.let { pw -> vm.consumeNext(); onNext(pw) } }
    ForgotScaffold(3, onBack) {
        AuthHeader("Tạo mật khẩu mới", "Mật khẩu mới cần khác mật khẩu bạn đã dùng trước đây.")
        Spacer(Modifier.height(28.dp))
        UthTextField(state.input, vm::onInput, "Mật khẩu mới", Icons.Outlined.Lock, isPassword = true)
        Spacer(Modifier.height(12.dp))
        UthTextField(state.input2, vm::onInput2, "Nhập lại mật khẩu", Icons.Outlined.Lock, isPassword = true, imeAction = ImeAction.Done, error = state.error)
        Spacer(Modifier.height(24.dp))
        PrimaryButton("Tiếp tục", onClick = vm::submitNewPassword)
    }
}

/** Màn 4/4: hiện lại toàn bộ dữ liệu nhận được từ 3 màn trước rồi xác nhận. */
@Composable
fun ForgotConfirmScreen(email: String, otp: String, password: String, onBack: () -> Unit, onDone: () -> Unit) {
    val vm = forgotViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.next) {
        if (state.next == "done") {
            state.info?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
            vm.consumeNext()
            onDone()
        }
    }
    LaunchedEffect(state.error) { state.error?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() } }

    ForgotScaffold(4, onBack) {
        AuthHeader("Xác nhận", "Kiểm tra lại thông tin trước khi đặt lại mật khẩu.")
        Spacer(Modifier.height(20.dp))
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Dữ liệu nhận từ các màn trước: email (màn 1), mã OTP (màn 2), mật khẩu (màn 3).",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        UthTextField(email, {}, "Email", Icons.Outlined.Email, readOnly = true)
        Spacer(Modifier.height(12.dp))
        UthTextField(otp, {}, "Mã OTP", Icons.Outlined.Pin, readOnly = true)
        Spacer(Modifier.height(12.dp))
        UthTextField(password, {}, "Mật khẩu", Icons.Outlined.Lock, isPassword = true, readOnly = true)
        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(24.dp))
        PrimaryButton("Xác nhận", onClick = { vm.confirm(email, password) }, loading = state.loading)
    }
}
