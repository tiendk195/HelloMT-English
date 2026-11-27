package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ThemeMode
import com.example.ui.navigation.FluentPathAppRoot
import com.example.ui.theme.FluentPathTheme
import com.example.ui.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as FluentPathApplication).container

        setContent {
            val appViewModel: AppViewModel = viewModel(
                factory = AppViewModel.factory(appContainer.repository)
            )
            val rootState by appViewModel.uiState.collectAsStateWithLifecycle()

            val isDarkTheme = when (rootState.preferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            FluentPathTheme(
                darkTheme = isDarkTheme,
                dynamicColor = rootState.preferences.dynamicColor
            ) {
                FluentPathAppRoot(
                    appContainer = appContainer,
                    rootState = rootState
                )
            }
        }
    }
}
