package com.college.collegelib.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_books")
data class SavedBookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val coverUrl: String?,
    val note: String,
    val savedAt: Long
)