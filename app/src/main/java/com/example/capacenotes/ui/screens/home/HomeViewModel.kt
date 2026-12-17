package com.example.capacenotes.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.capacenotes.data.local.entity.CategoryEntity
import com.example.capacenotes.data.local.entity.NoteEntity
import com.example.capacenotes.data.repository.NotesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val notes: List<NoteEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val selectedCategory: String = NotesRepository.ALL_CATEGORY,
    val notePendingDeletion: NoteEntity? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NotesRepository(application)
    private val _selectedCategory = MutableStateFlow(NotesRepository.ALL_CATEGORY)
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val notesFlow = _selectedCategory.flatMapLatest { category ->
                repository.observeNotes(category)
            }
            combine(
                notesFlow,
                repository.observeCategories(),
                _selectedCategory
            ) { notes, categories, selected ->
                val activeSelected = if (
                    selected != NotesRepository.ALL_CATEGORY &&
                    categories.isNotEmpty() &&
                    categories.none { it.name.equals(selected, ignoreCase = true) }
                ) {
                    NotesRepository.ALL_CATEGORY
                } else {
                    selected
                }
                if (activeSelected != selected) {
                    _selectedCategory.value = activeSelected
                }
                Triple(notes, categories, activeSelected)
            }
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Failed to load notes."
                        )
                    }
                }
                .collect { (notes, categories, selected) ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            notes = notes,
                            categories = categories,
                            selectedCategory = selected
                        )
                    }
                }
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun requestDeleteNote(note: NoteEntity) {
        _uiState.update { it.copy(notePendingDeletion = note) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(notePendingDeletion = null) }
    }

    fun confirmDeleteNote() {
        val target = _uiState.value.notePendingDeletion ?: return
        viewModelScope.launch {
            runCatching {
                repository.deleteNote(target)
            }.onSuccess {
                _uiState.update { it.copy(notePendingDeletion = null) }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        notePendingDeletion = null,
                        errorMessage = throwable.message ?: "Could not delete note."
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
