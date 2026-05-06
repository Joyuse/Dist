package com.sabit.distributor.data.catalog

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

/**
 * Универсальный десериализатор Boolean из 1С API.
 * Принимает: true/false, 0/1, "0"/"1", "true"/"false".
 */
object BoolFlexibleSerializer : KSerializer<Boolean> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("BoolFlexible", PrimitiveKind.BOOLEAN)

    override fun deserialize(decoder: Decoder): Boolean {
        val jsonDecoder = decoder as? JsonDecoder ?: return decoder.decodeBoolean()
        val prim: JsonPrimitive = jsonDecoder.decodeJsonElement().jsonPrimitive

        prim.booleanOrNull?.let { return it }
        prim.intOrNull?.let { return it != 0 }

        val s = prim.content.trim()
        return when (s) {
            "1" -> true
            "0" -> false
            else -> s.equals("true", ignoreCase = true)
        }
    }

    override fun serialize(encoder: Encoder, value: Boolean) {
        encoder.encodeBoolean(value)
    }
}