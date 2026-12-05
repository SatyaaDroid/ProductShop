package com.code.productshop.data.repository

import com.code.productshop.data.remote.CatalogApi
import com.code.productshop.data.remote.SafeApiCall
import com.code.productshop.data.remote.dto.EnquiryResponseDto
import com.code.productshop.data.remote.dto.ProductDto
import com.code.productshop.data.remote.dto.RatingDto
import com.code.productshop.domain.model.ApiException
import com.code.productshop.domain.model.EnquiryRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class RemoteProductRepositoryTest {

    private val api: CatalogApi = mockk()
    private val safeApiCall = SafeApiCall(Json { ignoreUnknownKeys = true })
    private val repository = RemoteProductRepository(api, safeApiCall)

    @Test
    fun `getFeaturedProducts returns mapped domain products on success`() = runTest {
        coEvery { api.getFeaturedProducts() } returns listOf(
            ProductDto(1, "Jacket", "Warm", 55.0, "men's clothing", "https://img/1", RatingDto(4.7, 99)),
        )

        val result = repository.getFeaturedProducts()

        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrThrow().size)
        assertEquals("Jacket", result.getOrThrow().first().title)
    }

    @Test
    fun `searchProducts trims query before calling backend`() = runTest {
        coEvery { api.searchProducts("shirt") } returns emptyList()

        val result = repository.searchProducts("  shirt  ")

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { api.searchProducts("shirt") }
    }

    @Test
    fun `submitEnquiry returns confirmation message`() = runTest {
        coEvery { api.submitEnquiry(any()) } returns EnquiryResponseDto("Thank you! Our sales team will be in touch soon.")

        val result = repository.submitEnquiry(
            EnquiryRequest(productId = 1, name = "Jane", email = "jane@example.com"),
        )

        assertTrue(result.isSuccess)
        assertEquals("Thank you! Our sales team will be in touch soon.", result.getOrThrow().message)
    }

    @Test
    fun `network failure returns ApiException inside Result failure`() = runTest {
        coEvery { api.getCategories() } throws IOException("timeout")

        val result = repository.getCategories()

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull() as ApiException
        assertEquals("NETWORK_ERROR", exception.code)
    }

    @Test(expected = CancellationException::class)
    fun `CancellationException is rethrown rather than swallowed`() = runTest {
        coEvery { api.getFeaturedProducts() } throws CancellationException("cancelled")

        repository.getFeaturedProducts()
    }
}
