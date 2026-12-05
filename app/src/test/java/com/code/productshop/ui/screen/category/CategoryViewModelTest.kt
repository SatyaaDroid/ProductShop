package com.code.productshop.ui.screen.category

import com.code.productshop.MainDispatcherRule
import com.code.productshop.TestFixtures
import com.code.productshop.domain.model.ApiException
import com.code.productshop.domain.model.CategoryProducts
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
class CategoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: ProductRepository = mockk()

    @Test
    fun `loads top rated and additional products for category`() = runTest {
        val top = listOf(TestFixtures.sampleProduct(id = 1, category = "electronics", rate = 4.9))
        val others = listOf(TestFixtures.sampleProduct(id = 2, category = "electronics", rate = 3.8))
        coEvery { repository.getCategoryProducts("electronics") } returns Result.success(
            CategoryProducts(category = "electronics", topRated = top, others = others),
        )

        val viewModel = CategoryViewModel(
            category = "electronics",
            repository = repository,
        )
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("electronics", state.category)
        assertEquals(top, state.topRated)
        assertEquals(others, state.others)
    }

    @Test
    fun `error state can be retried and product click navigates`() = runTest {
        val top = listOf(TestFixtures.sampleProduct(id = 5, category = "jewelery"))
        coEvery { repository.getCategoryProducts("jewelery") } returnsMany listOf(
            Result.failure(ApiException("PRODUCT_SOURCE_UNAVAILABLE", "Temporarily unavailable")),
            Result.success(CategoryProducts(category = "jewelery", topRated = top, others = emptyList())),
        )

        val viewModel = CategoryViewModel(
            category = "jewelery",
            repository = repository,
        )
        advanceUntilIdle()

        assertEquals("Temporarily unavailable", viewModel.state.value.errorMessage)

        viewModel.onIntent(CategoryIntent.Retry)
        advanceUntilIdle()

        assertNull(viewModel.state.value.errorMessage)
        assertEquals(top, viewModel.state.value.topRated)

        viewModel.onIntent(CategoryIntent.ProductClicked(5))
        assertEquals(CategoryEffect.NavigateToProduct(5), viewModel.effects.first())
    }
}
