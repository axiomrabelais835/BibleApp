package com.example.myapplication.model

import androidx.annotation.StringRes

/**
 * Représente un verset biblique référençant les ressources de chaînes de caractères.
 */
data class Verse(
    @StringRes val book: Int,
    @StringRes val reference: Int,
    @StringRes val text: Int,
    @StringRes val translation: Int
)
