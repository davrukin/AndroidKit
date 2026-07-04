package com.davrukin.androidkit.storage

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.davrukin.androidkit.storage.domain.KeyValueStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AndroidKitStorageTest {

    @Test
    fun `repeated createKeyValueStore calls with the same name return the same instance`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val first: KeyValueStore = AndroidKitStorage.createKeyValueStore(context, name = "memoized")
        val second: KeyValueStore = AndroidKitStorage.createKeyValueStore(context, name = "memoized")

        // Same instance, and usable - the second call must not construct a second DataStore for
        // the same file (which crashes with "multiple DataStores active for the same file").
        assertSame(first, second)
        first.putString("key", "value")
        assertEquals("value", second.getString("key"))
    }
}
