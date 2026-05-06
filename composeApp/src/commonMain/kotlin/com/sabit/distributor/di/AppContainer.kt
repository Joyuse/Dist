package com.sabit.distributor.di

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.sabit.distributor.data.api.ApiService
import com.sabit.distributor.data.auth.AuthRepository
import com.sabit.distributor.data.catalog.CatalogRepository
import com.sabit.distributor.data.network.HttpClientProvider
import com.sabit.distributor.data.network.TokenStorage
import com.sabit.distributor.data.network.createTokenStorage
import com.sabit.distributor.data.order.OrderRepository

/**
 * Простой DI-контейнер. Один экземпляр на всё приложение.
 * Создаётся в App() через remember { AppContainer(...) }.
 */
class AppContainer(platformContext: PlatformContext) {

    val tokenStorage: TokenStorage = createTokenStorage()

    private val httpClientProvider = HttpClientProvider(tokenStorage)

    private val apiService = ApiService(httpClientProvider.client)

    val authRepository = AuthRepository(apiService, tokenStorage)
    val catalogRepository = CatalogRepository(apiService)
    val orderRepository = OrderRepository(apiService)

    /**
     * ImageLoader для Coil 3. Использует ТОТ ЖЕ HttpClient,
     * что и API — экономим соединения и переиспользуем настройки таймаутов/логирования.
     */
    val imageLoader: ImageLoader = ImageLoader.Builder(platformContext)
        .components {
            add(KtorNetworkFetcherFactory(httpClient = httpClientProvider.client))
        }
        .crossfade(true)
        .build()
}