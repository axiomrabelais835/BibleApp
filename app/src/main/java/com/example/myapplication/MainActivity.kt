package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication.data.preferences.AppThemeSetting
import com.example.myapplication.data.preferences.UserPreferencesRepository
import com.example.myapplication.data.repository.BibleRepository
import com.example.myapplication.ui.navigation.BibleNavHost
import com.example.myapplication.ui.screens.SplashScreen
import com.example.myapplication.ui.theme.BibleAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val appContext = remember(context) { context.applicationContext }
            val repository = remember(appContext) { BibleRepository(appContext) }
            val preferencesRepository = remember(appContext) { UserPreferencesRepository(appContext) }

            val themeSetting by preferencesRepository.appThemeFlow.collectAsState(initial = AppThemeSetting.SYSTEM)
            val fontSizeLevel by preferencesRepository.fontSizeLevelFlow.collectAsState(initial = 3)

            val darkTheme = when (themeSetting) {
                AppThemeSetting.LIGHT -> false
                AppThemeSetting.DARK -> true
                AppThemeSetting.SYSTEM -> isSystemInDarkTheme()
            }

            val fontSizeMultiplier = when (fontSizeLevel) {
                1 -> 0.85f
                2 -> 0.95f
                3 -> 1.00f
                4 -> 1.15f
                5 -> 1.30f
                else -> 1.00f
            }

            BibleAppTheme(darkTheme = darkTheme) {
                MainContent(
                    repository = repository,
                    userPreferencesRepository = preferencesRepository,
                    fontSizeMultiplier = fontSizeMultiplier
                )
            }
        }
    }
}

@Composable
fun MainContent(
    repository: BibleRepository,
    userPreferencesRepository: UserPreferencesRepository,
    fontSizeMultiplier: Float
) {
    var showSplash by rememberSaveable { mutableStateOf(true) }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(durationMillis = 600),
        label = "splashTransition"
    ) { isSplash ->
        if (isSplash) {
            SplashScreen(onFinished = { showSplash = false })
        } else {
            BibleNavHost(
                repository = repository,
                userPreferencesRepository = userPreferencesRepository,
                fontSizeMultiplier = fontSizeMultiplier
            )
        }
    }
}
