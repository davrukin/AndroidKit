@file:Suppress("ForbiddenImport")

package com.davrukin.androidkit.analytics.data

import android.util.Log
import com.davrukin.androidkit.analytics.domain.Logger

/**
 * A [Logger] backed by `android.util.Log`. This is the one place in the codebase that import is
 * intentional - `:analytics` exists specifically to own logging, so the mechanical
 * `ForbiddenImport` rule elsewhere in the project doesn't apply here. Never constructed directly
 * outside this module; obtain one via `AndroidKitAnalytics.logcatLogger()`.
 */
internal class LogcatLogger : Logger {

    override fun d(tag: String, message: String) {
        Log.d(tag, message)
    }

    override fun i(tag: String, message: String) {
        Log.i(tag, message)
    }

    override fun w(tag: String, message: String, throwable: Throwable?) {
        Log.w(tag, message, throwable)
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        Log.e(tag, message, throwable)
    }
}
