package com.example.core.network

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Executes a suspending network API call safely by catching potential exceptions
 * and wrapping them into domain-specific [AppException] types.
 *
 * @param T The type of the result returned by the API call.
 * @param apiCall A suspending lambda representing the network request.
 * @return The result of the API call if successful.
 * @throws AppException.TimeoutException When a [SocketTimeoutException] occurs.
 * @throws AppException.NetworkException When an [IOException] occurs (e.g., connectivity issues).
 * @throws AppException.HttpException When a [HttpException] occurs, containing the status code and mapped error message.
 * @throws AppException.UnknownException For any other unexpected errors.
 */
suspend fun <T> safeApiCall(
    apiCall: suspend () -> T
): T {
    return try {
        apiCall()
    } catch (e: SocketTimeoutException) {
        throw AppException.TimeoutException(e)
    } catch (e: IOException) {
        throw AppException.NetworkException(e)
    } catch (e: HttpException) {
        throw AppException.HttpException(
            code = e.code(),
            errorMessage = mapHttpError(e.code()),
            throwable = e
        )
    } catch (e: Exception) {
        throw AppException.UnknownException(e)
    }
}

fun mapHttpError(code: Int): String = when (code) {
    400 -> "Bad request."
    401 -> "Unauthorized. Please log in again."
    403 -> "Forbidden."
    404 -> "Not found."
    500 -> "Server error."
    else -> "HTTP error $code"
}
