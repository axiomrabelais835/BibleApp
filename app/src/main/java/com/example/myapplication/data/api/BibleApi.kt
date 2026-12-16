package com.example.myapplication.data.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BibleApi {

    @GET("get-books/FRLSG/")
    suspend fun getBooks(): List<BookDto>

    @GET("get-chapter/FRLSG/{bookId}/{chapter}/")
    suspend fun getChapter(
        @Path("bookId") bookId: Int,
        @Path("chapter") chapter: Int
    ): List<VerseDto>

    @GET("v2/find/FRLSG")
    suspend fun search(
        @Query("search") query: String,
        @Query("match_case") matchCase: Boolean = false,
        @Query("match_whole") matchWhole: Boolean = false,
        @Query("page") page: Int = 1
    ): SearchResponseDto
}
