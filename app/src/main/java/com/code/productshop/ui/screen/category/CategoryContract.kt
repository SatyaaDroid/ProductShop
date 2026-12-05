package com.code.productshop.ui.screen.category

import com.code.productshop.domain.model.Product

data class CategoryUiState(
    val category: String = "",
    val isLoading: Boolean = true,
    val topRated: List<Product> = emptyList(),
    val others: List<Product> = emptyList(),
    val errorMessage: String? = null,
)

sealed interface CategoryIntent {
    data object Retry : CategoryIntent
    data class ProductClicked(val productId: Int) : CategoryIntent
    data object BackClicked : CategoryIntent
}

sealed interface CategoryEffect {
    data class NavigateToProduct(val productId: Int) : CategoryEffect
    data object NavigateBack : CategoryEffect
}
