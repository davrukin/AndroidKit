package com.davrukin.androidkit.di

import kotlinx.coroutines.CoroutineDispatcher

/**
 * The set of dispatchers a consuming app should inject instead of hardcoding
 * `Dispatchers.IO`/`Dispatchers.Default`, so dispatching stays swappable in tests.
 */
interface AndroidKitDispatchers {
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
}
