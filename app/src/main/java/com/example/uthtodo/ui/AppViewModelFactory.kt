package com.example.uthtodo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.uthtodo.UthTodoApp
import com.example.uthtodo.di.AppContainer

/**
 * Tạo ViewModel có nhận repository từ [AppContainer].
 * Cách dùng trong màn hình: `viewModel(factory = appViewModelFactory { HomeViewModel(it.taskRepository) })`
 */
inline fun <reified VM : ViewModel> appViewModelFactory(
    crossinline create: (AppContainer) -> VM
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val app = extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as UthTodoApp
        return create(app.container) as T
    }
}
