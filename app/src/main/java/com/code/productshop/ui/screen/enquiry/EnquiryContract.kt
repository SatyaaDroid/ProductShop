package com.code.productshop.ui.screen.enquiry

data class EnquiryUiState(
    val productId: Int = 0,
    val productTitle: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val message: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val messageError: String? = null,
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val confirmationMessage: String? = null,
)

sealed interface EnquiryIntent {
    data class NameChanged(val value: String) : EnquiryIntent
    data class EmailChanged(val value: String) : EnquiryIntent
    data class PhoneChanged(val value: String) : EnquiryIntent
    data class MessageChanged(val value: String) : EnquiryIntent
    data object SubmitClicked : EnquiryIntent
    data object DoneClicked : EnquiryIntent
    data object BackClicked : EnquiryIntent
}

sealed interface EnquiryEffect {
    data object NavigateBack : EnquiryEffect
}
