package com.example.capacenotes.ui.screens.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.capacenotes.data.model.SearchUiState
import com.example.capacenotes.data.repository.NotesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NotesRepository(application)
    private val _query = MutableStateFlow("")
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val resultsFlow = _query
                .debounce(150.milliseconds)
                .flatMapLatest { q -> repository.searchNotes(q) }

            combine(
                resultsFlow,
                repository.observeCategories(),
                _query
            ) { results, categories, query ->
                Triple(results, categories, query)
            }
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Search failed."
                        )
                    }
                }
                .collect { (results, categories, query) ->
                    _uiState.update {
                        it.copy(
                            query = query,
                            results = results,
                            categories = categories,
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        _uiState.update { it.copy(query = newQuery) }
    }

    fun clearQuery() {
        onQueryChange("")
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
