package com.davrukin.androidkit.networking

import com.davrukin.androidkit.networking.data.KtorApiClient
import com.davrukin.androidkit.networking.domain.ApiClient
import com.davrukin.androidkit.networking.domain.NetworkConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.request.url
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json

/**
 * Factory for [ApiClient]. This is the only public entry point into `:networking` - the Ktor
 * client underneath is never exposed.
 *
 * Each call builds a new client with its own OkHttp connection/thread pools and no way to shut
 * them down, so treat the result as app-scoped: create it once (e.g. a singleton binding in your
 * DI graph, as the sample app's `NetworkModule` does) and reuse it, rather than calling `create`
 * per request or per screen.
 */
object AndroidKitHttpClient {

    fun create(config: NetworkConfig, dispatcher: CoroutineDispatcher = Dispatchers.IO): ApiClient {
        val httpClient = HttpClient(OkHttp) {
            expectSuccess = false

            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                    },
                )
            }

            install(HttpTimeout) {
                connectTimeoutMillis = config.connectTimeoutMillis
                requestTimeoutMillis = config.requestTimeoutMillis
            }

            if (config.enableLogging) {
                install(Logging) {
                    level = LogLevel.INFO
                }
            }

            defaultRequest {
                url(config.baseUrl)
                config.defaultHeaders.forEach { (key, value) -> header(key, value) }
            }
        }
        return KtorApiClient(httpClient = httpClient, dispatcher = dispatcher)
    }
}
