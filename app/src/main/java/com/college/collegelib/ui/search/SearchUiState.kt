package com.college.collegelib.ui.search

import com.college.collegelib.domain.Book

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data object Empty : SearchUiState
    data class Success(
        val books: List<Book>,
        val fetchedAt: Long,
        val isStale: Boolean,
        val translatedTitles: Map<String, String> = emptyMap()
    ) : SearchUiState
    data class Error(val error: com.college.collegelib.ui.common.UiError) : SearchUiState
}