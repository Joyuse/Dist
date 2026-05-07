package com.sabit.distributor.data.order

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OrderRequest(
    @SerialName("guid") val guid: String,
    @SerialName("date") val date: String,
    @SerialName("customer") val customer: String,
    @SerialName("comment") val comment: String,
    @SerialName("products") val products: List<OrderProduct>
)

@Serializable
data class OrderProduct(
    @SerialName("guid") val guid: String,
    @SerialName("count") val count: Double,
    @SerialName("price") val price: Double
)