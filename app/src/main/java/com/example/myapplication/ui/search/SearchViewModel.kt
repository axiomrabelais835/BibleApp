package com.example.myapplication.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.BibleRepository
import com.example.myapplication.model.BibleVerse
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Success(val query: String, val results: List<BibleVerse>, val total: Int) : SearchUiState
    data object Empty : SearchUiState
    data class Error(val message: String) : SearchUiState
}

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val repository: BibleRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        _query
            .debounce(300)
            .distinctUntilChanged()
            .onEach { text ->
                val trimmed = text.trim()
                if (trimmed.length >= 2) {
                    performSearch(trimmed)
                } else if (trimmed.isEmpty()) {
                    _uiState.value = SearchUiState.Idle
                }
            }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun retry() {
        val trimmed = _query.value.trim()
        if (trimmed.length >= 2) {
            performSearch(trimmed)
        }
    }

    private fun performSearch(searchTerm: String) {
        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            val result = repository.searchSmart(searchTerm)
            result.onSuccess { list ->
                if (list.isEmpty()) {
                    _uiState.value = SearchUiState.Empty
                } else {
                    _uiState.value = SearchUiState.Success(
                        query = searchTerm,
                        results = list,
                        total = list.size
                    )
                }
            }.onFailure { err ->
                _uiState.value = SearchUiState.Error(err.localizedMessage ?: "Erreur de connexion")
            }
        }
    }

    class Factory(private val repository: BibleRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SearchViewModel(repository) as T
        }
    }
}
