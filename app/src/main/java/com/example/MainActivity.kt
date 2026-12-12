package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GradeCalculatorScreen
import com.example.ui.GradeCalculatorViewModel
import com.example.ui.theme.DZGradesTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: GradeCalculatorViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val isDark = uiState.darkThemeOverride ?: isSystemInDarkTheme()

      DZGradesTheme(darkTheme = isDark) {
        GradeCalculatorScreen(
          uiState = uiState,
          isDark = isDark,
          viewModel = viewModel,
        )
      }
    }
  }
}
