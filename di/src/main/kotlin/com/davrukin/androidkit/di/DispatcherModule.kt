package com.davrukin.androidkit.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

/**
 * Provides [AndroidKitDispatchers] and an application-scoped [CoroutineScope] for work that must
 * outlive a single screen or composition. Applied wherever a Hilt `@HiltAndroidApp` component is
 * assembled (the consuming app), not in this module itself.
 */
@Module
@InstallIn(SingletonComponent::class)
object DispatcherModule {

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher {
        return Dispatchers.IO
    }

    @Provides
    @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher {
        return Dispatchers.Default
    }

    @Provides
    @Singleton
    fun provideAndroidKitDispatchers(
        @IoDispatcher io: CoroutineDispatcher,
        @DefaultDispatcher default: CoroutineDispatcher,
    ): AndroidKitDispatchers {
        return object : AndroidKitDispatchers {
            override val io: CoroutineDispatcher = io
            override val default: CoroutineDispatcher = default
        }
    }

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(
        @DefaultDispatcher default: CoroutineDispatcher,
    ): CoroutineScope {
        return CoroutineScope(SupervisorJob() + default)
    }
}
