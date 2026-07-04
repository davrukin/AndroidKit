package com.davrukin.androidkit.storage.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import com.davrukin.androidkit.storage.domain.KeyValueStore
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File

class DataStoreKeyValueStoreTest {

    private lateinit var file: File
    private lateinit var keyValueStore: KeyValueStore

    @Before
    fun setUp() {
        file = File.createTempFile("test_datastore", ".preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(produceFile = { file })
        keyValueStore = DataStoreKeyValueStore(dataStore)
    }

    @After
    fun tearDown() {
        file.delete()
    }

    @Test
    fun `getString returns default when key is unset`() = runTest {
        val value = keyValueStore.getString("missing", default = "fallback")

        assertEquals("fallback", value)
    }

    @Test
    fun `putString then getString round-trips the value`() = runTest {
        keyValueStore.putString("username", "davrukin")

        val value = keyValueStore.getString("username")

        assertEquals("davrukin", value)
    }

    @Test
    fun `putInt then getInt round-trips the value`() = runTest {
        keyValueStore.putInt("count", 42)

        val value = keyValueStore.getInt("count")

        assertEquals(42, value)
    }

    @Test
    fun `remove clears a previously stored string`() = runTest {
        keyValueStore.putString("username", "davrukin")

        keyValueStore.remove("username")

        assertEquals("fallback", keyValueStore.getString("username", default = "fallback"))
    }

    @Test
    fun `observeString emits the default then each written value`() = runTest {
        keyValueStore.observeString("watched", default = "none").test {
            assertEquals("none", awaitItem())

            keyValueStore.putString("watched", "first")
            assertEquals("first", awaitItem())

            keyValueStore.putString("watched", "second")
            assertEquals("second", awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clear removes every stored value`() = runTest {
        keyValueStore.putString("username", "davrukin")
        keyValueStore.putInt("count", 42)

        keyValueStore.clear()

        assertEquals("", keyValueStore.getString("username"))
        assertEquals(0, keyValueStore.getInt("count"))
    }
}
