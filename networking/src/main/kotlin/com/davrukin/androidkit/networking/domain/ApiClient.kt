package com.davrukin.androidkit.networking.domain

import kotlin.reflect.KType
import kotlin.reflect.typeOf

/**
 * A typed HTTP client. Callers get [NetworkResult] back instead of a thrown exception, so failure
 * handling stays exhaustive. Obtain an instance via `AndroidKitHttpClient.create`.
 *
 * Response types travel as stdlib [KType] (not a Ktor type) so this contract stays free of the
 * underlying HTTP technology - swapping the engine behind the factory can never break a consumer
 * compiled against this interface.
 */
interface ApiClient {

    suspend fun get(
        path: String,
        responseType: KType,
        queryParams: Map<String, String> = emptyMap(),
    ): NetworkResult<Any?>

    suspend fun post(
        path: String,
        body: Any?,
        responseType: KType,
    ): NetworkResult<Any?>
}

/**
 * Reified sugar over [ApiClient.get] - captures the response type as a [KType] the same way
 * `kotlinx.serialization` and Ktor capture generics internally.
 */
suspend inline fun <reified T> ApiClient.get(
    path: String,
    queryParams: Map<String, String> = emptyMap(),
): NetworkResult<T> {
    @Suppress("UNCHECKED_CAST")
    return get(path, typeOf<T>(), queryParams) as NetworkResult<T>
}

/**
 * Reified sugar over [ApiClient.post].
 */
suspend inline fun <reified T> ApiClient.post(path: String, body: Any?): NetworkResult<T> {
    @Suppress("UNCHECKED_CAST")
    return post(path, body, typeOf<T>()) as NetworkResult<T>
}
