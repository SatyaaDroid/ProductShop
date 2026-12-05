package com.code.productshop.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code.productshop.domain.usecase.GetHomeCatalogUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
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
class HomeViewModel @Inject constructor(
    private val getHomeCatalog: GetHomeCatalogUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects: Flow<HomeEffect> = _effects.receiveAsFlow()

    init {
        loadHome()
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.Retry -> loadHome()
            is HomeIntent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = intent.query, searchError = null) }
            }
            HomeIntent.ClearSearchQuery -> {
                _state.update { it.copy(searchQuery = "", searchError = null) }
            }
            HomeIntent.SearchSubmitted -> {
                val query = _state.value.searchQuery.trim()
                if (query.isEmpty()) {
                    _state.update { it.copy(searchError = "Enter a search term") }
                } else {
                    _state.update { it.copy(searchError = null) }
                    _effects.trySend(HomeEffect.NavigateToSearch(query))
                }
            }
            is HomeIntent.CategoryClicked -> {
                _effects.trySend(HomeEffect.NavigateToCategory(intent.category))
            }
            is HomeIntent.ProductClicked -> {
                _effects.trySend(HomeEffect.NavigateToProduct(intent.productId))
            }
        }
    }

    private fun loadHome() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            getHomeCatalog().fold(
                onSuccess = { catalog ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            featuredProducts = catalog.featuredProducts,
                            categories = catalog.categories,
                            errorMessage = null,
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Unable to load products",
                        )
                    }
                },
            )
        }
    }
}
