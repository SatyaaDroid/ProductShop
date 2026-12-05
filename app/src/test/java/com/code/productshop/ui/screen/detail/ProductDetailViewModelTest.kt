package com.code.productshop.ui.screen.detail

import com.code.productshop.MainDispatcherRule
import com.code.productshop.TestFixtures
import com.code.productshop.domain.model.ApiException
import com.code.productshop.domain.repository.ProductRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: ProductRepository = mockk()

    @Test
    fun `loads product by id and emits NavigateToEnquiry when Enquire clicked`() = runTest {
        val product = TestFixtures.sampleProduct(id = 10, title = "SSD 1TB")
        coEvery { repository.getProduct(10) } returns Result.success(product)

        val viewModel = ProductDetailViewModel(
            productId = 10,
            repository = repository,
        )
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.errorMessage)
        assertEquals(product, viewModel.state.value.product)

        viewModel.onIntent(ProductDetailIntent.EnquireClicked)
        assertEquals(
            ProductDetailEffect.NavigateToEnquiry(productId = 10, productTitle = "SSD 1TB"),
            viewModel.effects.first(),
        )
    }

    @Test
    fun `shows error when product lookup fails`() = runTest {
        coEvery { repository.getProduct(999) } returns Result.failure(
            ApiException("PRODUCT_NOT_FOUND", "Product not found"),
        )

        val viewModel = ProductDetailViewModel(
            productId = 999,
            repository = repository,
        )
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.product)
        assertEquals("Product not found", viewModel.state.value.errorMessage)
    }
}
