package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
 * @param isBookmarked Indique si le verset est marqué.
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
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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

/**
 * Aperçu du composant VerseCard avec le premier verset échantillon.
 */
@Preview(showBackground = true)
@Composable
fun VerseCardPreview() {
    BibleAppTheme {
        VerseCard(
            verse = sampleVerses.first(),
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {}
        )
    }
}

/**
 * Aperçu du composant VerseCard avec un verset plus long pour vérifier le rendu du texte.
 */
@Preview(showBackground = true)
@Composable
fun VerseCardLongTextPreview() {
    BibleAppTheme {
        VerseCard(
            verse = sampleVerses[1],
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {}
        )
    }
}
