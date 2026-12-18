package com.college.collegelib.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.college.collegelib.data.BookRepository
import com.college.collegelib.data.TextTranslator
import com.college.collegelib.di.ServiceLocator
import com.college.collegelib.domain.Book
import com.college.collegelib.ui.common.toUiError
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: BookRepository,
    private val translator: TextTranslator
) : ViewModel() {

    constructor() : this(
        repository = ServiceLocator.repository,
        translator = ServiceLocator.translator
    )

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _state = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(value: String) {
        _query.value = value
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
                lang = "ru",
                forceRefresh = force
            ).fold(
                onSuccess = { loaded ->
                    if (loaded.data.isEmpty()) {
                        _state.value = SearchUiState.Empty
                    } else {
                        _state.value = SearchUiState.Success(
                            books = loaded.data,
                            fetchedAt = loaded.fetchedAt,
                            isStale = loaded.isStale,
                            translatedTitles = emptyMap()
                        )
                        translateTitles(loaded.data, loaded.fetchedAt, loaded.isStale)
                    }
                },
                onFailure = { e -> _state.value = SearchUiState.Error(e.toUiError()) }
            )
        }
    }

    private suspend fun translateTitles(
        books: List<Book>,
        fetchedAt: Long,
        isStale: Boolean
    ) {
        val map = mutableMapOf<String, String>()
        for (book in books) {
            val translated = translator.toRussian(book.title)
            map[book.id] = translated
        }
        _state.value = SearchUiState.Success(
            books = books,
            fetchedAt = fetchedAt,
            isStale = isStale,
            translatedTitles = map
        )
    }
}