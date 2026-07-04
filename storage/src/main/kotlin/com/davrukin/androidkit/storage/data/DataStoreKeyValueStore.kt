package com.davrukin.androidkit.storage.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.davrukin.androidkit.storage.domain.KeyValueStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Adapts Jetpack DataStore Preferences to the [KeyValueStore] contract. Never exported - obtain a
 * [KeyValueStore] via `AndroidKitStorage.createKeyValueStore` instead of constructing this
 * directly.
 */
internal class DataStoreKeyValueStore(
    private val dataStore: DataStore<Preferences>,
) : KeyValueStore {

    override suspend fun getString(key: String, default: String): String {
        return observeString(key, default).first()
    }

    override fun observeString(key: String, default: String): Flow<String> {
        val preferencesKey = stringPreferencesKey(key)
        return dataStore.data.map { preferences -> preferences[preferencesKey] ?: default }
    }

    override suspend fun putString(key: String, value: String) {
        dataStore.edit { preferences ->
            preferences[stringPreferencesKey(key)] = value
        }
    }

    override suspend fun getInt(key: String, default: Int): Int {
        return observeInt(key, default).first()
    }

    override fun observeInt(key: String, default: Int): Flow<Int> {
        val preferencesKey = intPreferencesKey(key)
        return dataStore.data.map { preferences -> preferences[preferencesKey] ?: default }
    }

    override suspend fun putInt(key: String, value: Int) {
        dataStore.edit { preferences ->
            preferences[intPreferencesKey(key)] = value
        }
    }

    override suspend fun getLong(key: String, default: Long): Long {
        return observeLong(key, default).first()
    }

    override fun observeLong(key: String, default: Long): Flow<Long> {
        val preferencesKey = longPreferencesKey(key)
        return dataStore.data.map { preferences -> preferences[preferencesKey] ?: default }
    }

    override suspend fun putLong(key: String, value: Long) {
        dataStore.edit { preferences ->
            preferences[longPreferencesKey(key)] = value
        }
    }

    override suspend fun getBoolean(key: String, default: Boolean): Boolean {
        return observeBoolean(key, default).first()
    }

    override fun observeBoolean(key: String, default: Boolean): Flow<Boolean> {
        val preferencesKey = booleanPreferencesKey(key)
        return dataStore.data.map { preferences -> preferences[preferencesKey] ?: default }
    }

    override suspend fun putBoolean(key: String, value: Boolean) {
        dataStore.edit { preferences ->
            preferences[booleanPreferencesKey(key)] = value
        }
    }

    override suspend fun remove(key: String) {
        dataStore.edit { preferences ->
            preferences.remove(stringPreferencesKey(key))
            preferences.remove(intPreferencesKey(key))
            preferences.remove(longPreferencesKey(key))
            preferences.remove(booleanPreferencesKey(key))
        }
    }

    override suspend fun clear() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
