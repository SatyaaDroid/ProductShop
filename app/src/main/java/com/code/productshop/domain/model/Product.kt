package com.code.productshop.domain.model

data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val price: Double,
    val category: String,
    val imageUrl: String,
    val rating: Rating,
)

data class Rating(
    val rate: Double,
    val count: Int,
)

data class CategoryProducts(
    val category: String,
    val topRated: List<Product>,
    val others: List<Product>,
)
