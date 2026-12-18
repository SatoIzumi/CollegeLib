package com.college.collegelib.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.college.collegelib.data.BookRepository
import com.college.collegelib.data.SavedBooksRepository
import com.college.collegelib.data.TextTranslator
import com.college.collegelib.di.ServiceLocator
import com.college.collegelib.domain.BookDetails
import com.college.collegelib.domain.SavedBook
import com.college.collegelib.ui.common.toUiError
import com.college.collegelib.ui.navigation.DetailsRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: BookRepository,
    private val savedRepository: SavedBooksRepository,
    private val translator: TextTranslator
) : ViewModel() {

    constructor(savedStateHandle: SavedStateHandle) : this(
        savedStateHandle = savedStateHandle,
        repository = ServiceLocator.repository,
        savedRepository = ServiceLocator.savedRepository,
        translator = ServiceLocator.translator
    )

    private val bookId = savedStateHandle.toRoute<DetailsRoute>().bookId

    private val _state = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val state: StateFlow<DetailsUiState> = _state.asStateFlow()

    private var originalDetails: BookDetails? = null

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
                onSuccess = { loaded ->
                    originalDetails = loaded.data
                    _state.value = DetailsUiState.Success(loaded.data, loaded.fetchedAt, loaded.isStale)
                    translateAndUpdate(loaded.data, loaded.fetchedAt, loaded.isStale)
                },
                onFailure = { _state.value = DetailsUiState.Error(it.toUiError()) }
            )
        }
    }

    private suspend fun translateAndUpdate(
        original: BookDetails,
        fetchedAt: Long,
        isStale: Boolean
    ) {
        val translatedTitle = translator.toRussian(original.title)
        val translatedDescription = original.description?.let { translator.toRussian(it) }
        val translatedSubjects = original.subjects.map { translator.toRussian(it) }

        val translatedDetails = original.copy(
            title = translatedTitle,
            description = translatedDescription,
            subjects = translatedSubjects
        )
        _state.value = DetailsUiState.Success(translatedDetails, fetchedAt, isStale)
    }

    fun toggleSaved(details: BookDetails) {
        val titleToSave = originalDetails?.title ?: details.title
        viewModelScope.launch {
            if (saved.value == null) {
                savedRepository.save(details.id, titleToSave, details.coverUrl)
            } else {
                savedRepository.remove(details.id)
            }
        }
    }

    fun saveNote(note: String) {
        viewModelScope.launch { savedRepository.updateNote(bookId, note.trim()) }
    }
}