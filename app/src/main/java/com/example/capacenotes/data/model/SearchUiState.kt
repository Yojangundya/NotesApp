package com.example.capacenotes.data.model

import com.example.capacenotes.data.local.entity.CategoryEntity
import com.example.capacenotes.data.local.entity.NoteEntity

data class SearchUiState(
    val query: String = "",
    val results: List<NoteEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
