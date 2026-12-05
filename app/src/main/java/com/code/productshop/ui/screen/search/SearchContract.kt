package com.code.productshop.ui.screen.search

import com.code.productshop.domain.model.Product

data class SearchUiState(
    val query: String = "",
    val submittedQuery: String = "",
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val results: List<Product> = emptyList(),
    val validationError: String? = null,
    val errorMessage: String? = null,
)

sealed interface SearchIntent {
    data class QueryChanged(val query: String) : SearchIntent
    data object ClearQuery : SearchIntent
    data object SearchSubmitted : SearchIntent
    data object Retry : SearchIntent
    data class ProductClicked(val productId: Int) : SearchIntent
    data object BackClicked : SearchIntent
}

sealed interface SearchEffect {
    data class NavigateToProduct(val productId: Int) : SearchEffect
    data object NavigateBack : SearchEffect
}
