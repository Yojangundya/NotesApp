package com.example.capacenotes.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.capacenotes.data.local.CapaceNotesDatabase
import com.example.capacenotes.data.local.dao.CategoryWithCount
import com.example.capacenotes.data.local.entity.CategoryEntity
import com.example.capacenotes.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

class NotesRepository(
    private val database: CapaceNotesDatabase
) {
    constructor(context: Context) : this(CapaceNotesDatabase.getInstance(context))

    private val noteDao = database.noteDao()
    private val categoryDao = database.categoryDao()

    fun observeNotes(selectedCategory: String): Flow<List<NoteEntity>> {
        return if (selectedCategory == ALL_CATEGORY) {
            noteDao.observeAllNotes()
        } else {
            noteDao.observeNotesByCategory(selectedCategory)
        }
    }

    fun searchNotes(query: String): Flow<List<NoteEntity>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) {
            noteDao.observeAllNotes()
        } else {
            noteDao.searchNotes(escapeLikeQuery(trimmed))
        }
    }

    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeCategories()

    fun observeCategoriesWithCount(): Flow<List<CategoryWithCount>> =
        categoryDao.observeCategoriesWithCount()

    suspend fun getNoteById(id: Long): NoteEntity? = noteDao.getNoteById(id)

    suspend fun saveNote(
        existingId: Long?,
        title: String,
        content: String,
        category: String
    ): Long {
        val now = System.currentTimeMillis()
        val cleanTitle = title.trim()
        val cleanContent = content.trimEnd()
        val cleanCategory = category.trim().ifEmpty { DEFAULT_CATEGORY }

        if (existingId != null && existingId > 0L) {
            val existing = noteDao.getNoteById(existingId)
            if (existing != null) {
                val updated = existing.copy(
                    title = cleanTitle,
                    content = cleanContent,
                    category = cleanCategory,
                    updatedAt = now
                )
                noteDao.updateNote(updated)
                return existing.id
            }
        }

        val newNote = NoteEntity(
            title = cleanTitle,
            content = cleanContent,
            category = cleanCategory,
            createdAt = now,
            updatedAt = now
        )
        return noteDao.insertNote(newNote)
    }

    suspend fun deleteNote(note: NoteEntity) {
        noteDao.deleteNote(note)
    }

    suspend fun deleteNoteById(id: Long) {
        noteDao.deleteNoteById(id)
    }

    suspend fun addCategory(name: String, colorKey: String): Result<Long> {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Category name cannot be empty."))
        }
        if (cleanName.equals(ALL_CATEGORY, ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("'All' is reserved for viewing all notes."))
        }
        if (categoryDao.getCategoryByName(cleanName) != null) {
            return Result.failure(IllegalArgumentException("Category \"$cleanName\" already exists."))
        }

        val nextOrder = categoryDao.getMaxSortOrder() + 1
        val id = categoryDao.insertCategory(
            CategoryEntity(
                name = cleanName,
                colorKey = colorKey,
                iconKey = "label",
                sortOrder = nextOrder
            )
        )
        return Result.success(id)
    }

    suspend fun updateCategory(
        category: CategoryEntity,
        newName: String,
        newColorKey: String
    ): Result<Unit> {
        val cleanName = newName.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Category name cannot be empty."))
        }
        if (cleanName.equals(ALL_CATEGORY, ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("'All' is reserved for viewing all notes."))
        }
        val duplicate = categoryDao.getCategoryByName(cleanName)
        if (duplicate != null && duplicate.id != category.id) {
            return Result.failure(IllegalArgumentException("Category \"$cleanName\" already exists."))
        }

        database.withTransaction {
            val updated = category.copy(
                name = cleanName,
                colorKey = newColorKey
            )
            categoryDao.updateCategory(updated)
            if (category.name != cleanName) {
                noteDao.updateCategoryNameForNotes(
                    oldCategory = category.name,
                    newCategory = cleanName
                )
            }
        }
        return Result.success(Unit)
    }

    suspend fun deleteCategory(category: CategoryEntity): Result<Unit> {
        categoryDao.deleteCategory(category)
        return Result.success(Unit)
    }

    private fun escapeLikeQuery(input: String): String =
        input
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")

    companion object {
        const val ALL_CATEGORY = "All"
        const val DEFAULT_CATEGORY = "Personal"
    }
}
