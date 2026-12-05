package com.code.productshop.data.repository

import com.code.productshop.data.mapper.toApiException
import com.code.productshop.data.mapper.toDomain
import com.code.productshop.data.mapper.toDto
import com.code.productshop.data.remote.CatalogApi
import com.code.productshop.domain.model.CategoryProducts
import com.code.productshop.domain.model.EnquiryRequest
import com.code.productshop.domain.model.EnquiryResponse
import com.code.productshop.domain.model.Product
import com.code.productshop.domain.repository.ProductRepository
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteProductRepository @Inject constructor(
    private val api: CatalogApi,
    private val json: Json,
) : ProductRepository {

    override suspend fun getFeaturedProducts(): Result<List<Product>> = safeCall {
        api.getFeaturedProducts().map { it.toDomain() }
    }

    override suspend fun getCategories(): Result<List<String>> = safeCall {
        api.getCategories()
    }

    override suspend fun getCategoryProducts(category: String): Result<CategoryProducts> = safeCall {
        api.getCategoryProducts(category).toDomain()
    }

    override suspend fun searchProducts(query: String): Result<List<Product>> = safeCall {
        api.searchProducts(query.trim()).map { it.toDomain() }
    }

    override suspend fun getProduct(id: Int): Result<Product> = safeCall {
        api.getProduct(id).toDomain()
    }

    override suspend fun submitEnquiry(request: EnquiryRequest): Result<EnquiryResponse> = safeCall {
        api.submitEnquiry(request.toDto()).toDomain()
    }

    private inline fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e.toApiException(json))
    }
}
