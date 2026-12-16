package com.college.collegelib.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.college.collegelib.data.BookRepository
import com.college.collegelib.di.ServiceLocator
import com.college.collegelib.ui.common.toUiError
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class SearchViewModel(
    private val repository: BookRepository = ServiceLocator.repository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _russianOnly = MutableStateFlow(Locale.getDefault().language == "ru")
    val russianOnly: StateFlow<Boolean> = _russianOnly.asStateFlow()

    private val _state = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun onRussianOnlyChange(value: Boolean) {
        _russianOnly.value = value
    }

    fun search() = runSearch(force = false)

    fun refresh() = runSearch(force = true)

    private fun runSearch(force: Boolean) {
        val text = _query.value.trim()
        if (text.isEmpty()) return
        searchJob?.cancel()
        _state.value = SearchUiState.Loading
        searchJob = viewModelScope.launch {
            repository.search(
                query = text,
                russianOnly = _russianOnly.value,
                lang = Locale.getDefault().language,
                forceRefresh = force
            ).fold(
                onSuccess = { loaded ->
                    _state.value =
                        if (loaded.data.isEmpty()) SearchUiState.Empty
                        else SearchUiState.Success(loaded.data, loaded.fetchedAt, loaded.isStale)
                },
                onFailure = { e -> _state.value = SearchUiState.Error(e.toUiError()) }
            )
        }
    }
}