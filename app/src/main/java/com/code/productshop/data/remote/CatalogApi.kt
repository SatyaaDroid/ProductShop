package com.code.productshop.data.remote

import com.code.productshop.data.remote.dto.CategoryProductsDto
import com.code.productshop.data.remote.dto.EnquiryRequestDto
import com.code.productshop.data.remote.dto.EnquiryResponseDto
import com.code.productshop.data.remote.dto.ProductDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit contract for our backend API.
 * All product and enquiry traffic flows through our backend — never directly to third-party APIs.
 */
interface CatalogApi {

    @GET("api/products/featured")
    suspend fun getFeaturedProducts(): List<ProductDto>

    @GET("api/categories")
    suspend fun getCategories(): List<String>

    @GET("api/categories/{category}/products")
    suspend fun getCategoryProducts(
        @Path("category") category: String,
    ): CategoryProductsDto

    @GET("api/products/search")
    suspend fun searchProducts(
        @Query("q") query: String,
    ): List<ProductDto>

    @GET("api/products/{id}")
    suspend fun getProduct(
        @Path("id") id: Int,
    ): ProductDto

    @POST("api/enquiries")
    suspend fun submitEnquiry(
        @Body body: EnquiryRequestDto,
    ): EnquiryResponseDto
}
