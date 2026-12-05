package com.code.productshop.data.remote

import com.code.productshop.data.mapper.toApiException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Executes remote API calls and maps network/HTTP failures to domain [com.code.productshop.domain.model.ApiException],
 * while rethrowing [CancellationException] to preserve structured concurrency.
 */
@Singleton
class SafeApiCall @Inject constructor(
    private val json: Json,
) {
    suspend operator fun <T> invoke(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e.toApiException(json))
    }
}
