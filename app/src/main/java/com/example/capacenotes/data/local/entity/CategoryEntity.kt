package com.example.capacenotes.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val colorKey: String,
    val iconKey: String,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
