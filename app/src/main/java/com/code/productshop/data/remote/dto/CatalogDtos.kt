package com.code.productshop.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ProductDto(
    val id: Int,
    val title: String,
    val description: String,
    val price: Double,
    val category: String,
    val imageUrl: String,
    val rating: RatingDto,
)

@Serializable
data class RatingDto(
    val rate: Double,
    val count: Int,
)

@Serializable
data class CategoryProductsDto(
    val category: String,
    val topRated: List<ProductDto>,
    val others: List<ProductDto>,
)

@Serializable
data class EnquiryRequestDto(
    val productId: Int,
    val name: String,
    val email: String,
    val phone: String? = null,
    val message: String? = null,
)

@Serializable
data class EnquiryResponseDto(
    val message: String,
)

@Serializable
data class ApiErrorEnvelopeDto(
    val error: ApiErrorDto,
)

@Serializable
data class ApiErrorDto(
    val code: String,
    val message: String,
    val details: JsonElement? = null,
)

@Serializable
data class ValidationIssueDto(
    val field: String,
    val message: String,
)
