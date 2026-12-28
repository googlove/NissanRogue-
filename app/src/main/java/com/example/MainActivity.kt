package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.RogueDiagApp
import com.example.ui.RogueDiagViewModel
import com.example.ui.theme.RogueDiagTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: RogueDiagViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            RogueDiagTheme(
                themeMode = uiState.preferences.themeMode,
                liquidGlassEnabled = uiState.preferences.liquidGlassEnabled
            ) {
                RogueDiagApp(
                    viewModel = viewModel,
                    onSystemBarThemeUpdate = { isDark ->
                        val barStyle = if (isDark) {
                            SystemBarStyle.dark(Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                        }
                        enableEdgeToEdge(
                            statusBarStyle = barStyle,
                            navigationBarStyle = barStyle
                        )
                    }
                )
            }
        }
    }
}
