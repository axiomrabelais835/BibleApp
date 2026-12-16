package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.myapplication.model.sampleVerses
import com.example.myapplication.ui.screens.BibleReadingScreen
import com.example.myapplication.ui.theme.BibleAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BibleAppTheme {
                BibleReadingScreen(
                    verses = sampleVerses,
                    onBookmarkClick = {},
                    onShareClick = {},
                    onCopyClick = {}
                )
            }
        }
    }
}
