# :di

Hilt dispatcher and application-scope qualifiers, so app code injects a `CoroutineDispatcher`
instead of hardcoding `Dispatchers.IO` — the one thing needed to keep suspend functions swappable
in tests.

## Public API

- `AndroidKitDispatchers` — `io` / `default` dispatchers.
- `@IoDispatcher`, `@DefaultDispatcher` — qualifiers for injecting a specific `CoroutineDispatcher`
  directly, without going through `AndroidKitDispatchers`.
- `@ApplicationScope` — qualifier for the application-scoped `CoroutineScope` (work that must
  outlive a single screen or composition).

`DispatcherModule` (the Hilt `@Module` that provides all of the above) is not part of the public
API surface you call directly — it's picked up automatically by Hilt's component generation once
your app applies the Hilt Gradle plugin and declares `@HiltAndroidApp`.

## Usage

```kotlin
class SomeRepository @Inject constructor(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun fetch(): Data {
        return withContext(ioDispatcher) { /* ... */ }
    }
}
```

or, if you'd rather inject the whole set:

```kotlin
class SomeRepository @Inject constructor(
    private val dispatchers: AndroidKitDispatchers,
) {
    suspend fun fetch(): Data {
        return withContext(dispatchers.io) { /* ... */ }
    }
}
```
