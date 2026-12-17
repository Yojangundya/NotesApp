package com.example.capacenotes.ui.screens.categories

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.capacenotes.data.local.dao.CategoryWithCount
import com.example.capacenotes.data.local.entity.CategoryEntity
import com.example.capacenotes.data.repository.NotesRepository
import com.example.capacenotes.ui.util.CategoryVisuals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryUiState(
    val categories: List<CategoryWithCount> = emptyList(),
    val isLoading: Boolean = true,
    val isAddFormVisible: Boolean = false,
    val newCategoryName: String = "",
    val newCategoryColorKey: String = "sky",
    val editingCategory: CategoryEntity? = null,
    val editCategoryName: String = "",
    val editCategoryColorKey: String = "lavender",
    val deletingCategory: CategoryWithCount? = null,
    val errorMessage: String? = null
)

class CategoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NotesRepository(application)
    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeCategoriesWithCount()
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Failed to load categories."
                        )
                    }
                }
                .collect { items ->
                    _uiState.update { state ->
                        state.copy(
                            categories = items,
                            isLoading = false,
                            newCategoryColorKey = if (state.isAddFormVisible) {
                                state.newCategoryColorKey
                            } else {
                                CategoryVisuals.nextColorKey(items.map { it.category.colorKey })
                            }
                        )
                    }
                }
        }
    }

    fun toggleAddForm() {
        _uiState.update { state ->
            val nextVisible = !state.isAddFormVisible
            state.copy(
                isAddFormVisible = nextVisible,
                newCategoryName = if (nextVisible) "" else state.newCategoryName,
                newCategoryColorKey = CategoryVisuals.nextColorKey(
                    state.categories.map { it.category.colorKey }
                )
            )
        }
    }

    fun onNewCategoryNameChange(value: String) {
        _uiState.update { it.copy(newCategoryName = value) }
    }

    fun onNewCategoryColorChange(colorKey: String) {
        _uiState.update { it.copy(newCategoryColorKey = colorKey) }
    }

    fun createCategory() {
        val current = _uiState.value
        viewModelScope.launch {
            repository.addCategory(
                name = current.newCategoryName,
                colorKey = current.newCategoryColorKey
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isAddFormVisible = false,
                        newCategoryName = ""
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(errorMessage = throwable.message ?: "Could not create category.")
                }
            }
        }
    }

    fun startEditing(category: CategoryEntity) {
        _uiState.update {
            it.copy(
                editingCategory = category,
                editCategoryName = category.name,
                editCategoryColorKey = category.colorKey
            )
        }
    }

    fun onEditCategoryNameChange(value: String) {
        _uiState.update { it.copy(editCategoryName = value) }
    }

    fun onEditCategoryColorChange(colorKey: String) {
        _uiState.update { it.copy(editCategoryColorKey = colorKey) }
    }

    fun dismissEditDialog() {
        _uiState.update {
            it.copy(
                editingCategory = null,
                editCategoryName = ""
            )
        }
    }

    fun saveCategoryEdit() {
        val current = _uiState.value
        val target = current.editingCategory ?: return
        viewModelScope.launch {
            repository.updateCategory(
                category = target,
                newName = current.editCategoryName,
                newColorKey = current.editCategoryColorKey
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        editingCategory = null,
                        editCategoryName = ""
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(errorMessage = throwable.message ?: "Could not update category.")
                }
            }
        }
    }

    fun requestDeleteCategory(item: CategoryWithCount) {
        _uiState.update { it.copy(deletingCategory = item) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(deletingCategory = null) }
    }

    fun confirmDeleteCategory() {
        val target = _uiState.value.deletingCategory ?: return
        viewModelScope.launch {
            repository.deleteCategory(target.category)
                .onSuccess {
                    _uiState.update { it.copy(deletingCategory = null) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            deletingCategory = null,
                            errorMessage = throwable.message ?: "Could not delete category."
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
