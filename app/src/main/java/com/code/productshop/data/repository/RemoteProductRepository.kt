package com.code.productshop.data.repository

import com.code.productshop.data.mapper.toDomain
import com.code.productshop.data.mapper.toDto
import com.code.productshop.data.remote.CatalogApi
import com.code.productshop.data.remote.SafeApiCall
import com.code.productshop.domain.model.CategoryProducts
import com.code.productshop.domain.model.EnquiryRequest
import com.code.productshop.domain.model.EnquiryResponse
import com.code.productshop.domain.model.Product
import com.code.productshop.domain.repository.ProductRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteProductRepository @Inject constructor(
    private val api: CatalogApi,
    private val safeApiCall: SafeApiCall,
) : ProductRepository {

    override suspend fun getFeaturedProducts(): Result<List<Product>> = safeApiCall {
        api.getFeaturedProducts().map { it.toDomain() }
    }

    override suspend fun getCategories(): Result<List<String>> = safeApiCall {
        api.getCategories()
    }

    override suspend fun getCategoryProducts(category: String): Result<CategoryProducts> = safeApiCall {
        api.getCategoryProducts(category).toDomain()
    }

    override suspend fun searchProducts(query: String): Result<List<Product>> = safeApiCall {
        api.searchProducts(query.trim()).map { it.toDomain() }
    }

    override suspend fun getProduct(id: Int): Result<Product> = safeApiCall {
        api.getProduct(id).toDomain()
    }

    override suspend fun submitEnquiry(request: EnquiryRequest): Result<EnquiryResponse> = safeApiCall {
        api.submitEnquiry(request.toDto()).toDomain()
    }
}
