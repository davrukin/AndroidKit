package com.davrukin.androidkit.storage

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import com.davrukin.androidkit.storage.data.DataStoreKeyValueStore
import com.davrukin.androidkit.storage.domain.KeyValueStore
import java.util.concurrent.ConcurrentHashMap

/**
 * Factory for [KeyValueStore]. This is the only public entry point into `:storage` - the
 * underlying DataStore is never exposed.
 *
 * Instances are memoized per [name]: repeated calls with the same name return the same
 * [KeyValueStore]. This is a hard requirement, not an optimization - DataStore crashes with
 * `IllegalStateException: There are multiple DataStores active for the same file` if two
 * instances are ever constructed for one file, and a black-box factory must not leak a hidden
 * "call me exactly once per name" contract onto its callers.
 */
object AndroidKitStorage {

    private val stores = ConcurrentHashMap<String, KeyValueStore>()

    fun createKeyValueStore(context: Context, name: String): KeyValueStore {
        val applicationContext = context.applicationContext
        return stores.getOrPut(name) {
            val dataStore = PreferenceDataStoreFactory.create(
                produceFile = { applicationContext.preferencesDataStoreFile(name) },
            )
            DataStoreKeyValueStore(dataStore)
        }
    }
}
