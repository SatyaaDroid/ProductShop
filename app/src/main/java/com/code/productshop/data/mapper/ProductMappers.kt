package com.code.productshop.data.mapper

import com.code.productshop.data.remote.dto.CategoryProductsDto
import com.code.productshop.data.remote.dto.EnquiryRequestDto
import com.code.productshop.data.remote.dto.EnquiryResponseDto
import com.code.productshop.data.remote.dto.ProductDto
import com.code.productshop.data.remote.dto.RatingDto
import com.code.productshop.domain.model.CategoryProducts
import com.code.productshop.domain.model.EnquiryRequest
import com.code.productshop.domain.model.EnquiryResponse
import com.code.productshop.domain.model.Product
import com.code.productshop.domain.model.Rating

fun ProductDto.toDomain(): Product = Product(
    id = id,
    title = title,
    description = description,
    price = price,
    category = category,
    imageUrl = imageUrl,
    rating = rating.toDomain(),
)

fun RatingDto.toDomain(): Rating = Rating(
    rate = rate,
    count = count,
)

fun CategoryProductsDto.toDomain(): CategoryProducts = CategoryProducts(
    category = category,
    topRated = topRated.map { it.toDomain() },
    others = others.map { it.toDomain() },
)

fun EnquiryRequest.toDto(): EnquiryRequestDto = EnquiryRequestDto(
    productId = productId,
    name = name.trim(),
    email = email.trim(),
    phone = phone?.trim()?.takeIf { it.isNotEmpty() },
    message = message?.trim()?.takeIf { it.isNotEmpty() },
)

fun EnquiryResponseDto.toDomain(): EnquiryResponse = EnquiryResponse(
    message = message,
)
