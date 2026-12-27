package com.sequelglass.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.sequelglass.app.core.designsystem.SequelGlassTheme
import com.sequelglass.app.core.designsystem.ThemeMode
import com.sequelglass.app.ui.navigation.SequelNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as SequelGlassApp).repository

        setContent {
            var themeMode by rememberSaveable { mutableStateOf(ThemeMode.DARK) }

            SequelGlassTheme(themeMode = themeMode) {
                SequelNavHost(
                    repository = repository,
                    themeMode = themeMode,
                    onThemeModeChange = { themeMode = it }
                )
            }
        }
    }
}
