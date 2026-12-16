package com.example.myapplication.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.preferences.UserPreferencesRepository
import com.example.myapplication.data.repository.BibleRepository
import com.example.myapplication.model.BibleVerse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data class Success(val bookmarkedVerses: List<BibleVerse>) : FavoritesUiState
    data object Empty : FavoritesUiState
}

class FavoritesViewModel(
    private val repository: BibleRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.value = FavoritesUiState.Loading
            preferencesRepository.bookmarksFlow.collect { bookmarkIds ->
                if (bookmarkIds.isEmpty()) {
                    _uiState.value = FavoritesUiState.Empty
                } else {
                    val list = mutableListOf<BibleVerse>()
                    for (id in bookmarkIds) {
                        val parts = id.split(":")
                        if (parts.size == 3) {
                            val bookId = parts[0].toIntOrNull()
                            val chapter = parts[1].toIntOrNull()
                            val verseNum = parts[2].toIntOrNull()
                            if (bookId != null && chapter != null && verseNum != null) {
                                val res = repository.getChapter(bookId, chapter)
                                res.getOrNull()?.find { it.verse == verseNum }?.let { verse ->
                                    list.add(verse)
                                }
                            }
                        }
                    }
                    if (list.isEmpty()) {
                        _uiState.value = FavoritesUiState.Empty
                    } else {
                        _uiState.value = FavoritesUiState.Success(list)
                    }
                }
            }
        }
    }

    fun removeBookmark(verseId: String) {
        viewModelScope.launch {
            preferencesRepository.removeBookmark(verseId)
        }
    }

    class Factory(
        private val repository: BibleRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FavoritesViewModel(repository, preferencesRepository) as T
        }
    }
}
