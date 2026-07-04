# :analytics

An `AnalyticsTracker`/`Logger` facade, so app code depends on an interface instead of a specific
analytics SDK or `android.util.Log` directly.

## Public API

- `AnalyticsTracker` - `trackEvent(name, params)`, `trackScreen(name)`.
- `Logger` - `d`/`i`/`w`/`e`.
- `AndroidKitAnalytics`:
  - `noOpTracker()` / `noOpLogger()` - discard everything; good defaults for debug builds or tests.
  - `compositeTracker(vararg trackers)` - fans out to multiple `AnalyticsTracker`s (e.g. your real
    backend + a debug logger).
  - `logcatLogger()` - a `Logger` backed by `android.util.Log`. This module is the one place in the
    codebase that import is intentional.

## Usage

```kotlin
val tracker: AnalyticsTracker = AndroidKitAnalytics.compositeTracker(
    myRealAnalyticsBackendTracker,
    AndroidKitAnalytics.noOpTracker(), // swap for a debug-only tracker if you add one
)

tracker.trackScreen("home")
tracker.trackEvent("button_tapped", params = mapOf("button" to "refresh"))
```
