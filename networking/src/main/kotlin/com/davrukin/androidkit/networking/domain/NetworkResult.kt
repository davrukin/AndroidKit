package com.davrukin.androidkit.networking.domain

/**
 * The outcome of an [ApiClient] call. Callers switch on [NetworkFailure] instead of catching
 * exceptions, so failure handling is exhaustive and typed.
 */
sealed interface NetworkResult<out T> {

    data class Success<T>(val data: T) : NetworkResult<T>

    data class Error(val failure: NetworkFailure) : NetworkResult<Nothing>
}

/**
 * Why an [ApiClient] call failed.
 */
sealed interface NetworkFailure {

    data class Io(val cause: Throwable) : NetworkFailure

    data class HttpError(val statusCode: Int, val body: String) : NetworkFailure

    data class Serialization(val cause: Throwable) : NetworkFailure
}
