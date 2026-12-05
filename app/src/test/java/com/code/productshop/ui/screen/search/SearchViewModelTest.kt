package com.code.productshop.ui.screen.search

import com.code.productshop.MainDispatcherRule
import com.code.productshop.TestFixtures
import com.code.productshop.domain.repository.ProductRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: ProductRepository = mockk()

    @Test
    fun `initialQuery automatically triggers search and displays matching results`() = runTest {
        val matches = listOf(TestFixtures.sampleProduct(id = 3, title = "Cotton Jacket"))
        coEvery { repository.searchProducts("jacket") } returns Result.success(matches)

        val viewModel = SearchViewModel(
            initialQuery = "jacket",
            repository = repository,
        )
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertTrue(state.hasSearched)
        assertEquals("jacket", state.submittedQuery)
        assertEquals(matches, state.results)
    }

    @Test
    fun `submitting blank query shows validation error without calling repository`() = runTest {
        val viewModel = SearchViewModel(
            initialQuery = "",
            repository = repository,
        )
        advanceUntilIdle()

        viewModel.onIntent(SearchIntent.QueryChanged("   "))
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        advanceUntilIdle()

        assertEquals("Enter a search term", viewModel.state.value.validationError)
        coVerify(exactly = 0) { repository.searchProducts(any()) }
    }

    @Test
    fun `clear resets query and search results`() = runTest {
        val matches = listOf(TestFixtures.sampleProduct(id = 1, title = "Backpack"))
        coEvery { repository.searchProducts("backpack") } returns Result.success(matches)

        val viewModel = SearchViewModel(
            initialQuery = "backpack",
            repository = repository,
        )
        advanceUntilIdle()

        viewModel.onIntent(SearchIntent.ClearQuery)

        assertEquals(SearchUiState(), viewModel.state.value)
    }
}
