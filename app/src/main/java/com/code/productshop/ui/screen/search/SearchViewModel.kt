package com.code.productshop.ui.screen.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.code.productshop.domain.repository.ProductRepository
import com.code.productshop.ui.navigation.SearchRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel internal constructor(
    initialQuery: String,
    private val repository: ProductRepository,
) : ViewModel() {

    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        repository: ProductRepository,
    ) : this(
        initialQuery = savedStateHandle.toRoute<SearchRoute>().initialQuery,
        repository = repository,
    )

    private val _state = MutableStateFlow(SearchUiState(query = initialQuery))
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private val _effects = Channel<SearchEffect>(Channel.BUFFERED)
    val effects: Flow<SearchEffect> = _effects.receiveAsFlow()

    private var searchJob: Job? = null

    init {
        if (initialQuery.isNotBlank()) {
            performSearch(initialQuery.trim())
        }
    }

    fun onIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.QueryChanged -> {
                _state.update { it.copy(query = intent.query, validationError = null) }
            }
            SearchIntent.ClearQuery -> {
                searchJob?.cancel()
                _state.update {
                    SearchUiState()
                }
            }
            SearchIntent.SearchSubmitted -> {
                val trimmed = _state.value.query.trim()
                if (trimmed.isEmpty()) {
                    _state.update { it.copy(validationError = "Enter a search term") }
                } else {
                    performSearch(trimmed)
                }
            }
            SearchIntent.Retry -> {
                val target = _state.value.submittedQuery.ifBlank { _state.value.query.trim() }
                if (target.isNotEmpty()) {
                    performSearch(target)
                }
            }
            is SearchIntent.ProductClicked -> {
                _effects.trySend(SearchEffect.NavigateToProduct(intent.productId))
            }
            SearchIntent.BackClicked -> {
                _effects.trySend(SearchEffect.NavigateBack)
            }
        }
    }

    private fun performSearch(term: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    submittedQuery = term,
                    validationError = null,
                    errorMessage = null,
                )
            }
            repository.searchProducts(term).fold(
                onSuccess = { products ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            hasSearched = true,
                            results = products,
                            errorMessage = null,
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            hasSearched = true,
                            errorMessage = error.message ?: "Unable to search products",
                        )
                    }
                },
            )
        }
    }
}
