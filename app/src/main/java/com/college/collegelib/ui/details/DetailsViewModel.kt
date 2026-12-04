package com.college.collegelib.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.college.collegelib.ui.navigation.DetailsRoute
import com.college.collegelib.ui.search.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.college.collegelib.di.ServiceLocator

class DetailsViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val repository = ServiceLocator.repository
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
                onSuccess = {
                    _state.value = DetailsUiState.Success(it.data, it.fetchedAt, it.isStale)
                },
                onFailure = { _state.value = DetailsUiState.Error(it.toUserMessage()) }
            )
        }
    }
}