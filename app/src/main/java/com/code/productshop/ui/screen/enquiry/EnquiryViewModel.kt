package com.code.productshop.ui.screen.enquiry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.code.productshop.domain.model.ApiException
import com.code.productshop.domain.usecase.SubmitEnquiryResult
import com.code.productshop.domain.usecase.SubmitEnquiryUseCase
import com.code.productshop.ui.navigation.EnquiryRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EnquiryViewModel internal constructor(
    route: EnquiryRoute,
    private val submitEnquiry: SubmitEnquiryUseCase,
) : ViewModel() {

    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        submitEnquiry: SubmitEnquiryUseCase,
    ) : this(
        route = savedStateHandle.toRoute<EnquiryRoute>(),
        submitEnquiry = submitEnquiry,
    )

    private val _state = MutableStateFlow(
        EnquiryUiState(
            productId = route.productId,
            productTitle = route.productTitle,
        ),
    )
    val state: StateFlow<EnquiryUiState> = _state.asStateFlow()

    private val _effects = Channel<EnquiryEffect>(Channel.BUFFERED)
    val effects: Flow<EnquiryEffect> = _effects.receiveAsFlow()

    fun onIntent(intent: EnquiryIntent) {
        when (intent) {
            is EnquiryIntent.NameChanged -> {
                _state.update { it.copy(name = intent.value, nameError = null, submitError = null) }
            }
            is EnquiryIntent.EmailChanged -> {
                _state.update { it.copy(email = intent.value, emailError = null, submitError = null) }
            }
            is EnquiryIntent.PhoneChanged -> {
                _state.update { it.copy(phone = intent.value, phoneError = null, submitError = null) }
            }
            is EnquiryIntent.MessageChanged -> {
                _state.update { it.copy(message = intent.value, messageError = null, submitError = null) }
            }
            EnquiryIntent.SubmitClicked -> submit()
            EnquiryIntent.DoneClicked,
            EnquiryIntent.BackClicked,
            -> _effects.trySend(EnquiryEffect.NavigateBack)
        }
    }

    private fun submit() {
        val current = _state.value
        if (current.isSubmitting) return

        val validationErrors = submitEnquiry.validate(
            name = current.name.trim(),
            email = current.email.trim(),
            phone = current.phone.trim(),
            message = current.message.trim(),
        )
        if (validationErrors.hasErrors) {
            _state.update {
                it.copy(
                    nameError = validationErrors.nameError,
                    emailError = validationErrors.emailError,
                    phoneError = validationErrors.phoneError,
                    messageError = validationErrors.messageError,
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(
                    isSubmitting = true,
                    submitError = null,
                    nameError = null,
                    emailError = null,
                    phoneError = null,
                    messageError = null,
                )
            }

            when (
                val result = submitEnquiry(
                    productId = current.productId,
                    name = current.name,
                    email = current.email,
                    phone = current.phone,
                    message = current.message,
                )
            ) {
                is SubmitEnquiryResult.ValidationFailed -> {
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            nameError = result.errors.nameError,
                            emailError = result.errors.emailError,
                            phoneError = result.errors.phoneError,
                            messageError = result.errors.messageError,
                        )
                    }
                }
                is SubmitEnquiryResult.Success -> {
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            confirmationMessage = result.response.message,
                            submitError = null,
                        )
                    }
                }
                is SubmitEnquiryResult.Failure -> {
                    val apiError = result.error as? ApiException
                    val fields = apiError?.fieldErrors.orEmpty()
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            nameError = fields["name"],
                            emailError = fields["email"],
                            phoneError = fields["phone"],
                            messageError = fields["message"],
                            submitError = if (fields.isEmpty()) {
                                result.error.message ?: "We couldn't send your enquiry. Please try again."
                            } else {
                                null
                            },
                        )
                    }
                }
            }
        }
    }
}
