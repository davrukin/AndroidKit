package com.davrukin.androidkit.analytics.domain

/**
 * Tracks product analytics events. Obtain an instance via `AndroidKitAnalytics`.
 */
interface AnalyticsTracker {

    fun trackEvent(name: String, params: Map<String, String> = emptyMap())

    fun trackScreen(name: String)
}
