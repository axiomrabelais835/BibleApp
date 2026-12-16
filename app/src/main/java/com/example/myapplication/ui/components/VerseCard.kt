package com.example.myapplication.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Verse
import com.example.myapplication.model.sampleVerses
import com.example.myapplication.ui.atoms.VerseBodyText
import com.example.myapplication.ui.molecules.VerseActionsRow
import com.example.myapplication.ui.molecules.VerseHeaderMolecule
import com.example.myapplication.ui.theme.BibleAppTheme

/**
 * Composant réutilisable et stateless affichant une carte de verset biblique.
 *
 * @param verse Le verset à afficher contenant les identifiants de ressources de chaînes.
 * @param onBookmarkClick Callback déclenché lors du clic sur le bouton favori.
 * @param onShareClick Callback déclenché lors du clic sur le bouton de partage.
 * @param onCopyClick Callback déclenché lors du clic sur le bouton de copie.
 * @param modifier Le Modifier appliqué à la carte.
<<<<<<< HEAD
 * @param isBookmarked Indique si le verset est marqué.
=======
 * @param isBookmarked Indique si le verset est marqué comme favori.
>>>>>>> f58003306173502b70793c088c033df9f0ec276a
 */
@Composable
fun VerseCard(
    verse: Verse,
    onBookmarkClick: (Verse) -> Unit,
    onShareClick: (Verse) -> Unit,
    onCopyClick: (Verse) -> Unit,
    modifier: Modifier = Modifier,
    isBookmarked: Boolean = false
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Entête de la carte avec livre, référence et traduction
            VerseHeaderMolecule(
                book = stringResource(id = verse.book),
                reference = stringResource(id = verse.reference),
                translation = stringResource(id = verse.translation)
            )

            // Corps textuel du verset
            VerseBodyText(
                text = stringResource(id = verse.text)
            )

            // Séparateur discret avant la barre d'actions
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                thickness = 1.dp
            )

            // Rangée des boutons d'action
            VerseActionsRow(
                onBookmarkClick = { onBookmarkClick(verse) },
                onShareClick = { onShareClick(verse) },
                onCopyClick = { onCopyClick(verse) },
                isBookmarked = isBookmarked
            )
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Mode Clair")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Mode Sombre")
@Composable
fun VerseCardPreview() {
    BibleAppTheme {
        VerseCard(
            verse = sampleVerses.first(),
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {},
            isBookmarked = false
        )
    }
}

@Preview(showBackground = true, name = "Mode Clair - Marqué")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Mode Sombre - Marqué")
@Composable
fun VerseCardBookmarkedPreview() {
    BibleAppTheme {
        VerseCard(
            verse = sampleVerses.first(),
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {},
            isBookmarked = true
        )
    }
}
