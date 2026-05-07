package com.sabit.distributor.data.network

import kotlinx.coroutines.flow.Flow

/**
 * Хранилище bearer-токена и guid покупателя. KMP-абстракция:
 *  - Android: DataStore Preferences
 *  - iOS: NSUserDefaults
 *
 * Logout не предусмотрен — токен живёт между запусками,
 * пока не будет перезаписан новым (например, при сканировании нового QR).
 */
interface TokenStorage {
    val token: Flow<String?>
    suspend fun get(): String?
    suspend fun save(token: String)
    suspend fun clear()

    /** Guid покупателя. Сохраняется вместе с токеном (сейчас — DEV-константой). */
    suspend fun getCustomerGuid(): String?
    suspend fun saveCustomerGuid(guid: String)
    suspend fun clearCustomerGuid()
}

expect fun createTokenStorage(): TokenStorage