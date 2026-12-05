package com.code.productshop.ui.screen.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.code.productshop.domain.repository.ProductRepository
import com.code.productshop.ui.navigation.ProductDetailRoute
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
class ProductDetailViewModel internal constructor(
    private val productId: Int,
    private val repository: ProductRepository,
) : ViewModel() {

    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        repository: ProductRepository,
    ) : this(
        productId = savedStateHandle.toRoute<ProductDetailRoute>().productId,
        repository = repository,
    )

    private val _state = MutableStateFlow(ProductDetailUiState())
    val state: StateFlow<ProductDetailUiState> = _state.asStateFlow()

    private val _effects = Channel<ProductDetailEffect>(Channel.BUFFERED)
    val effects: Flow<ProductDetailEffect> = _effects.receiveAsFlow()

    init {
        loadProduct()
    }

    fun onIntent(intent: ProductDetailIntent) {
        when (intent) {
            ProductDetailIntent.Retry -> loadProduct()
            ProductDetailIntent.EnquireClicked -> {
                val product = _state.value.product ?: return
                _effects.trySend(
                    ProductDetailEffect.NavigateToEnquiry(
                        productId = product.id,
                        productTitle = product.title,
                    ),
                )
            }
            ProductDetailIntent.BackClicked -> {
                _effects.trySend(ProductDetailEffect.NavigateBack)
            }
        }
    }

    private fun loadProduct() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getProduct(productId).fold(
                onSuccess = { product ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            product = product,
                            errorMessage = null,
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Unable to load product details",
                        )
                    }
                },
            )
        }
    }
}
