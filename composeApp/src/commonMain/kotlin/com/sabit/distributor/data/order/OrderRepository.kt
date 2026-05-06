package com.sabit.distributor.data.order

import com.sabit.distributor.data.api.ApiService
import com.sabit.distributor.data.api.OrderItemDto
import com.sabit.distributor.data.api.OrderRequest
import com.sabit.distributor.data.api.OrderResponse
import com.sabit.distributor.data.api.OrderStatusDto

class OrderRepository(private val api: ApiService) {

    suspend fun submit(items: List<OrderItemDto>): Result<OrderResponse> = runCatching {
        api.submitOrder(OrderRequest(items))
    }

    suspend fun getStatus(orderId: String): Result<OrderStatusDto> = runCatching {
        api.getOrderStatus(orderId)
    }
}