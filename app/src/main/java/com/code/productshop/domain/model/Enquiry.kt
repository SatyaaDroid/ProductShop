package com.code.productshop.domain.model

data class EnquiryRequest(
    val productId: Int,
    val name: String,
    val email: String,
    val phone: String? = null,
    val message: String? = null,
)

data class EnquiryResponse(
    val message: String,
)
