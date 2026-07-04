package com.davrukin.androidkit.analytics.data

import com.davrukin.androidkit.analytics.domain.AnalyticsTracker

/**
 * Fans out every call to all [delegates]. Never constructed directly outside this module; obtain
 * one via `AndroidKitAnalytics.compositeTracker(...)`.
 */
internal class CompositeAnalyticsTracker(
    private val delegates: List<AnalyticsTracker>,
) : AnalyticsTracker {

    override fun trackEvent(name: String, params: Map<String, String>) {
        delegates.forEach { delegate -> delegate.trackEvent(name, params) }
    }

    override fun trackScreen(name: String) {
        delegates.forEach { delegate -> delegate.trackScreen(name) }
    }
}
