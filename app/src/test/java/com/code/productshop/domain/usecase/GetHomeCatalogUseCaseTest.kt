package com.code.productshop.domain.usecase

import com.code.productshop.TestFixtures
import com.code.productshop.domain.model.ApiException
import com.code.productshop.domain.repository.ProductRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetHomeCatalogUseCaseTest {

    private val repository: ProductRepository = mockk()
    private val useCase = GetHomeCatalogUseCase(repository)

    @Test
    fun `returns featured products and categories when both succeed`() = runTest {
        val products = listOf(TestFixtures.sampleProduct(id = 1))
        val categories = listOf("electronics", "jewelery")
        coEvery { repository.getFeaturedProducts() } returns Result.success(products)
        coEvery { repository.getCategories() } returns Result.success(categories)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertEquals(HomeCatalog(products, categories), result.getOrNull())
    }

    @Test
    fun `falls back to empty categories when categories request fails`() = runTest {
        val products = listOf(TestFixtures.sampleProduct(id = 1))
        coEvery { repository.getFeaturedProducts() } returns Result.success(products)
        coEvery { repository.getCategories() } returns Result.failure(
            ApiException("NETWORK_ERROR", "Categories unavailable"),
        )

        val result = useCase()

        assertTrue(result.isSuccess)
        assertEquals(HomeCatalog(products, emptyList()), result.getOrNull())
    }

    @Test
    fun `returns failure when featured products request fails`() = runTest {
        val error = ApiException("NETWORK_ERROR", "Server unreachable")
        coEvery { repository.getFeaturedProducts() } returns Result.failure(error)
        coEvery { repository.getCategories() } returns Result.success(listOf("electronics"))

        val result = useCase()

        assertTrue(result.isFailure)
        assertEquals(error, result.exceptionOrNull())
    }
}
