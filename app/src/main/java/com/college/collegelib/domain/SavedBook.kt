package com.college.collegelib.domain

data class SavedBook(
    val id: String,
    val title: String,
    val coverUrl: String?,
    val note: String,
    val savedAt: Long
)