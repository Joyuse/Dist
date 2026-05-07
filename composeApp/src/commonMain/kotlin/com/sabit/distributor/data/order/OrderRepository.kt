package com.sabit.distributor.data.order

import com.sabit.distributor.data.api.ApiService
import com.sabit.distributor.data.api.OrderRequest

class OrderRepository(private val api: ApiService) {
    suspend fun submit(request: OrderRequest): Result<Unit> = runCatching {
        api.submitOrder(request)
    }
}