package com.example.core.network

/**
 * Represents the base class for all application-specific exceptions occurring within the network layer.
 *
 * This sealed class provides a structured way to handle different types of errors, such as
 * network connectivity issues, HTTP response errors, and timeouts.
 *
 * @property message A descriptive message explaining the reason for the exception.
 * @property cause The underlying [Throwable] that triggered this exception, if any.
 */
sealed class AppException(
    override val message: String,
    override val cause: Throwable? = null
) : Exception(message, cause) {

    data class NetworkException(
        val throwable: Throwable? = null
    ) : AppException(
        message = "No internet connection. Please check your network.",
        cause = throwable
    )

    data class HttpException(
        val code: Int,
        val errorMessage: String,
        val throwable: Throwable? = null
    ) : AppException(
        message = errorMessage,
        cause = throwable
    )

    data class TimeoutException(
        val throwable: Throwable? = null
    ) : AppException(
        message = "Connection timed out. Please try again.",
        cause = throwable
    )

    data class UnknownException(
        val throwable: Throwable? = null
    ) : AppException(
        message = "An unexpected error occurred.",
        cause = throwable
    )
}
