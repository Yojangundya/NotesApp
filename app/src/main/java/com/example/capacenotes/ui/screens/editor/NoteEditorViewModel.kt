package com.example.capacenotes.ui.screens.editor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.capacenotes.data.local.entity.CategoryEntity
import com.example.capacenotes.data.repository.NotesRepository
import com.example.capacenotes.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NoteEditorUiState(
    val noteId: Long? = null,
    val title: String = "",
    val content: String = "",
    val selectedCategory: String = NotesRepository.DEFAULT_CATEGORY,
    val categories: List<CategoryEntity> = emptyList(),
    val updatedAt: Long? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val errorMessage: String? = null,
    val navigateBack: Boolean = false
)

class NoteEditorViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = NotesRepository(application)
    private val noteId: Long? = savedStateHandle
        .get<Long>(Routes.EDITOR_ARG_NOTE_ID)
        ?.takeIf { it > 0L }

    private val _uiState = MutableStateFlow(NoteEditorUiState(noteId = noteId))
    val uiState: StateFlow<NoteEditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeCategories()
                .catch { throwable ->
                    _uiState.update {
                        it.copy(errorMessage = throwable.message ?: "Could not load categories.")
                    }
                }
                .collect { categories ->
                    _uiState.update { state ->
                        val fallbackCategory = categories.firstOrNull()?.name ?: NotesRepository.DEFAULT_CATEGORY
                        val validSelection = if (
                            state.noteId == null &&
                            categories.isNotEmpty() &&
                            categories.none { it.name.equals(state.selectedCategory, ignoreCase = true) }
                        ) {
                            fallbackCategory
                        } else {
                            state.selectedCategory
                        }
                        state.copy(
                            categories = categories,
                            selectedCategory = validSelection
                        )
                    }
                }
        }

        viewModelScope.launch {
            if (noteId != null) {
                runCatching { repository.getNoteById(noteId) }
                    .onSuccess { note ->
                        if (note != null) {
                            _uiState.update {
                                it.copy(
                                    title = note.title,
                                    content = note.content,
                                    selectedCategory = note.category,
                                    updatedAt = note.updatedAt,
                                    isLoading = false
                                )
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = "Note not found."
                                )
                            }
                        }
                    }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = throwable.message ?: "Failed to load note."
                            )
                        }
                    }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value) }
    }

    fun onContentChange(value: String) {
        _uiState.update { it.copy(content = value) }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun saveNote() {
        val current = _uiState.value
        if (current.isSaving) return

        if (current.title.isBlank() && current.content.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Cannot save an empty note. Enter a title or content.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            runCatching {
                repository.saveNote(
                    existingId = current.noteId,
                    title = current.title,
                    content = current.content,
                    category = current.selectedCategory
                )
            }.onSuccess { savedId ->
                _uiState.update {
                    it.copy(
                        noteId = savedId,
                        isSaving = false,
                        updatedAt = System.currentTimeMillis(),
                        navigateBack = true
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = throwable.message ?: "Failed to save note."
                    )
                }
            }
        }
    }

    fun requestDelete() {
        if (_uiState.value.noteId != null) {
            _uiState.update { it.copy(showDeleteDialog = true) }
        }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }

    fun confirmDelete() {
        val id = _uiState.value.noteId ?: return
        viewModelScope.launch {
            runCatching {
                repository.deleteNoteById(id)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        showDeleteDialog = false,
                        navigateBack = true
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        showDeleteDialog = false,
                        errorMessage = throwable.message ?: "Failed to delete note."
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigateBack = false) }
    }
}
