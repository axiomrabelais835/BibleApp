package com.example.myapplication.ui.molecules

<<<<<<< HEAD
=======
import android.content.res.Configuration
>>>>>>> f58003306173502b70793c088c033df9f0ec276a
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.ui.atoms.VerseReferenceBadge
<<<<<<< HEAD
=======
import com.example.myapplication.ui.theme.BibleAppTheme
>>>>>>> f58003306173502b70793c088c033df9f0ec276a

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
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = book,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.width(8.dp))

<<<<<<< HEAD
        VerseReferenceBadge(text = reference)

        Spacer(modifier = Modifier.weight(1f))

=======
        // Badge de référence pill coloré
        VerseReferenceBadge(text = reference)

        // Espace flexible pour repousser la traduction vers la droite
        Spacer(modifier = Modifier.weight(1f))

        // Traduction de la Bible
>>>>>>> f58003306173502b70793c088c033df9f0ec276a
        Text(
            text = translation,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

/**
 * Molécule représentant la barre d'actions (Bookmark, Share, Copy).
 * Totalement stateless (sans état interne) : les clics remontent via des lambdas.
 *
 * @param isBookmarked Indique si le verset est actuellement dans les marque-pages.
 */
@Composable
fun VerseActionsRow(
    onBookmarkClick: () -> Unit,
    onShareClick: () -> Unit,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBookmarked: Boolean = false
) {
    val bookmarkIconColor by animateColorAsState(
        targetValue = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "bookmarkColorAnimation"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
<<<<<<< HEAD
=======
        // IconButton pour le Bookmark (Marque-page) avec cible tactile de 48.dp
>>>>>>> f58003306173502b70793c088c033df9f0ec276a
        IconButton(
            onClick = onBookmarkClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = stringResource(id = R.string.action_bookmark),
                tint = bookmarkIconColor
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

<<<<<<< HEAD
=======
        // TextButton stylé avec icône pour le Partage
>>>>>>> f58003306173502b70793c088c033df9f0ec276a
        TextButton(
            onClick = onShareClick,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(id = R.string.action_share),
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

<<<<<<< HEAD
=======
        // TextButton stylé avec icône pour la Copie
>>>>>>> f58003306173502b70793c088c033df9f0ec276a
        TextButton(
            onClick = onCopyClick,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(id = R.string.action_copy),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Mode Clair")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Mode Sombre")
@Composable
fun VerseHeaderMoleculePreview() {
    BibleAppTheme {
        VerseHeaderMolecule(
            book = "Jérémie",
            reference = "Jérémie 7:7",
<<<<<<< HEAD
            translation = "LSG"
=======
            translation = "LSG 1910"
>>>>>>> f58003306173502b70793c088c033df9f0ec276a
        )
    }
}

@Preview(showBackground = true, name = "Mode Clair")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Mode Sombre")
@Composable
fun VerseActionsRowPreview() {
    BibleAppTheme {
        VerseActionsRow(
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
fun VerseActionsRowBookmarkedPreview() {
    BibleAppTheme {
        VerseActionsRow(
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {},
            isBookmarked = true
        )
    }
}
