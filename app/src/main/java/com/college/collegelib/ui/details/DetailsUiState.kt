package com.college.collegelib.ui.details

import com.college.collegelib.domain.BookDetails

sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data class Success(val details: BookDetails) : DetailsUiState
    data class Error(val message: String) : DetailsUiState
}