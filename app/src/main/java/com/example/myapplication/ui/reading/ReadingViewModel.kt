package com.example.myapplication.ui.reading

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.preferences.UserPreferencesRepository
import com.example.myapplication.data.repository.BibleRepository
import com.example.myapplication.model.BibleVerse
import com.example.myapplication.model.defaultBibleBooks
import com.example.myapplication.model.getBookNameById
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ReadingUiState {
    data object Loading : ReadingUiState
    data class Success(
        val bookId: Int,
        val bookName: String,
        val chapter: Int,
        val totalChapters: Int,
        val verses: List<BibleVerse>
    ) : ReadingUiState
    data class Error(val message: String, val bookId: Int, val chapter: Int) : ReadingUiState
}

class ReadingViewModel(
    private val repository: BibleRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val initialBookId: Int,
    private val initialChapter: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow<ReadingUiState>(ReadingUiState.Loading)
    val uiState: StateFlow<ReadingUiState> = _uiState.asStateFlow()

    private var currentBookId = initialBookId
    private var currentChapter = initialChapter

    init {
        loadChapter(currentBookId, currentChapter)
    }

    fun loadChapter(bookId: Int, chapter: Int) {
        currentBookId = bookId
        currentChapter = chapter

        viewModelScope.launch {
            _uiState.value = ReadingUiState.Loading
            preferencesRepository.saveLastRead(bookId, chapter)

            val bookName = getBookNameById(bookId)
            val totalChapters = defaultBibleBooks.find { it.bookId == bookId }?.chaptersCount ?: 1

            val result = repository.getChapter(bookId, chapter)
            result.onSuccess { list ->
                _uiState.value = ReadingUiState.Success(
                    bookId = bookId,
                    bookName = bookName,
                    chapter = chapter,
                    totalChapters = totalChapters,
                    verses = list
                )
            }.onFailure { error ->
                _uiState.value = ReadingUiState.Error(
                    message = error.localizedMessage ?: "Erreur d'accès au chapitre. Vérifiez votre connexion.",
                    bookId = bookId,
                    chapter = chapter
                )
            }
        }
    }

    fun retry() {
        loadChapter(currentBookId, currentChapter)
    }

    fun previousChapter() {
        if (currentChapter > 1) {
            loadChapter(currentBookId, currentChapter - 1)
        } else if (currentBookId > 1) {
            val prevBook = defaultBibleBooks.find { it.bookId == currentBookId - 1 }
            val prevChapters = prevBook?.chaptersCount ?: 1
            loadChapter(currentBookId - 1, prevChapters)
        }
    }

    fun nextChapter() {
        val currentBook = defaultBibleBooks.find { it.bookId == currentBookId }
        val maxChapters = currentBook?.chaptersCount ?: 1
        if (currentChapter < maxChapters) {
            loadChapter(currentBookId, currentChapter + 1)
        } else if (currentBookId < 66) {
            loadChapter(currentBookId + 1, 1)
        }
    }

    class Factory(
        private val repository: BibleRepository,
        private val preferencesRepository: UserPreferencesRepository,
        private val bookId: Int,
        private val chapter: Int
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReadingViewModel(repository, preferencesRepository, bookId, chapter) as T
        }
    }
}
