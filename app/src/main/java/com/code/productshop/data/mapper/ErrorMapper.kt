package com.code.productshop.data.mapper

import com.code.productshop.data.remote.dto.ApiErrorEnvelopeDto
import com.code.productshop.data.remote.dto.ValidationIssueDto
import com.code.productshop.domain.model.ApiException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement
import retrofit2.HttpException
import java.io.IOException

fun Throwable.toApiException(json: Json): ApiException = when (this) {
    is ApiException -> this
    is HttpException -> parseHttpException(this, json)
    is IOException -> ApiException(
        code = "NETWORK_ERROR",
        message = "Unable to reach the server. Please check your connection and try again.",
        cause = this,
    )
    else -> ApiException(
        code = "UNKNOWN_ERROR",
        message = "Something went wrong. Please try again.",
        cause = this,
    )
}

private fun parseHttpException(exception: HttpException, json: Json): ApiException {
    val rawBody = runCatching { exception.response()?.errorBody()?.string() }.getOrNull()
    if (!rawBody.isNullOrBlank()) {
        val parsed = runCatching { json.decodeFromString<ApiErrorEnvelopeDto>(rawBody) }.getOrNull()
        if (parsed != null) {
            val fieldErrors = extractFieldErrors(parsed.error.details, json)
            return ApiException(
                code = parsed.error.code,
                message = parsed.error.message,
                fieldErrors = fieldErrors,
                cause = exception,
            )
        }
    }
    return ApiException(
        code = "HTTP_${exception.code()}",
        message = "Server error (${exception.code()}). Please try again.",
        cause = exception,
    )
}

private fun extractFieldErrors(
    details: JsonElement?,
    json: Json,
): Map<String, String> {
    if (details !is JsonArray) return emptyMap()
    return runCatching {
        json.decodeFromJsonElement<List<ValidationIssueDto>>(details)
            .filter { it.field.isNotBlank() }
            .associate { it.field to it.message }
    }.getOrDefault(emptyMap())
}
