package com.sabit.distributor.data.catalog

import com.sabit.distributor.data.api.ApiService
import com.sabit.distributor.data.network.AppError
import com.sabit.distributor.data.network.NetworkException

class CatalogRepository(private val api: ApiService) {
    suspend fun getProducts(): Result<List<ProductDto>> = runCatching {
        api.getProducts()
    }.recoverCatching { e ->
        if (e is NetworkException) throw e
        throw NetworkException(AppError.Network.Unknown(e.message), e)
    }
}