package com.example.myapplication.ui.atoms

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.ui.theme.BibleAppTheme

/**
 * Composant Atom affichant le texte principal du verset.
 *
 * @param text Le contenu textuel du verset.
 * @param modifier Le modifier permettant d'ajuster l'apparence et le layout.
 */
@Composable
fun VerseBodyText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.padding(vertical = 8.dp, horizontal = 12.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun VerseBodyTextPreview() {
    BibleAppTheme {
        VerseBodyText(
            text = stringResource(id = R.string.verse_jer_7_7_text)
        )
    }
}
