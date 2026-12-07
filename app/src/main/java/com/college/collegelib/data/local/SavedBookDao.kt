package com.college.collegelib.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedBookDao {
    @Query(
        "SELECT * FROM saved_books " +
                "WHERE title LIKE '%' || :query || '%' OR note LIKE '%' || :query || '%' " +
                "ORDER BY savedAt DESC"
    )
    fun observeAll(query: String): Flow<List<SavedBookEntity>>

    @Query("SELECT * FROM saved_books WHERE id = :id")
    fun observe(id: String): Flow<SavedBookEntity?>

    @Upsert
    suspend fun upsert(entity: SavedBookEntity)

    @Query("UPDATE saved_books SET note = :note WHERE id = :id")
    suspend fun updateNote(id: String, note: String)

    @Query("DELETE FROM saved_books WHERE id = :id")
    suspend fun delete(id: String)
}