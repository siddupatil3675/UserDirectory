package com.example.core

import com.example.core.network.AppException
import com.example.core.network.safeApiCall
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.test.assertFailsWith


class SafeApiCallTest {

    @Test
    fun `safeApiCall returns data when call succeeds`() = runTest {
        val result = safeApiCall { "hello" }

        assertEquals("hello", result)
    }

    @Test
    fun `safeApiCall throws NetworkException on IOException`() = runTest {
        val exception = assertFailsWith<AppException.NetworkException> {
            safeApiCall<String> { throw IOException("no network") }
        }

        assertEquals(
            "No internet connection. Please check your network.",
            exception.message
        )
    }

    @Test
    fun `safeApiCall throws TimeoutException on SocketTimeoutException`() = runTest {
        val exception = assertFailsWith<AppException.TimeoutException> {
            safeApiCall<String> { throw SocketTimeoutException("timeout") }
        }

        assertEquals("Connection timed out. Please try again.", exception.message)
    }

    @Test
    fun `safeApiCall throws HttpException with correct code`() = runTest {
        val httpException = mockk<HttpException>(relaxed = true) {
            every { code() } returns 404
        }

        val exception = assertFailsWith<AppException.HttpException> {
            safeApiCall<String> { throw httpException }
        }

        assertEquals(404, exception.code)
        assertEquals("Not found.", exception.message)
    }

    @Test
    fun `safeApiCall throws UnknownException on generic exception`() = runTest {
        val exception = assertFailsWith<AppException.UnknownException> {
            safeApiCall<String> { throw RuntimeException("Something went wrong") }
        }

        assertEquals("An unexpected error occurred.", exception.message)
    }
}
