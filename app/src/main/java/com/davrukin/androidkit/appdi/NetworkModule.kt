package com.davrukin.androidkit.appdi

import com.davrukin.androidkit.BuildConfig
import com.davrukin.androidkit.di.IoDispatcher
import com.davrukin.androidkit.networking.AndroidKitHttpClient
import com.davrukin.androidkit.networking.domain.ApiClient
import com.davrukin.androidkit.networking.domain.NetworkConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton

/**
 * Wires `:networking`'s plain factory into the app's Hilt graph - `:networking` itself has no
 * Hilt dependency, so this binding lives here, not in the library module.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideApiClient(@IoDispatcher ioDispatcher: CoroutineDispatcher): ApiClient {
        val config = NetworkConfig(
            baseUrl = "https://api.adviceslip.com",
            enableLogging = BuildConfig.DEBUG,
        )
        return AndroidKitHttpClient.create(config = config, dispatcher = ioDispatcher)
    }
}
