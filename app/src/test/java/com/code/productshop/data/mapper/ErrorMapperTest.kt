package com.code.productshop.data.mapper

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ErrorMapperTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `HttpException with backend validation envelope extracts code, message, and fieldErrors`() {
        val errorJson = """
            {
              "error": {
                "code": "VALIDATION_ERROR",
                "message": "Request validation failed",
                "details": [
                  { "field": "email", "message": "Enter a valid email address" },
                  { "field": "name", "message": "Name is required" }
                ]
              }
            }
        """.trimIndent()
        val response = Response.error<String>(
            400,
            errorJson.toResponseBody("application/json".toMediaType()),
        )
        val exception = HttpException(response)

        val apiException = exception.toApiException(json)

        assertEquals("VALIDATION_ERROR", apiException.code)
        assertEquals("Request validation failed", apiException.message)
        assertEquals(
            mapOf(
                "email" to "Enter a valid email address",
                "name" to "Name is required",
            ),
            apiException.fieldErrors,
        )
    }

    @Test
    fun `IOException maps to NETWORK_ERROR`() {
        val apiException = IOException("Connection refused").toApiException(json)

        assertEquals("NETWORK_ERROR", apiException.code)
    }
}
