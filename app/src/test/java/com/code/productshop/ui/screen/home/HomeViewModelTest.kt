package com.code.productshop.ui.screen.home

import com.code.productshop.MainDispatcherRule
import com.code.productshop.TestFixtures
import com.code.productshop.domain.model.ApiException
import com.code.productshop.domain.repository.ProductRepository
import com.code.productshop.domain.usecase.GetHomeCatalogUseCase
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
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: ProductRepository = mockk()
    private val getHomeCatalog = GetHomeCatalogUseCase(repository)

    @Test
    fun `init loads 5 featured products and categories`() = runTest {
        val products = (1..5).map { TestFixtures.sampleProduct(id = it, title = "Product $it") }
        val categories = listOf("electronics", "jewelery")
        coEvery { repository.getFeaturedProducts() } returns Result.success(products)
        coEvery { repository.getCategories() } returns Result.success(categories)

        val viewModel = HomeViewModel(getHomeCatalog)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(5, state.featuredProducts.size)
        assertEquals(categories, state.categories)
    }

    @Test
    fun `failure loading featured products sets error message and retry recovers`() = runTest {
        val products = listOf(TestFixtures.sampleProduct(id = 1))
        coEvery { repository.getFeaturedProducts() } returnsMany listOf(
            Result.failure(ApiException("NETWORK_ERROR", "Server unreachable")),
            Result.success(products),
        )
        coEvery { repository.getCategories() } returns Result.success(listOf("electronics"))

        val viewModel = HomeViewModel(getHomeCatalog)
        advanceUntilIdle()

        assertEquals("Server unreachable", viewModel.state.value.errorMessage)

        viewModel.onIntent(HomeIntent.Retry)
        advanceUntilIdle()

        assertNull(viewModel.state.value.errorMessage)
        assertEquals(products, viewModel.state.value.featuredProducts)
    }

    @Test
    fun `blank search submission sets searchError and does not emit effect`() = runTest {
        coEvery { repository.getFeaturedProducts() } returns Result.success(emptyList())
        coEvery { repository.getCategories() } returns Result.success(emptyList())

        val viewModel = HomeViewModel(getHomeCatalog)
        advanceUntilIdle()

        viewModel.onIntent(HomeIntent.SearchQueryChanged("   "))
        viewModel.onIntent(HomeIntent.SearchSubmitted)

        assertEquals("Enter a search term", viewModel.state.value.searchError)
    }

    @Test
    fun `non-blank search submission emits NavigateToSearch with trimmed query`() = runTest {
        coEvery { repository.getFeaturedProducts() } returns Result.success(emptyList())
        coEvery { repository.getCategories() } returns Result.success(emptyList())

        val viewModel = HomeViewModel(getHomeCatalog)
        advanceUntilIdle()

        viewModel.onIntent(HomeIntent.SearchQueryChanged("  backpack "))
        viewModel.onIntent(HomeIntent.SearchSubmitted)

        val effect = viewModel.effects.first()
        assertEquals(HomeEffect.NavigateToSearch("backpack"), effect)
    }

    @Test
    fun `clicking category and product emit navigation effects`() = runTest {
        coEvery { repository.getFeaturedProducts() } returns Result.success(emptyList())
        coEvery { repository.getCategories() } returns Result.success(listOf("electronics"))

        val viewModel = HomeViewModel(getHomeCatalog)
        advanceUntilIdle()

        viewModel.onIntent(HomeIntent.CategoryClicked("electronics"))
        assertEquals(HomeEffect.NavigateToCategory("electronics"), viewModel.effects.first())

        viewModel.onIntent(HomeIntent.ProductClicked(42))
        assertEquals(HomeEffect.NavigateToProduct(42), viewModel.effects.first())
    }
}
