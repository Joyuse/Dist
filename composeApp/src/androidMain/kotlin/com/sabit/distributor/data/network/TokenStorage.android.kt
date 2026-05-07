package com.sabit.distributor.data.network

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

private const val DATASTORE_FILE = "distributor_prefs.preferences_pb"

object AndroidTokenStorageInitializer {
    @Volatile
    internal var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }
}

private val tokenKey = stringPreferencesKey("bearer_token")
private val customerGuidKey = stringPreferencesKey("customer_guid")

private class AndroidTokenStorage(context: Context) : TokenStorage {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(
        scope = scope,
        produceFile = {
            context.filesDir.resolve(DATASTORE_FILE).absolutePath.toPath()
        }
    )

    override val token: Flow<String?> = dataStore.data.map { it[tokenKey] }

    override suspend fun get(): String? = token.first()

    override suspend fun save(token: String) {
        dataStore.edit { it[tokenKey] = token }
    }

    override suspend fun clear() {
        dataStore.edit { it.remove(tokenKey) }
    }

    override suspend fun getCustomerGuid(): String? =
        dataStore.data.map { it[customerGuidKey] }.first()

    override suspend fun saveCustomerGuid(guid: String) {
        dataStore.edit { it[customerGuidKey] = guid }
    }

    override suspend fun clearCustomerGuid() {
        dataStore.edit { it.remove(customerGuidKey) }
    }
}

actual fun createTokenStorage(): TokenStorage {
    val ctx = AndroidTokenStorageInitializer.appContext
        ?: error("AndroidTokenStorageInitializer.init(context) не был вызван. Сделайте это в Application или MainActivity.onCreate.")
    return AndroidTokenStorage(ctx)
}