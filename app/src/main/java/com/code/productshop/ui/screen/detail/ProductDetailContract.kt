package com.code.productshop.ui.screen.detail

import com.code.productshop.domain.model.Product

data class ProductDetailUiState(
    val isLoading: Boolean = true,
    val product: Product? = null,
    val errorMessage: String? = null,
)

sealed interface ProductDetailIntent {
    data object Retry : ProductDetailIntent
    data object EnquireClicked : ProductDetailIntent
    data object BackClicked : ProductDetailIntent
}

sealed interface ProductDetailEffect {
    data class NavigateToEnquiry(
        val productId: Int,
        val productTitle: String,
    ) : ProductDetailEffect
    data object NavigateBack : ProductDetailEffect
}
