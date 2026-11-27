package com.example.di

import android.content.Context
import com.example.data.local.FluentPathDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.repository.FluentPathRepository
import com.example.service.SpeechToTextManager
import com.example.service.TTSManager

class AppContainer(context: Context) {
    private val database: FluentPathDatabase by lazy {
        FluentPathDatabase.getInstance(context)
    }

    private val preferencesDataStore: UserPreferencesDataStore by lazy {
        UserPreferencesDataStore(context)
    }

    val repository: FluentPathRepository by lazy {
        FluentPathRepository(
            dao = database.fluentPathDao(),
            preferencesStore = preferencesDataStore
        )
    }

    val ttsManager: TTSManager by lazy {
        TTSManager(context)
    }

    val speechToTextManager: SpeechToTextManager by lazy {
        SpeechToTextManager(context)
    }
}
