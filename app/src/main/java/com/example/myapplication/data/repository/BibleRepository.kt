package com.example.myapplication.data.repository

import android.content.Context
import android.util.Log
import com.example.myapplication.data.api.BibleApi
import com.example.myapplication.data.api.BibleApiClient
import com.example.myapplication.model.BibleBook
import com.example.myapplication.model.BibleVerse
import com.example.myapplication.model.Testament
import com.example.myapplication.model.defaultBibleBooks
import com.example.myapplication.model.getBookNameById
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Extension nettoyant les balises HTML et entités fréquemment retournées par l'API.
 */
fun String.cleanHtml(): String {
    return this.replace(Regex("<[^>]*>"), "")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .trim()
}

/**
 * DTO interne pour la persistance locale des versets mis en cache sur disque.
 */
private data class CachedVerse(
    val verse: Int,
    val text: String
)

class BibleRepository(
    context: Context,
    private val api: BibleApi = BibleApiClient.service
) {
    private val appContext = context.applicationContext
    private val gson = Gson()

    /**
     * Récupère la liste des 66 livres de la Bible.
     * En cas d'erreur ou hors-ligne, renvoie la liste locale par défaut.
     */
    suspend fun getBooks(): Result<List<BibleBook>> = withContext(Dispatchers.IO) {
        try {
            Log.d("Bible", "Appel API getBooks(FRLSG)")
            val dtoList = api.getBooks()
            val books = dtoList.map { dto ->
                val bId = dto.bookid ?: 1
                BibleBook(
                    bookId = bId,
                    name = dto.name ?: getBookNameById(bId),
                    chaptersCount = dto.chapters ?: 1,
                    testament = if (bId <= 39) Testament.OLD else Testament.NEW
                )
            }
            Log.d("Bible", "getBooks succès : ${books.size} livres chargés")
            Result.success(books)
        } catch (e: Exception) {
            Log.w("Bible", "getBooks échec (fallback local) : ${e.localizedMessage}")
            Result.success(defaultBibleBooks)
        }
    }

    /**
     * Récupère les versets d'un chapitre.
     * Tente d'abord le réseau, sauvegarde en cache disque, ou lit le cache en cas d'absence de réseau.
     */
    suspend fun getChapter(bookId: Int, chapter: Int): Result<List<BibleVerse>> = withContext(Dispatchers.IO) {
        val cacheFile = getCacheFile(bookId, chapter)
        val bookName = getBookNameById(bookId)

        try {
            Log.d("Bible", "Appel API getChapter(bookId=$bookId, chapter=$chapter)")
            val dtoList = api.getChapter(bookId, chapter)
            val verses = dtoList.map { dto ->
                val vNum = dto.verse ?: 1
                val rawText = dto.text ?: ""
                BibleVerse(
                    id = "$bookId:$chapter:$vNum",
                    bookId = bookId,
                    bookName = bookName,
                    chapter = chapter,
                    verse = vNum,
                    text = rawText.cleanHtml()
                )
            }

            if (verses.isNotEmpty()) {
                saveToCache(cacheFile, dtoList.map { CachedVerse(it.verse ?: 1, (it.text ?: "").cleanHtml()) })
            }
            Log.d("Bible", "getChapter succès : ${verses.size} versets reçus pour $bookName $chapter")
            Result.success(verses)
        } catch (networkException: Exception) {
            Log.w("Bible", "getChapter réseau échoué, tentative cache disque : ${networkException.localizedMessage}")
            val cachedVerses = loadFromCache(cacheFile)
            if (!cachedVerses.isNullOrEmpty()) {
                val verses = cachedVerses.map { cached ->
                    BibleVerse(
                        id = "$bookId:$chapter:${cached.verse}",
                        bookId = bookId,
                        bookName = bookName,
                        chapter = chapter,
                        verse = cached.verse,
                        text = cached.text
                    )
                }
                Log.d("Bible", "getChapter succès via cache disque : ${verses.size} versets")
                Result.success(verses)
            } else {
                Log.e("Bible", "getChapter échec total (réseau & cache vide)")
                Result.failure(networkException)
            }
        }
    }

    /**
     * Effectue une recherche textuelle sur l'ensemble de la Bible.
     */
    suspend fun search(query: String, page: Int = 1): Result<List<BibleVerse>> = withContext(Dispatchers.IO) {
        try {
            Log.d("Bible", "Appel API search(query=$query, page=$page)")
            val response = api.search(query = query, page = page)
            val results = response.results?.map { dto ->
                val bId = dto.book ?: 1
                val cNum = dto.chapter ?: 1
                val vNum = dto.verse ?: 1
                val bookName = getBookNameById(bId)
                BibleVerse(
                    id = "$bId:$cNum:$vNum",
                    bookId = bId,
                    bookName = bookName,
                    chapter = cNum,
                    verse = vNum,
                    text = (dto.text ?: "").cleanHtml()
                )
            } ?: emptyList()
            Log.d("Bible", "search succès : ${results.size} résultats trouvés")
            Result.success(results)
        } catch (e: Exception) {
            Log.e("Bible", "search échec : ${e.localizedMessage}")
            Result.failure(e)
        }
    }

    // ==================== GESTION DU CACHE DISQUE ====================

    private fun getCacheFile(bookId: Int, chapter: Int): File {
        val cacheDir = File(appContext.filesDir, "chapters")
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
        return File(cacheDir, "chapter_${bookId}_${chapter}.json")
    }

    private fun saveToCache(file: File, verses: List<CachedVerse>) {
        try {
            val json = gson.toJson(verses)
            file.writeText(json)
        } catch (e: Exception) {
            Log.e("Bible", "saveToCache échec : ${e.localizedMessage}")
        }
    }

    private fun loadFromCache(file: File): List<CachedVerse>? {
        return try {
            if (file.exists()) {
                val json = file.readText()
                if (json.isBlank() || json.trim() == "[]") {
                    file.delete()
                    return null
                }
                val type = object : TypeToken<List<CachedVerse>>() {}.type
                val result: List<CachedVerse>? = gson.fromJson(json, type)
                if (result.isNullOrEmpty()) {
                    file.delete()
                    null
                } else result
            } else null
        } catch (e: Exception) {
            file.delete()
            null
        }
    }
}
