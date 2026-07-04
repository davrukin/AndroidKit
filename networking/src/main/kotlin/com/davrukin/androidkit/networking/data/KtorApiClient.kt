package com.davrukin.androidkit.networking.data

import com.davrukin.androidkit.networking.domain.ApiClient
import com.davrukin.androidkit.networking.domain.NetworkFailure
import com.davrukin.androidkit.networking.domain.NetworkResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.JsonConvertException
import io.ktor.util.reflect.TypeInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlin.reflect.KClass
import kotlin.reflect.KType

/**
 * Adapts Ktor's [HttpClient] (OkHttp engine) to the [ApiClient] contract. Never exported - obtain
 * an [ApiClient] via `AndroidKitHttpClient.create` instead of constructing this directly.
 */
internal class KtorApiClient(
    private val httpClient: HttpClient,
    private val dispatcher: CoroutineDispatcher,
) : ApiClient {

    override suspend fun get(
        path: String,
        responseType: KType,
        queryParams: Map<String, String>,
    ): NetworkResult<Any?> {
        return execute(responseType) {
            httpClient.request(path) {
                method = HttpMethod.Get
                queryParams.forEach { (key, value) -> parameter(key, value) }
            }
        }
    }

    override suspend fun post(
        path: String,
        body: Any?,
        responseType: KType,
    ): NetworkResult<Any?> {
        return execute(responseType) {
            httpClient.request(path) {
                method = HttpMethod.Post
                if (body != null) {
                    // ContentNegotiation only serializes the body when the request declares a
                    // content type matching a registered converter - without this, posting a
                    // @Serializable object fails at runtime.
                    contentType(ContentType.Application.Json)
                    setBody(body)
                }
            }
        }
    }

    private suspend fun execute(
        responseType: KType,
        block: suspend () -> HttpResponse,
    ): NetworkResult<Any?> {
        // The domain contract carries stdlib KType; Ktor's TypeInfo is constructed here, at the
        // adapter boundary, so no Ktor type ever appears in the public API.
        val ktorType = TypeInfo(responseType.classifier as KClass<*>, responseType)
        return withContext(dispatcher) {
            try {
                val response = block()
                if (!response.status.isSuccess()) {
                    val errorBody = response.bodyAsText()
                    return@withContext NetworkResult.Error(
                        NetworkFailure.HttpError(statusCode = response.status.value, body = errorBody),
                    )
                }
                NetworkResult.Success(response.body(ktorType))
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (serialization: JsonConvertException) {
                NetworkResult.Error(NetworkFailure.Serialization(serialization))
            } catch (io: Exception) {
                NetworkResult.Error(NetworkFailure.Io(io))
            }
        }
    }
}
