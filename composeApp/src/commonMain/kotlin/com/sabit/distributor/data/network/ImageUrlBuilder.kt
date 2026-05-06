package com.sabit.distributor.data.network

/**
 * Строит абсолютный URL картинки товара по относительному пути из API.
 * 1С отдаёт пути вида "/files/products/123.jpg" — клеим к base URL.
 * Если поле пустое или уже абсолютное — возвращаем как есть.
 */
object ImageUrlBuilder {
    fun build(raw: String?): String? {
        val s = raw?.trim().orEmpty()
        if (s.isEmpty()) return null
        if (s.startsWith("http://", ignoreCase = true) ||
            s.startsWith("https://", ignoreCase = true)
        ) return s

        val base = ApiConfig.BASE_URL.trimEnd('/')
        val path = if (s.startsWith("/")) s else "/$s"
        return base + path
    }
}