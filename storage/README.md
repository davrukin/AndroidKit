# :storage

A typed key-value store backed by Jetpack DataStore Preferences.

Room is deliberately **not** part of this module - it needs per-entity schemas defined by the
consuming app, so it isn't generalizable behind one black-box interface the way a key-value store
is. If your app needs relational storage, add Room directly in your own `data` layer; `:storage`
covers the "simple settings/flags/cache" case.

## Public API

- `KeyValueStore` - typed `get`/`put` (`String`/`Int`/`Long`/`Boolean`) plus `observe*` `Flow`
  variants, `remove`, `clear`.
- `AndroidKitStorage.createKeyValueStore(context, name): KeyValueStore` - the only way to obtain a
  `KeyValueStore`. The underlying `DataStore` is never exposed. Instances are memoized per `name`:
  repeated calls with the same name return the same instance, so it's safe to call from multiple
  places (DataStore itself crashes if two instances are ever created for one file - the factory
  absorbs that constraint so you don't have to know about it).

## Usage

```kotlin
val store: KeyValueStore = AndroidKitStorage.createKeyValueStore(context, name = "settings")

suspend fun saveUsername(name: String) {
    store.putString("username", name)
}

val username: Flow<String> = store.observeString("username")
```

`remove(key)` clears the key across all four typed variants (string/int/long/boolean), since the
store doesn't track which type a key was written as - safe because DataStore's `remove` is a no-op
for a key that was never set as that type.
