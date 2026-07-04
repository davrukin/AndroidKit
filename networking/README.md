# :networking

A typed HTTP client backed by Ktor (OkHttp engine). Declares `INTERNET` in its own manifest,
merged automatically into any consuming app - you don't need to add it yourself.

## Public API

- `ApiClient` - `get`/`post`, returning `NetworkResult<T>` (never a thrown exception for an HTTP
  or serialization failure).
- `NetworkResult<T>` - `Success(data)` or `Error(failure: NetworkFailure)`.
- `NetworkFailure` - `Io`, `HttpError(statusCode, body)`, `Serialization`.
- `NetworkConfig` - base URL, default headers, timeouts, logging toggle.
- `AndroidKitHttpClient.create(config, dispatcher = Dispatchers.IO): ApiClient` - the only way to
  obtain an `ApiClient`. The Ktor `HttpClient` underneath is never exposed.

## Usage

```kotlin
val apiClient: ApiClient = AndroidKitHttpClient.create(
    NetworkConfig(baseUrl = "https://api.example.com"),
)

when (val result = apiClient.get<UserDto>("/users/42")) {
    is NetworkResult.Success -> println(result.data)
    is NetworkResult.Error -> when (val failure = result.failure) {
        is NetworkFailure.Io -> { /* retry */ }
        is NetworkFailure.HttpError -> { /* show failure.statusCode */ }
        is NetworkFailure.Serialization -> { /* log and report */ }
    }
}
```

Wire it into your own DI graph rather than calling `create` at every call site - e.g. a Hilt
`@Provides` in your app's own `di` module. **Treat the result as app-scoped:** each `create` call
builds a new client with its own OkHttp connection/thread pools and no way to shut them down, so
create it once as a singleton and reuse it - never per request or per screen.
