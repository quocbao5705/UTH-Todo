package com.example.uthtodo

import android.app.Application
import com.example.uthtodo.data.notification.NotificationHelper
import com.example.uthtodo.data.notification.PushTopics
import com.example.uthtodo.di.AppContainer

class UthTodoApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)
        if (container.firebaseEnabled) PushTopics.subscribe()
    }
}
