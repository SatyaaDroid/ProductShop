package com.code.productshop.domain.usecase

import com.code.productshop.domain.model.EnquiryRequest
import com.code.productshop.domain.model.EnquiryResponse
import com.code.productshop.domain.repository.ProductRepository
import javax.inject.Inject

data class EnquiryValidationErrors(
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val messageError: String? = null,
) {
    val hasErrors: Boolean
        get() = nameError != null || emailError != null || phoneError != null || messageError != null
}

sealed interface SubmitEnquiryResult {
    data class ValidationFailed(val errors: EnquiryValidationErrors) : SubmitEnquiryResult
    data class Success(val response: EnquiryResponse) : SubmitEnquiryResult
    data class Failure(val error: Throwable) : SubmitEnquiryResult
}

class SubmitEnquiryUseCase @Inject constructor(
    private val repository: ProductRepository,
) {
    suspend operator fun invoke(
        productId: Int,
        name: String,
        email: String,
        phone: String,
        message: String,
    ): SubmitEnquiryResult {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val trimmedPhone = phone.trim()
        val trimmedMessage = message.trim()

        val errors = validate(
            name = trimmedName,
            email = trimmedEmail,
            phone = trimmedPhone,
            message = trimmedMessage,
        )
        if (errors.hasErrors) {
            return SubmitEnquiryResult.ValidationFailed(errors)
        }

        val request = EnquiryRequest(
            productId = productId,
            name = trimmedName,
            email = trimmedEmail,
            phone = trimmedPhone.takeIf { it.isNotEmpty() },
            message = trimmedMessage.takeIf { it.isNotEmpty() },
        )

        return repository.submitEnquiry(request).fold(
            onSuccess = { SubmitEnquiryResult.Success(it) },
            onFailure = { SubmitEnquiryResult.Failure(it) },
        )
    }

    fun validate(
        name: String,
        email: String,
        phone: String,
        message: String,
    ): EnquiryValidationErrors {
        val nameError = when {
            name.isEmpty() -> "Name is required"
            name.length > MAX_NAME_LENGTH -> "Name must be $MAX_NAME_LENGTH characters or fewer"
            else -> null
        }
        val emailError = when {
            email.isEmpty() -> "Email is required"
            email.length > MAX_EMAIL_LENGTH || !EMAIL_REGEX.matches(email) ->
                "Enter a valid email address"
            else -> null
        }
        val phoneError = when {
            phone.isEmpty() -> null
            phone.startsWith("+") -> {
                if (PHONE_WITH_PLUS_REGEX.matches(phone)) {
                    null
                } else {
                    "Phone number with + must be 13 characters (e.g. +919876543210)"
                }
            }
            PHONE_WITHOUT_PLUS_REGEX.matches(phone) -> null
            else -> "Phone number must be 10 digits"
        }
        val messageError = when {
            message.length > MAX_MESSAGE_LENGTH ->
                "Message must be $MAX_MESSAGE_LENGTH characters or fewer"
            else -> null
        }
        return EnquiryValidationErrors(
            nameError = nameError,
            emailError = emailError,
            phoneError = phoneError,
            messageError = messageError,
        )
    }

    private companion object {
        const val MAX_NAME_LENGTH = 100
        const val MAX_EMAIL_LENGTH = 254
        const val MAX_MESSAGE_LENGTH = 1000
        val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
        val PHONE_WITH_PLUS_REGEX = Regex("^\\+\\d{12}$")
        val PHONE_WITHOUT_PLUS_REGEX = Regex("^\\d{10}$")
    }
}
