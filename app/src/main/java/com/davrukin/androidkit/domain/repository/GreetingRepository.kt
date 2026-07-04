package com.davrukin.androidkit.domain.repository

/**
 * Fetches a greeting to display. This is the app's own thin domain layer, built on top of the
 * library's `:networking`/`:storage` contracts, following the same Clean Architecture shape those
 * library modules use internally.
 */
interface GreetingRepository {

    suspend fun fetchGreeting(): String
}
