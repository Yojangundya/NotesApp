package com.example.capacenotes.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.capacenotes.data.local.dao.CategoryDao
import com.example.capacenotes.data.local.dao.NoteDao
import com.example.capacenotes.data.local.entity.CategoryEntity
import com.example.capacenotes.data.local.entity.NoteEntity

@Database(
    entities = [NoteEntity::class, CategoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CapaceNotesDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        private const val DATABASE_NAME = "capace_notes.db"

        @Volatile
        private var INSTANCE: CapaceNotesDatabase? = null

        fun getInstance(context: Context): CapaceNotesDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): CapaceNotesDatabase {
            return Room.databaseBuilder(
                context,
                CapaceNotesDatabase::class.java,
                DATABASE_NAME
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        val now = System.currentTimeMillis()
                        val defaults = listOf(
                            Triple("Personal", "lavender", "person"),
                            Triple("Work", "sage", "work"),
                            Triple("Ideas", "amber", "lightbulb"),
                            Triple("Important", "rose", "star")
                        )
                        defaults.forEachIndexed { index, (name, colorKey, iconKey) ->
                            db.execSQL(
                                """
                                INSERT OR IGNORE INTO categories (name, colorKey, iconKey, sortOrder, createdAt)
                                VALUES (?, ?, ?, ?, ?)
                                """.trimIndent(),
                                arrayOf<Any>(name, colorKey, iconKey, index, now)
                            )
                        }
                    }
                })
                .build()
        }
    }
}
