package com.sabit.distributor.data.network

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.Foundation.NSUserDefaults

private const val TOKEN_KEY = "bearer_token"
private const val CUSTOMER_GUID_KEY = "customer_guid"

private class IosTokenStorage : TokenStorage {

    private val defaults = NSUserDefaults.standardUserDefaults
    private val _token = MutableStateFlow(defaults.stringForKey(TOKEN_KEY))

    override val token: Flow<String?> = _token.asStateFlow()

    override suspend fun get(): String? = defaults.stringForKey(TOKEN_KEY)

    override suspend fun save(token: String) {
        defaults.setObject(token, TOKEN_KEY)
        defaults.synchronize()
        _token.value = token
    }

    override suspend fun clear() {
        defaults.removeObjectForKey(TOKEN_KEY)
        defaults.synchronize()
        _token.value = null
    }

    override suspend fun getCustomerGuid(): String? =
        defaults.stringForKey(CUSTOMER_GUID_KEY)

    override suspend fun saveCustomerGuid(guid: String) {
        defaults.setObject(guid, CUSTOMER_GUID_KEY)
        defaults.synchronize()
    }

    override suspend fun clearCustomerGuid() {
        defaults.removeObjectForKey(CUSTOMER_GUID_KEY)
        defaults.synchronize()
    }
}

actual fun createTokenStorage(): TokenStorage = IosTokenStorage()