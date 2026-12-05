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

    @Test
    fun `accepts 10 digit phone number without plus sign`() {
        val errors = useCase.validate(
            name = "Jane Doe",
            email = "jane@example.com",
            phone = "9876543210",
            message = "",
        )

        assertEquals(null, errors.phoneError)
    }

    @Test
    fun `accepts 13 character phone number with plus sign`() {
        val errors = useCase.validate(
            name = "Jane Doe",
            email = "jane@example.com",
            phone = "+919876543210",
            message = "",
        )

        assertEquals(null, errors.phoneError)
    }

    @Test
    fun `rejects invalid phone lengths with and without plus sign`() {
        val invalidPhones = listOf(
            "987654321",      // 9 digits without +
            "98765432101",    // 11 digits without +
            "+91987654321",   // 12 chars with +
            "+9198765432101", // 14 chars with +
            "+91 987654321",  // non-digit after +
            "98765-4321",     // non-digit without +
            "+",              // only +
        )

        invalidPhones.forEach { phone ->
            val errors = useCase.validate(
                name = "Jane Doe",
                email = "jane@example.com",
                phone = phone,
                message = "",
            )
            assertNotNull("Expected phone error for '$phone'", errors.phoneError)
        }
    }
}
