package com.sabit.distributor.data.network

import io.ktor.client.HttpClient

/**
 * Singleton-обёртка. Один HTTP-клиент на всё приложение.
 * Используется и API-сервисом, и Coil 3 для загрузки картинок.
 */
class HttpClientProvider(tokenStorage: TokenStorage) {
    val client: HttpClient = buildHttpClient(tokenStorage)
}