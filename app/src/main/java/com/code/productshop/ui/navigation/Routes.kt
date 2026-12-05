package com.code.productshop.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data class CategoryRoute(val category: String)

@Serializable
data class SearchRoute(val initialQuery: String = "")

@Serializable
data class ProductDetailRoute(val productId: Int)

@Serializable
data class EnquiryRoute(
    val productId: Int,
    val productTitle: String,
)
