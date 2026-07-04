package com.davrukin.androidkit.analytics.data

import com.davrukin.androidkit.analytics.domain.AnalyticsTracker

/**
 * An [AnalyticsTracker] that discards everything - the default for debug builds or tests. Never
 * constructed directly outside this module; obtain one via `AndroidKitAnalytics.noOpTracker()`.
 */
internal class NoOpAnalyticsTracker : AnalyticsTracker {

    override fun trackEvent(name: String, params: Map<String, String>) {
        // Intentionally discarded.
    }

    override fun trackScreen(name: String) {
        // Intentionally discarded.
    }
}
