package com.example.myapplication

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication.model.sampleVerses
import com.example.myapplication.ui.screens.BibleReadingScreen
import com.example.myapplication.ui.screens.SplashScreen
import com.example.myapplication.ui.screens.formatVerseForSharing
import com.example.myapplication.ui.theme.BibleAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BibleAppTheme {
                MainContent()
            }
        }
    }
}

@Composable
fun MainContent() {
    // État conservant l'affichage du splash screen qui survit à la rotation
    var showSplash by rememberSaveable { mutableStateOf(true) }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(durationMillis = 600),
        label = "splashTransition"
    ) { isSplash ->
        if (isSplash) {
            SplashScreen(onFinished = { showSplash = false })
        } else {
            BibleAppContainer()
        }
    }
}

@Composable
fun BibleAppContainer() {
    val context = LocalContext.current

    // État conservant les références des versets marqués qui survit à la rotation
    var bookmarkedVerseRefs by rememberSaveable(
        saver = listSaver(
            save = { state -> state.value.toList() },
            restore = { list -> mutableStateOf(list.toSet()) }
        )
    ) {
        mutableStateOf(emptySet<Int>())
    }

    BibleReadingScreen(
        verses = sampleVerses,
        isBookmarked = { verse -> verse.reference in bookmarkedVerseRefs },
        onBookmarkClick = { verse ->
            bookmarkedVerseRefs = if (verse.reference in bookmarkedVerseRefs) {
                bookmarkedVerseRefs - verse.reference
            } else {
                bookmarkedVerseRefs + verse.reference
            }
        },
        onCopyClick = { verse ->
            val formattedText = formatVerseForSharing(context, verse)
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText(context.getString(R.string.action_copy), formattedText)
            clipboard.setPrimaryClip(clip)

            if (Build.VERSION.SDK_INT < 33) {
                Toast.makeText(context, context.getString(R.string.verse_copied), Toast.LENGTH_SHORT).show()
            }
        },
        onShareClick = { verse ->
            val formattedText = formatVerseForSharing(context, verse)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                putExtra(Intent.EXTRA_TEXT, formattedText)
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, context.getString(R.string.share_title))
            context.startActivity(shareIntent)
        }
    )
}
