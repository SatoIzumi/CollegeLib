package com.college.collegelib.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.college.collegelib.di.ServiceLocator
import com.college.collegelib.domain.BookDetails
import com.college.collegelib.domain.SavedBook
import com.college.collegelib.ui.navigation.DetailsRoute
import com.college.collegelib.ui.search.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailsViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val repository = ServiceLocator.repository
    private val savedRepository = ServiceLocator.savedRepository
    private val bookId = savedStateHandle.toRoute<DetailsRoute>().bookId

    private val _state = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val state: StateFlow<DetailsUiState> = _state.asStateFlow()

    val saved: StateFlow<SavedBook?> = savedRepository.observe(bookId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        load()
    }

    fun load() = fetch(force = false)

    fun refresh() = fetch(force = true)

    private fun fetch(force: Boolean) {
        _state.value = DetailsUiState.Loading
        viewModelScope.launch {
            repository.getDetails(bookId, force).fold(
                onSuccess = {
                    _state.value = DetailsUiState.Success(it.data, it.fetchedAt, it.isStale)
                },
                onFailure = { _state.value = DetailsUiState.Error(it.toUserMessage()) }
            )
        }
    }

    fun toggleSaved(details: BookDetails) {
        viewModelScope.launch {
            if (saved.value == null) {
                savedRepository.save(details.id, details.title, details.coverUrl)
            } else {
                savedRepository.remove(details.id)
            }
        }
    }

    fun saveNote(note: String) {
        viewModelScope.launch { savedRepository.updateNote(bookId, note.trim()) }
    }
}