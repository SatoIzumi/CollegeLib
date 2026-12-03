package com.college.collegelib.domain

data class BookDetails(
    val id: String,
    val title: String,
    val description: String?,
    val subjects: List<String>,
    val coverUrl: String?,
    val firstPublishDate: String?
)