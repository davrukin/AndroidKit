package com.davrukin.androidkit.appdi

import android.content.Context
import com.davrukin.androidkit.storage.AndroidKitStorage
import com.davrukin.androidkit.storage.domain.KeyValueStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {

    @Provides
    @Singleton
    fun provideKeyValueStore(@ApplicationContext context: Context): KeyValueStore {
        return AndroidKitStorage.createKeyValueStore(context = context, name = "androidkit_sample")
    }
}
