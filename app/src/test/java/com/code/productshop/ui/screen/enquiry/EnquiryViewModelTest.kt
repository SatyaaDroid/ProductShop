package com.code.productshop.ui.screen.enquiry

import com.code.productshop.MainDispatcherRule
import com.code.productshop.domain.model.ApiException
import com.code.productshop.domain.model.EnquiryRequest
import com.code.productshop.domain.model.EnquiryResponse
import com.code.productshop.domain.repository.ProductRepository
import com.code.productshop.domain.usecase.SubmitEnquiryUseCase
import com.code.productshop.ui.navigation.EnquiryRoute
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EnquiryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: ProductRepository = mockk()
    private val submitEnquiry = SubmitEnquiryUseCase(repository)

    private fun createViewModel(): EnquiryViewModel = EnquiryViewModel(
        route = EnquiryRoute(
            productId = 1,
            productTitle = "Fjallraven Backpack",
        ),
        submitEnquiry = submitEnquiry,
    )

    @Test
    fun `client-side validation blocks submission with empty name and invalid email`() = runTest {
        val viewModel = createViewModel()

        viewModel.onIntent(EnquiryIntent.NameChanged(""))
        viewModel.onIntent(EnquiryIntent.EmailChanged("not-an-email"))
        viewModel.onIntent(EnquiryIntent.PhoneChanged("abc-phone"))
        viewModel.onIntent(EnquiryIntent.SubmitClicked)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertNotNull(state.nameError)
        assertNotNull(state.emailError)
        assertNotNull(state.phoneError)
        coVerify(exactly = 0) { repository.submitEnquiry(any()) }
    }

    @Test
    fun `valid submission sends request and displays confirmation message`() = runTest {
        coEvery {
            repository.submitEnquiry(
                EnquiryRequest(
                    productId = 1,
                    name = "Jane Doe",
                    email = "jane@example.com",
                    phone = "+919876543210",
                    message = "Is this in stock?",
                ),
            )
        } returns Result.success(EnquiryResponse("Thank you! Our sales team will be in touch soon."))

        val viewModel = createViewModel()
        viewModel.onIntent(EnquiryIntent.NameChanged("  Jane Doe "))
        viewModel.onIntent(EnquiryIntent.EmailChanged("jane@example.com"))
        viewModel.onIntent(EnquiryIntent.PhoneChanged("+919876543210"))
        viewModel.onIntent(EnquiryIntent.MessageChanged("Is this in stock?"))
        viewModel.onIntent(EnquiryIntent.SubmitClicked)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isSubmitting)
        assertNull(state.submitError)
        assertEquals("Thank you! Our sales team will be in touch soon.", state.confirmationMessage)
    }

    @Test
    fun `backend validation errors map to per-field errors`() = runTest {
        coEvery { repository.submitEnquiry(any()) } returns Result.failure(
            ApiException(
                code = "VALIDATION_ERROR",
                message = "Request validation failed",
                fieldErrors = mapOf("email" to "Enter a valid email address"),
            ),
        )

        val viewModel = createViewModel()
        viewModel.onIntent(EnquiryIntent.NameChanged("Jane"))
        viewModel.onIntent(EnquiryIntent.EmailChanged("jane@example.com"))
        viewModel.onIntent(EnquiryIntent.SubmitClicked)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isSubmitting)
        assertEquals("Enter a valid email address", state.emailError)
        assertNull(state.submitError)
    }

    @Test
    fun `backend delivery error shows submitError banner`() = runTest {
        coEvery { repository.submitEnquiry(any()) } returns Result.failure(
            ApiException(
                code = "EMAIL_DELIVERY_FAILED",
                message = "We couldn't send your enquiry. Please try again.",
            ),
        )

        val viewModel = createViewModel()
        viewModel.onIntent(EnquiryIntent.NameChanged("Jane"))
        viewModel.onIntent(EnquiryIntent.EmailChanged("jane@example.com"))
        viewModel.onIntent(EnquiryIntent.SubmitClicked)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isSubmitting)
        assertEquals("We couldn't send your enquiry. Please try again.", state.submitError)
    }
}
