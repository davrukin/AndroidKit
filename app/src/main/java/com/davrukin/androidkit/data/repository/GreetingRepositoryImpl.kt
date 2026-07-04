package com.davrukin.androidkit.data.repository

import com.davrukin.androidkit.data.remote.AdviceResponse
import com.davrukin.androidkit.di.IoDispatcher
import com.davrukin.androidkit.domain.repository.GreetingRepository
import com.davrukin.androidkit.networking.domain.ApiClient
import com.davrukin.androidkit.networking.domain.NetworkResult
import com.davrukin.androidkit.networking.domain.get
import com.davrukin.androidkit.storage.domain.KeyValueStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val KEY_LAST_GREETING = "last_greeting"
private const val DEFAULT_GREETING = "Hello from AndroidKit!"

/**
 * Adapts `:networking`'s [ApiClient] and `:storage`'s [KeyValueStore] into [GreetingRepository].
 * Lives in the app, not a library module - this is the app's own `data` layer, the same shape
 * every library module uses internally, just one layer further out.
 */
internal class GreetingRepositoryImpl @Inject constructor(
    private val apiClient: ApiClient,
    private val keyValueStore: KeyValueStore,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : GreetingRepository {

    override suspend fun fetchGreeting(): String {
        return when (val result = apiClient.get<AdviceResponse>("/advice")) {
            is NetworkResult.Success -> {
                val greeting = result.data.slip.advice
                withContext(ioDispatcher) {
                    keyValueStore.putString(KEY_LAST_GREETING, greeting)
                }
                greeting
            }

            is NetworkResult.Error -> {
                val cached = withContext(ioDispatcher) {
                    keyValueStore.getString(KEY_LAST_GREETING, default = DEFAULT_GREETING)
                }
                cached
            }
        }
    }
}
