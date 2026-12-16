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
 * Normalise une chaîne pour la recherche sans casse ni accents.
 */
fun String.normalizeForSearch(): String {
    return this.lowercase()
        .replace("é", "e")
        .replace("è", "e")
        .replace("ê", "e")
        .replace("ë", "e")
        .replace("à", "a")
        .replace("â", "a")
        .replace("ä", "a")
        .replace("ô", "o")
        .replace("ö", "o")
        .replace("û", "u")
        .replace("ü", "u")
        .replace("ç", "c")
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

    private val authorBookMap = mapOf(
        "moise" to listOf(1, 2, 3, 4, 5),
        "david" to listOf(19),
        "salomon" to listOf(20, 21, 22),
        "esaie" to listOf(23),
        "jeremie" to listOf(24, 25),
        "ezechiel" to listOf(26),
        "daniel" to listOf(27),
        "matthieu" to listOf(40),
        "marc" to listOf(41),
        "luc" to listOf(42, 44),
        "jean" to listOf(43, 62, 63, 64, 66),
        "paul" to listOf(45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58),
        "pierre" to listOf(60, 61),
        "jacques" to listOf(59),
        "jude" to listOf(65)
    )

    /**
     * Récupère la liste des 66 livres de la Bible.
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
     * Effectue une recherche intelligente combinant :
     * 1. La recherche par référence directe (ex: "Jean 3:16", "Romains 8", "Psaumes 23")
     * 2. La recherche par auteur (ex: "Paul", "Moïse", "David", "Jean", "Pierre")
     * 3. La recherche textuelle globale dans la Bible (ex: "amour", "lumière", "paix")
     */
    suspend fun searchSmart(query: String, page: Int = 1): Result<List<BibleVerse>> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return@withContext Result.success(emptyList())

        val normalized = cleanQuery.normalizeForSearch()
        val resultsList = mutableListOf<BibleVerse>()
        val seenIds = mutableSetOf<String>()

        // 1. Détection de référence directe (Ex: "Jean 3:16", "Romains 8:28", "Psaumes 23")
        val refMatch = parseReference(cleanQuery)
        if (refMatch != null) {
            val (book, chapterNum, verseNum) = refMatch
            val targetChapter = chapterNum ?: 1
            val chapterRes = getChapter(book.bookId, targetChapter)
            chapterRes.getOrNull()?.let { verses ->
                val filtered = if (verseNum != null) {
                    verses.filter { it.verse == verseNum }
                } else {
                    verses
                }
                for (v in filtered) {
                    if (seenIds.add(v.id)) {
                        resultsList.add(v)
                    }
                }
            }
        }

        // 2. Détection d'auteur traditionnel (Ex: "Paul", "Moïse", "David", "Salomon", "Jean")
        val authorBooks = authorBookMap[normalized] ?: emptyList()
        if (authorBooks.isNotEmpty()) {
            for (bId in authorBooks.take(3)) {
                val chapterRes = getChapter(bId, 1)
                chapterRes.getOrNull()?.take(5)?.let { verses ->
                    for (v in verses) {
                        if (seenIds.add(v.id)) {
                            resultsList.add(v)
                        }
                    }
                }
            }
        }

        // 3. Recherche textuelle globale via API REST Bolls Life
        try {
            val response = api.search(query = cleanQuery, page = page)
            response.results?.forEach { dto ->
                val bId = dto.book ?: 1
                val cNum = dto.chapter ?: 1
                val vNum = dto.verse ?: 1
                val bookName = getBookNameById(bId)
                val verse = BibleVerse(
                    id = "$bId:$cNum:$vNum",
                    bookId = bId,
                    bookName = bookName,
                    chapter = cNum,
                    verse = vNum,
                    text = (dto.text ?: "").cleanHtml()
                )
                if (seenIds.add(verse.id)) {
                    resultsList.add(verse)
                }
            }
        } catch (e: Exception) {
            Log.w("Bible", "Recherche textuelle API échec : ${e.localizedMessage}")
        }

        Log.d("Bible", "searchSmart total : ${resultsList.size} versets trouvés pour « $cleanQuery »")
        Result.success(resultsList)
    }

    /**
     * Effectue une recherche textuelle simple.
     */
    suspend fun search(query: String, page: Int = 1): Result<List<BibleVerse>> {
        return searchSmart(query, page)
    }

    private fun parseReference(query: String): Triple<BibleBook, Int?, Int?>? {
        val normalized = query.normalizeForSearch()
        // Format supporté: "1 jean 3:16", "jean 3:16", "jean 3", "jean", "psaumes 23"
        val regex = Regex("^([1-3]?\\s*[a-z]+)(?:\\s+(\\d+))?(?::(\\d+))?$")
        val match = regex.find(normalized) ?: return null

        val rawBookStr = match.groupValues[1].trim()
        val chapterStr = match.groupValues[2].ifEmpty { null }
        val verseStr = match.groupValues[3].ifEmpty { null }

        val matchedBook = defaultBibleBooks.find { book ->
            val normBookName = book.name.normalizeForSearch()
            normBookName == rawBookStr || normBookName.startsWith(rawBookStr) || rawBookStr.startsWith(normBookName)
        } ?: return null

        val chapterNum = chapterStr?.toIntOrNull()
        val verseNum = verseStr?.toIntOrNull()

        return Triple(matchedBook, chapterNum, verseNum)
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
