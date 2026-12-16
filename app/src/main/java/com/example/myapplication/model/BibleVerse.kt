package com.example.myapplication.model

/**
 * Modèle représentant un verset de la Bible complète.
 *
 * @param id Identifiant unique au format "bookId:chapter:verse".
 * @param bookId Numéro du livre (1 à 66).
 * @param bookName Nom du livre (ex: "Genèse").
 * @param chapter Numéro du chapitre.
 * @param verse Numéro du verset.
 * @param text Contenu textuel nettoyé du verset.
 * @param translation Nom de la traduction (ex: "Louis Segond 1910").
 */
data class BibleVerse(
    val id: String,
    val bookId: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val translation: String = "Louis Segond 1910"
)
