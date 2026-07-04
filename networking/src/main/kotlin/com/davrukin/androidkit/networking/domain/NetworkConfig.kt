package com.davrukin.androidkit.networking.domain

/**
 * Configuration for an [ApiClient] created via `AndroidKitHttpClient.create`.
 */
data class NetworkConfig(
    val baseUrl: String,
    val defaultHeaders: Map<String, String> = emptyMap(),
    val connectTimeoutMillis: Long = 15_000L,
    val requestTimeoutMillis: Long = 30_000L,
    val enableLogging: Boolean = false,
)
