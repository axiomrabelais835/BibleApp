package com.example.myapplication.data.api

import com.google.gson.annotations.SerializedName

/**
 * DTO représentant un livre retourné par l'API bolls.life.
 */
data class BookDto(
    @SerializedName("bookid") val bookid: Int? = 1,
    @SerializedName("name") val name: String? = "",
    @SerializedName("chapters") val chapters: Int? = 1
)

/**
 * DTO représentant un verset d'un chapitre retourné par l'API.
 */
data class VerseDto(
    @SerializedName("pk") val pk: Int? = null,
    @SerializedName("verse") val verse: Int? = 1,
    @SerializedName("text") val text: String? = ""
)

/**
 * DTO de réponse lors d'une recherche textuelle.
 */
data class SearchResponseDto(
    @SerializedName("results") val results: List<SearchResultDto>? = emptyList(),
    @SerializedName("exact_matches") val exactMatches: Int? = 0,
    @SerializedName("total") val total: Int? = 0
)

/**
 * DTO représentant un résultat individuel de recherche.
 */
data class SearchResultDto(
    @SerializedName("book") val book: Int? = 1,
    @SerializedName("chapter") val chapter: Int? = 1,
    @SerializedName("verse") val verse: Int? = 1,
    @SerializedName("text") val text: String? = ""
)
