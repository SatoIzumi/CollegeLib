package com.college.collegelib.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_search")
data class CachedSearchEntity(
    @PrimaryKey val queryKey: String,
    val booksJson: String,
    val fetchedAt: Long
)

@Entity(tableName = "cached_details")
data class CachedDetailsEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String?,
    val subjectsJson: String,
    val coverUrl: String?,
    val firstPublishDate: String?,
    val fetchedAt: Long
)