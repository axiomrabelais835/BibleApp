package com.example.myapplication.ui.molecules

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Molécule assemblant le nom du livre, le badge de référence et la traduction.
 */
@Composable
fun VerseHeaderMolecule(
    book: String,
    reference: String,
    translation: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Nom du livre
        Text(
            text = book,
            style = MaterialTheme.typography.titleMedium
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // Badge de référence (atome fait par le coéquipier, avec fallback temporaire si non fusionné)
        VerseReferenceBadgeStub(reference = reference)
        
        // Espace flexible pour repousser la traduction vers la droite
        Spacer(modifier = Modifier.weight(1f))
        
        // Traduction de la Bible
        Text(
            text = translation,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

/**
 * Stub provisoire en attendant que l'atome VerseReferenceBadge de ton coéquipier soit disponible.
 */
@Composable
private fun VerseReferenceBadgeStub(
    reference: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = reference,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

/**
 * Molécule représentant la barre d'actions (Bookmark, Share, Copy).
 * Totalement stateless (sans état interne) : les clics remontent via des lambdas.
 */
@Composable
fun VerseActionsRow(
    onBookmarkClick: () -> Unit,
    onShareClick: () -> Unit,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Variante 1 : IconButton pour le Bookmark
        IconButton(onClick = onBookmarkClick) {
            Icon(
                imageVector = Icons.Default.Bookmark,
                contentDescription = "Ajouter aux favoris"
            )
        }

        // Variante 2 : IconButton pour le Partage
        IconButton(onClick = onShareClick) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Partager le verset"
            )
        }

        // Variante 3 : TextButton combiné avec une icône pour la Copie
        TextButton(onClick = onCopyClick) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Copier")
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true)
@Composable
fun VerseHeaderMoleculePreview() {
    MaterialTheme {
        VerseHeaderMolecule(
            book = "Jérémie",
            reference = "7:7",
            translation = "LSG"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun VerseActionsRowPreview() {
    MaterialTheme {
        VerseActionsRow(
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {}
        )
    }
}
