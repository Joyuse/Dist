package com.sabit.distributor.data.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json

/**
 * Платформенно создаёт HttpClient (OkHttp на Android, Darwin на iOS).
 */
expect fun httpClientEngineFactory(): HttpClient

/**
 * Общая конфигурация Ktor: JSON, логирование, таймауты, bearer-авторизация.
 * Bearer-токен берётся из TokenStorage, подставляется автоматически во все запросы.
 */
fun buildHttpClient(tokenStorage: TokenStorage): HttpClient {
    return httpClientEngineFactory().config {
        install(ContentNegotiation) { json(AppJson) }

        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println("HTTP: $message")
                }
            }
            level = LogLevel.INFO
        }

        install(HttpTimeout) {
            requestTimeoutMillis = 20_000
            connectTimeoutMillis = 10_000
            socketTimeoutMillis = 20_000
        }

        install(Auth) {
            bearer {
                loadTokens {
                    val t = tokenStorage.get()
                    if (t.isNullOrBlank()) null else BearerTokens(t, "")
                }
                // refreshTokens пока не нужен — backend не выдаёт refresh.
                // Когда появится — добавим сюда.
                sendWithoutRequest { request ->
                    // На /auth/qr ходим без токена; ко всему остальному — с токеном.
                    !request.url.buildString().contains("/auth/qr")
                }
            }
        }

        defaultRequest {
            header(HttpHeaders.Accept, "application/json")
        }
    }
}