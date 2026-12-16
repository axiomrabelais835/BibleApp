package com.example.myapplication.ui.screens

import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.model.Verse
import com.example.myapplication.model.sampleVerses
import com.example.myapplication.ui.components.VerseCard
import com.example.myapplication.ui.theme.BibleAppTheme

/**
 * Formate un verset biblique pour le partage ou la copie.
 * Format produit : « texte du verset » — Livre Référence (Traduction)
 */
fun formatVerseForSharing(context: Context, verse: Verse): String {
    val text = context.getString(verse.text)
    val book = context.getString(verse.book)
    val reference = context.getString(verse.reference)
    val translation = context.getString(verse.translation)

    val refString = if (reference.startsWith(book)) reference else "$book $reference"
    return "« $text » — $refString ($translation)"
}

/**
 * Écran principal de lecture de la Bible.
 * Respecte le State Hoisting : ne conserve aucun état interne.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleReadingScreen(
    verses: List<Verse>,
    onBookmarkClick: (Verse) -> Unit,
    onShareClick: (Verse) -> Unit,
    onCopyClick: (Verse) -> Unit,
    modifier: Modifier = Modifier,
    isBookmarked: (Verse) -> Boolean = { false },
) {
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceContainerLow,
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceContainer
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(id = R.string.app_title),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(
                    items = verses,
                    key = { it.reference }
                ) { verse ->
                    VerseCard(
                        verse = verse,
                        onBookmarkClick = onBookmarkClick,
                        onShareClick = onShareClick,
                        onCopyClick = onCopyClick,
                        isBookmarked = isBookmarked(verse),
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Mode Clair")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Mode Sombre")
@Composable
fun BibleReadingScreenPreview() {
    BibleAppTheme {
        BibleReadingScreen(
            verses = sampleVerses,
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {}
        )
    }
}
