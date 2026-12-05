package com.code.productshop.ui.screen.home

import com.code.productshop.domain.model.Product

data class HomeUiState(
    val isLoading: Boolean = true,
    val featuredProducts: List<Product> = emptyList(),
    val categories: List<String> = emptyList(),
    val searchQuery: String = "",
    val searchError: String? = null,
    val errorMessage: String? = null,
)

sealed interface HomeIntent {
    data object Retry : HomeIntent
    data class SearchQueryChanged(val query: String) : HomeIntent
    data object ClearSearchQuery : HomeIntent
    data object SearchSubmitted : HomeIntent
    data class CategoryClicked(val category: String) : HomeIntent
    data class ProductClicked(val productId: Int) : HomeIntent
}

sealed interface HomeEffect {
    data class NavigateToCategory(val category: String) : HomeEffect
    data class NavigateToSearch(val query: String) : HomeEffect
    data class NavigateToProduct(val productId: Int) : HomeEffect
}
