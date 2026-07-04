package com.davrukin.androidkit.storage

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import com.davrukin.androidkit.storage.data.DataStoreKeyValueStore
import com.davrukin.androidkit.storage.domain.KeyValueStore

/**
 * Factory for [KeyValueStore]. This is the only public entry point into `:storage` - the
 * underlying DataStore is never exposed.
 */
object AndroidKitStorage {

    fun createKeyValueStore(context: Context, name: String): KeyValueStore {
        val applicationContext = context.applicationContext
        val dataStore = PreferenceDataStoreFactory.create(
            produceFile = { applicationContext.preferencesDataStoreFile(name) },
        )
        return DataStoreKeyValueStore(dataStore)
    }
}
