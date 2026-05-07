package com.sabit.distributor.data.network

import kotlin.random.Random

/** Генерация RFC 4122 версии 4 guid в нижнем регистре. KMP-совместимо. */
object Uuid {
    fun random(): String {
        val bytes = ByteArray(16).also { Random.nextBytes(it) }
        // Версия 4
        bytes[6] = ((bytes[6].toInt() and 0x0F) or 0x40).toByte()
        // Вариант RFC 4122
        bytes[8] = ((bytes[8].toInt() and 0x3F) or 0x80).toByte()

        val hex = bytes.joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') }
        return buildString(36) {
            append(hex, 0, 8); append('-')
            append(hex, 8, 12); append('-')
            append(hex, 12, 16); append('-')
            append(hex, 16, 20); append('-')
            append(hex, 20, 32)
        }
    }
}