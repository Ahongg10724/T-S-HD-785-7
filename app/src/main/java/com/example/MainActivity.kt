package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.Hd785Database
import com.example.data.repository.TroubleshootingRepository
import com.example.ui.navigation.Hd785AppScaffold
import com.example.ui.theme.HD785DiagTheme
import com.example.ui.viewmodel.DiagnosticsViewModel
import com.example.ui.viewmodel.DiagnosticsViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = Hd785Database.getInstance(applicationContext)
        val repository = TroubleshootingRepository(database.troubleshootingDao())
        val viewModelFactory = DiagnosticsViewModelFactory(repository)

        setContent {
            val viewModel: DiagnosticsViewModel = viewModel(factory = viewModelFactory)
            val darkOverride by viewModel.darkThemeOverride.collectAsStateWithLifecycle()
            val isDark = darkOverride ?: isSystemInDarkTheme()

            HD785DiagTheme(darkTheme = isDark) {
                Hd785AppScaffold(
                    viewModel = viewModel,
                    isDark = isDark
                )
            }
        }
    }
}
