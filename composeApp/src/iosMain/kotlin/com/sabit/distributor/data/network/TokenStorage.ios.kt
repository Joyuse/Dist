package com.sabit.distributor.data.network

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.Foundation.NSUserDefaults

private const val TOKEN_KEY = "bearer_token"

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
}

actual fun createTokenStorage(): TokenStorage = IosTokenStorage()