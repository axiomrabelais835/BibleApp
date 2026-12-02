package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.model.Verse
import com.example.myapplication.model.sampleVerses
import com.example.myapplication.ui.components.VerseCard
import com.example.myapplication.ui.theme.BibleAppTheme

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
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(id = R.string.app_title))
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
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
                    onCopyClick = onCopyClick
                )
            }
        }
    }
}

// ==================== PREVIEW ====================

@Preview(showBackground = true)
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
