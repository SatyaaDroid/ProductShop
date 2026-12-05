package com.code.productshop.domain.model

/**
 * Domain-level error returned by [com.code.productshop.domain.repository.ProductRepository].
 * Decouples UI/ViewModels from Retrofit, OkHttp, and backend JSON error formats.
 */
class ApiException(
    val code: String,
    override val message: String,
    val fieldErrors: Map<String, String> = emptyMap(),
    cause: Throwable? = null,
) : Exception(message, cause)
