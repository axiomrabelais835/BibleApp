package com.example.myapplication.ui.atoms

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.ui.theme.BibleAppTheme

/**
 * Composant Atom d'icône d'action cliquable.
 *
 * @param icon L'icône vectorielle à afficher.
 * @param contentDescription Description d'accessibilité.
 * @param onClick Action exécutée lors du clic.
 * @param modifier Le modifier pour personnaliser la mise en page.
 */
@Composable
fun ActionIconAtom(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.padding(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ActionIconAtomPreview() {
    BibleAppTheme {
        ActionIconAtom(
            icon = Icons.Default.Bookmark,
            contentDescription = stringResource(id = R.string.action_bookmark),
            onClick = {}
        )
    }
}
