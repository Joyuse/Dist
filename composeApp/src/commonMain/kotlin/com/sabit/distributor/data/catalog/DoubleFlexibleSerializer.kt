package com.sabit.distributor.data.catalog

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull

/**
 * 1С отдаёт числа строкой ("47.80", "106.000"). Этот сериализатор
 * принимает и строку, и нативный Number, а пишет всегда как Double.
 */
object DoubleFlexibleSerializer : KSerializer<Double> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("DoubleFlexible", PrimitiveKind.DOUBLE)

    override fun deserialize(decoder: Decoder): Double {
        val jd = decoder as? JsonDecoder
            ?: return decoder.decodeDouble()
        val el = jd.decodeJsonElement() as? JsonPrimitive
            ?: return 0.0
        // Сначала пытаемся как число
        el.doubleOrNull?.let { return it }
        el.longOrNull?.let { return it.toDouble() }
        // Потом как строка
        return el.content.replace(',', '.').trim().toDoubleOrNull() ?: 0.0
    }

    override fun serialize(encoder: Encoder, value: Double) {
        encoder.encodeDouble(value)
    }
}