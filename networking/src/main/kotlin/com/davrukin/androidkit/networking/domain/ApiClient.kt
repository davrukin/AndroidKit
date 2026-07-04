package com.davrukin.androidkit.networking.domain

import io.ktor.util.reflect.TypeInfo
import io.ktor.util.reflect.typeInfo

/**
 * A typed HTTP client. Callers get [NetworkResult] back instead of a thrown exception, so failure
 * handling stays exhaustive. Obtain an instance via `AndroidKitHttpClient.create`.
 */
interface ApiClient {

    suspend fun get(
        path: String,
        responseType: TypeInfo,
        queryParams: Map<String, String> = emptyMap(),
    ): NetworkResult<Any?>

    suspend fun post(
        path: String,
        body: Any?,
        responseType: TypeInfo,
    ): NetworkResult<Any?>
}

/**
 * Reified sugar over [ApiClient.get] - bridges to the non-generic member the same way Ktor's own
 * `HttpClient.get<T>()` bridges to [io.ktor.util.reflect.TypeInfo] internally.
 */
suspend inline fun <reified T> ApiClient.get(
    path: String,
    queryParams: Map<String, String> = emptyMap(),
): NetworkResult<T> {
    @Suppress("UNCHECKED_CAST")
    return get(path, typeInfo<T>(), queryParams) as NetworkResult<T>
}

/**
 * Reified sugar over [ApiClient.post].
 */
suspend inline fun <reified T> ApiClient.post(path: String, body: Any?): NetworkResult<T> {
    @Suppress("UNCHECKED_CAST")
    return post(path, body, typeInfo<T>()) as NetworkResult<T>
}
