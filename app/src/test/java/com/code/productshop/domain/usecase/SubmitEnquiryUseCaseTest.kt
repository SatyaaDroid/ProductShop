package com.code.productshop.domain.usecase

import com.code.productshop.domain.model.EnquiryRequest
import com.code.productshop.domain.model.EnquiryResponse
import com.code.productshop.domain.repository.ProductRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubmitEnquiryUseCaseTest {

    private val repository: ProductRepository = mockk()
    private val useCase = SubmitEnquiryUseCase(repository)

    @Test
    fun `returns ValidationFailed and skips repository when input is invalid`() = runTest {
        val result = useCase(
            productId = 1,
            name = "   ",
            email = "invalid-email",
            phone = "abc123",
            message = "a".repeat(1001),
        )

        assertTrue(result is SubmitEnquiryResult.ValidationFailed)
        val errors = (result as SubmitEnquiryResult.ValidationFailed).errors
        assertNotNull(errors.nameError)
        assertNotNull(errors.emailError)
        assertNotNull(errors.phoneError)
        assertNotNull(errors.messageError)
        coVerify(exactly = 0) { repository.submitEnquiry(any()) }
    }

    @Test
    fun `trims values, omits blank optionals, and submits to repository`() = runTest {
        val expectedResponse = EnquiryResponse("Thank you!")
        coEvery {
            repository.submitEnquiry(
                EnquiryRequest(
                    productId = 5,
                    name = "Jane Doe",
                    email = "jane@example.com",
                    phone = null,
                    message = null,
                ),
            )
        } returns Result.success(expectedResponse)

        val result = useCase(
            productId = 5,
            name = "  Jane Doe ",
            email = " jane@example.com  ",
            phone = "   ",
            message = "",
        )

        assertEquals(SubmitEnquiryResult.Success(expectedResponse), result)
    }
}
