package com.davrukin.androidkit.analytics

import com.davrukin.androidkit.analytics.data.CompositeAnalyticsTracker
import com.davrukin.androidkit.analytics.data.LogcatLogger
import com.davrukin.androidkit.analytics.data.NoOpAnalyticsTracker
import com.davrukin.androidkit.analytics.data.NoOpLogger
import com.davrukin.androidkit.analytics.domain.AnalyticsTracker
import com.davrukin.androidkit.analytics.domain.Logger

/**
 * Factories for [AnalyticsTracker] and [Logger]. These are the only public entry points into
 * `:analytics` - the concrete implementations are never exposed.
 */
object AndroidKitAnalytics {

    fun noOpTracker(): AnalyticsTracker {
        return NoOpAnalyticsTracker()
    }

    fun compositeTracker(vararg trackers: AnalyticsTracker): AnalyticsTracker {
        return CompositeAnalyticsTracker(trackers.toList())
    }

    fun noOpLogger(): Logger {
        return NoOpLogger()
    }

    fun logcatLogger(): Logger {
        return LogcatLogger()
    }
}
