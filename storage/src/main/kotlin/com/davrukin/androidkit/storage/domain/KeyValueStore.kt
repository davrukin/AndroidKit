package com.davrukin.androidkit.storage.domain

import kotlinx.coroutines.flow.Flow

/**
 * A typed key-value store. Obtain an instance via `AndroidKitStorage.createKeyValueStore`.
 */
interface KeyValueStore {

    suspend fun getString(key: String, default: String = ""): String

    fun observeString(key: String, default: String = ""): Flow<String>

    suspend fun putString(key: String, value: String)

    suspend fun getInt(key: String, default: Int = 0): Int

    fun observeInt(key: String, default: Int = 0): Flow<Int>

    suspend fun putInt(key: String, value: Int)

    suspend fun getLong(key: String, default: Long = 0L): Long

    fun observeLong(key: String, default: Long = 0L): Flow<Long>

    suspend fun putLong(key: String, value: Long)

    suspend fun getBoolean(key: String, default: Boolean = false): Boolean

    fun observeBoolean(key: String, default: Boolean = false): Flow<Boolean>

    suspend fun putBoolean(key: String, value: Boolean)

    suspend fun remove(key: String)

    suspend fun clear()
}
