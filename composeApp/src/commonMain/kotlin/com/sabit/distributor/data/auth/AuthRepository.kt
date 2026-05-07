package com.sabit.distributor.data.auth

import com.sabit.distributor.data.network.ApiConfig
import com.sabit.distributor.data.api.ApiService
import com.sabit.distributor.data.network.TokenStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val api: ApiService,
    private val tokenStorage: TokenStorage
) {
    val isAuthorized: Flow<Boolean> = tokenStorage.token.map { !it.isNullOrBlank() }

    suspend fun isAuthorizedNow(): Boolean = !tokenStorage.get().isNullOrBlank()

    suspend fun loginByQr(qrCode: String): Result<Unit> = runCatching {
        val response = api.loginByQr(qrCode)
        tokenStorage.save(response.token)
    }

    suspend fun saveTokenManually(token: String) {
        tokenStorage.save(token)
        // На дев-период: вместе с токеном кладём guid тестового покупателя.
        // Когда бэк начнёт выдавать guid по QR — заменить на guid из ответа.
        tokenStorage.saveCustomerGuid(ApiConfig.DEV_CUSTOMER_GUID)
    }

    /** Guid покупателя для отправки заказа. На дев-период — DEV_CUSTOMER_GUID. */
    suspend fun getCustomerGuid(): String? = tokenStorage.getCustomerGuid()
}