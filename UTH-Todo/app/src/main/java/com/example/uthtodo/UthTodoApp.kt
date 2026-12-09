package com.example.uthtodo

import android.app.Application
import com.example.uthtodo.di.AppContainer

class UthTodoApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
