package com.sabit.distributor.data.catalog

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    @SerialName("guid") val guid: String,
    @SerialName("parent") val parent: String? = null,
    @SerialName("name") val name: String,
    @SerialName("image") val image: String? = null,

    @SerialName("isGroup")
    @Serializable(with = BoolFlexibleSerializer::class)
    val isGroup: Boolean,

    @SerialName("isWeight")
    @Serializable(with = BoolFlexibleSerializer::class)
    val isWeight: Boolean,

    @SerialName("deleted")
    @Serializable(with = BoolFlexibleSerializer::class)
    val deleted: Boolean,

    @SerialName("price")
    @Serializable(with = DoubleFlexibleSerializer::class)
    val price: Double = 0.0,

    @SerialName("quantity")
    @Serializable(with = DoubleFlexibleSerializer::class)
    val quantity: Double = 0.0,
)