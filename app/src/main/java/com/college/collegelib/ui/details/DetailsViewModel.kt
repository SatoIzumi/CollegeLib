package com.college.collegelib.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.college.collegelib.data.BookRepository
import com.college.collegelib.data.remote.ApiProvider
import com.college.collegelib.ui.navigation.DetailsRoute
import com.college.collegelib.ui.search.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailsViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val repository = BookRepository(ApiProvider.openLibraryApi)
    private val bookId = savedStateHandle.toRoute<DetailsRoute>().bookId

    private val _state = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val state: StateFlow<DetailsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = DetailsUiState.Loading
        viewModelScope.launch {
            repository.getDetails(bookId).fold(
                onSuccess = { _state.value = DetailsUiState.Success(it) },
                onFailure = { _state.value = DetailsUiState.Error(it.toUserMessage()) }
            )
        }
    }
}