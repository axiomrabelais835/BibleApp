package com.example.myapplication.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.preferences.LastRead
import com.example.myapplication.data.preferences.UserPreferencesRepository
import com.example.myapplication.data.repository.BibleRepository
import com.example.myapplication.model.BibleBook
import com.example.myapplication.model.Testament
import com.example.myapplication.model.Verse
import com.example.myapplication.model.sampleVerses
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class HomeUiState(
    val books: List<BibleBook> = emptyList(),
    val filteredBooks: List<BibleBook> = emptyList(),
    val selectedFilter: BookFilter = BookFilter.ALL,
    val lastRead: LastRead = LastRead(1, 1),
    val verseOfTheDay: Verse = sampleVerses.first()
)

enum class BookFilter {
    ALL, OLD_TESTAMENT, NEW_TESTAMENT
}

class HomeViewModel(
    private val repository: BibleRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    private val dailyVerse = sampleVerses[dayOfYear % sampleVerses.size]

    val uiState: StateFlow<HomeUiState> = combine(
        flow { emit(repository.getBooks().getOrDefault(emptyList())) },
        preferencesRepository.lastReadFlow
    ) { books, lastRead ->
        HomeUiState(
            books = books,
            filteredBooks = books,
            selectedFilter = BookFilter.ALL,
            lastRead = lastRead,
            verseOfTheDay = dailyVerse
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    class Factory(
        private val repository: BibleRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository, preferencesRepository) as T
        }
    }
}
