package com.college.collegelib.data

import com.college.collegelib.data.remote.dto.BookDocDto
import com.college.collegelib.domain.Book

fun BookDocDto.toBook(): Book? {
    val id = key?.removePrefix("/works/") ?: return null
    val title = title ?: return null
    return Book(
        id = id,
        title = title,
        authors = authorNames ?: emptyList(),
        firstPublishYear = firstPublishYear,
        coverUrl = coverId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
    )
}