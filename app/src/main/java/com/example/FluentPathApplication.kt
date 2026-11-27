package com.example

import android.app.Application
import com.example.di.AppContainer

class FluentPathApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        container.ttsManager.shutdown()
        container.speechToTextManager.stopListening()
    }
}
