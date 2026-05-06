package com.sabit.distributor.data.auth

import com.sabit.distributor.data.api.ApiService
import com.sabit.distributor.data.network.TokenStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val api: ApiService,
    private val tokenStorage: TokenStorage
) {
    /** Поток состояния авторизации — для splash/router. */
    val isAuthorized: Flow<Boolean> = tokenStorage.token.map { !it.isNullOrBlank() }

    suspend fun isAuthorizedNow(): Boolean = !tokenStorage.get().isNullOrBlank()

    /**
     * Вход по QR. Сейчас на бэке эндпоинта может ещё не быть —
     * если получите ошибку, временно подставьте фейковый токен через [saveTokenManually].
     */
    suspend fun loginByQr(qrCode: String): Result<Unit> = runCatching {
        val response = api.loginByQr(qrCode)
        tokenStorage.save(response.token)
    }

    /** Временный метод — для дев-режима, пока нет реального QR-эндпоинта. */
    suspend fun saveTokenManually(token: String) {
        tokenStorage.save(token)
    }
}