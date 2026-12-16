package com.college.collegelib.ui.details

import com.college.collegelib.domain.BookDetails

sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data class Success(val details: BookDetails, val fetchedAt: Long, val isStale: Boolean) : DetailsUiState
    data class Error(val error: com.college.collegelib.ui.common.UiError) : DetailsUiState
}