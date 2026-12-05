package com.code.productshop.ui.screen.category

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.code.productshop.domain.repository.ProductRepository
import com.code.productshop.ui.navigation.CategoryRoute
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
class CategoryViewModel internal constructor(
    private val category: String,
    private val repository: ProductRepository,
) : ViewModel() {

    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        repository: ProductRepository,
    ) : this(
        category = savedStateHandle.toRoute<CategoryRoute>().category,
        repository = repository,
    )

    private val _state = MutableStateFlow(CategoryUiState(category = category))
    val state: StateFlow<CategoryUiState> = _state.asStateFlow()

    private val _effects = Channel<CategoryEffect>(Channel.BUFFERED)
    val effects: Flow<CategoryEffect> = _effects.receiveAsFlow()

    init {
        loadCategoryProducts()
    }

    fun onIntent(intent: CategoryIntent) {
        when (intent) {
            CategoryIntent.Retry -> loadCategoryProducts()
            is CategoryIntent.ProductClicked -> {
                _effects.trySend(CategoryEffect.NavigateToProduct(intent.productId))
            }
            CategoryIntent.BackClicked -> {
                _effects.trySend(CategoryEffect.NavigateBack)
            }
        }
    }

    private fun loadCategoryProducts() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getCategoryProducts(category).fold(
                onSuccess = { data ->
                    _state.update {
                        it.copy(
                            category = data.category,
                            isLoading = false,
                            topRated = data.topRated,
                            others = data.others,
                            errorMessage = null,
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Unable to load category products",
                        )
                    }
                },
            )
        }
    }
}
