package com.example.myapplication.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore by preferencesDataStore(name = "user_preferences")

data class LastRead(
    val bookId: Int = 1,
    val chapter: Int = 1
)

enum class AppThemeSetting {
    SYSTEM, LIGHT, DARK
}

class UserPreferencesRepository(context: Context) {

    private val appContext = context.applicationContext

    companion object {
        private val BOOKMARKS_KEY = stringSetPreferencesKey("bookmarks")
        private val LAST_READ_BOOK = intPreferencesKey("last_read_book")
        private val LAST_READ_CHAPTER = intPreferencesKey("last_read_chapter")
        private val FONT_SIZE_LEVEL = intPreferencesKey("font_size_level") // 1 à 5
        private val APP_THEME = stringPreferencesKey("app_theme")
    }

    val bookmarksFlow: Flow<Set<String>> = appContext.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            prefs[BOOKMARKS_KEY] ?: emptySet()
        }

    val lastReadFlow: Flow<LastRead> = appContext.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val book = prefs[LAST_READ_BOOK] ?: 1
            val chapter = prefs[LAST_READ_CHAPTER] ?: 1
            LastRead(book, chapter)
        }

    val fontSizeLevelFlow: Flow<Int> = appContext.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            prefs[FONT_SIZE_LEVEL] ?: 3 // Niveau 3 par défaut (moyen)
        }

    val appThemeFlow: Flow<AppThemeSetting> = appContext.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            when (prefs[APP_THEME]) {
                "LIGHT" -> AppThemeSetting.LIGHT
                "DARK" -> AppThemeSetting.DARK
                else -> AppThemeSetting.SYSTEM
            }
        }

    suspend fun toggleBookmark(verseId: String) {
        appContext.dataStore.edit { prefs ->
            val current = prefs[BOOKMARKS_KEY] ?: emptySet()
            if (verseId in current) {
                prefs[BOOKMARKS_KEY] = current - verseId
            } else {
                prefs[BOOKMARKS_KEY] = current + verseId
            }
        }
    }

    suspend fun removeBookmark(verseId: String) {
        appContext.dataStore.edit { prefs ->
            val current = prefs[BOOKMARKS_KEY] ?: emptySet()
            prefs[BOOKMARKS_KEY] = current - verseId
        }
    }

    suspend fun saveLastRead(bookId: Int, chapter: Int) {
        appContext.dataStore.edit { prefs ->
            prefs[LAST_READ_BOOK] = bookId
            prefs[LAST_READ_CHAPTER] = chapter
        }
    }

    suspend fun setFontSizeLevel(level: Int) {
        appContext.dataStore.edit { prefs ->
            prefs[FONT_SIZE_LEVEL] = level.coerceIn(1, 5)
        }
    }

    suspend fun setAppTheme(theme: AppThemeSetting) {
        appContext.dataStore.edit { prefs ->
            prefs[APP_THEME] = theme.name
        }
    }
}
