package com.davrukin.androidkit.analytics.data

import com.davrukin.androidkit.analytics.domain.Logger

/**
 * A [Logger] that discards everything. Never constructed directly outside this module; obtain one
 * via `AndroidKitAnalytics.noOpLogger()`.
 */
internal class NoOpLogger : Logger {

    override fun d(tag: String, message: String) {
        // Intentionally discarded.
    }

    override fun i(tag: String, message: String) {
        // Intentionally discarded.
    }

    override fun w(tag: String, message: String, throwable: Throwable?) {
        // Intentionally discarded.
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        // Intentionally discarded.
    }
}
