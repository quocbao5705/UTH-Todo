package com.example.uthtodo.ui.screens.auth

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uthtodo.ui.appViewModelFactory
import com.example.uthtodo.ui.components.AuthHeader
import com.example.uthtodo.ui.components.PrimaryButton
import com.example.uthtodo.ui.components.StepTopBar
import com.example.uthtodo.ui.components.UthTextField

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegistered: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = appViewModelFactory { RegisterViewModel(it.authRepository) }),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeSuccess()
            onRegistered()
        }
    }
    LaunchedEffect(state.error) { state.error?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() } }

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
        StepTopBar(onBack = onBack)
        Spacer(Modifier.height(8.dp))
        AuthHeader("Tạo tài khoản", "Đăng ký bằng email để lưu và đồng bộ công việc.")
        Spacer(Modifier.height(28.dp))
        UthTextField(state.name, viewModel::onName, "Họ và tên", Icons.Outlined.Person, error = state.nameError)
        Spacer(Modifier.height(12.dp))
        UthTextField(state.email, viewModel::onEmail, "Email", Icons.Outlined.Email, keyboardType = KeyboardType.Email, error = state.emailError)
        Spacer(Modifier.height(12.dp))
        UthTextField(state.password, viewModel::onPassword, "Mật khẩu (ít nhất 6 ký tự)", Icons.Outlined.Lock, isPassword = true, error = state.passwordError)
        Spacer(Modifier.height(12.dp))
        UthTextField(state.confirm, viewModel::onConfirm, "Nhập lại mật khẩu", Icons.Outlined.Lock, isPassword = true, imeAction = ImeAction.Done, error = state.confirmError)
        if (state.error != null) {
            Spacer(Modifier.height(10.dp))
            Text(state.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(24.dp))
        PrimaryButton("Đăng ký", onClick = viewModel::register, loading = state.loading)
        Spacer(Modifier.height(24.dp))
    }
}
