package com.code.productshop.data.remote

import com.code.productshop.domain.model.ApiException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SafeApiCallTest {

    private val safeApiCall = SafeApiCall(Json { ignoreUnknownKeys = true })

    @Test
    fun `returns Result success when block succeeds`() = runTest {
        val result = safeApiCall { "ok" }

        assertTrue(result.isSuccess)
        assertEquals("ok", result.getOrThrow())
    }

    @Test
    fun `maps thrown IOException to ApiException failure`() = runTest {
        val result = safeApiCall<String> { throw IOException("timeout") }

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull() as ApiException
        assertEquals("NETWORK_ERROR", exception.code)
    }

    @Test(expected = CancellationException::class)
    fun `rethrows CancellationException rather than swallowing it`() = runTest {
        safeApiCall<String> { throw CancellationException("cancelled") }
    }
}
