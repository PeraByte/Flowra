package com.koasac.flowra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.koasac.flowra.data.preferences.ThemeMode
import com.koasac.flowra.di.ServiceLocator
import com.koasac.flowra.ui.navigation.FlowraNavGraph
import com.koasac.flowra.ui.theme.FlowraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val prefs = ServiceLocator.preferencesRepository(applicationContext)
        setContent {
            val themeMode by prefs.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
            val dark = when (themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }
            FlowraTheme(darkTheme = dark) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(com.koasac.flowra.ui.theme.FlowraTheme.extras.backgroundBrush)
                ) {
                    FlowraNavGraph()
                }
            }
        }
    }
}
