package com.code.productshop.domain.repository

import com.code.productshop.domain.model.CategoryProducts
import com.code.productshop.domain.model.EnquiryRequest
import com.code.productshop.domain.model.EnquiryResponse
import com.code.productshop.domain.model.Product

interface ProductRepository {
    suspend fun getFeaturedProducts(): Result<List<Product>>
    suspend fun getCategories(): Result<List<String>>
    suspend fun getCategoryProducts(category: String): Result<CategoryProducts>
    suspend fun searchProducts(query: String): Result<List<Product>>
    suspend fun getProduct(id: Int): Result<Product>
    suspend fun submitEnquiry(request: EnquiryRequest): Result<EnquiryResponse>
}
