package com.davrukin.androidkit.di

import javax.inject.Qualifier

/**
 * Qualifies the `CoroutineDispatcher` backed by [kotlinx.coroutines.Dispatchers.IO].
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

/**
 * Qualifies the `CoroutineDispatcher` backed by [kotlinx.coroutines.Dispatchers.Default].
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher

/**
 * Qualifies the application-scoped `CoroutineScope` that outlives any single screen or
 * composition.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
