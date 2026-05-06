package com.sabit.distributor.ui.catalog

import com.sabit.distributor.ui.viewmodel.Qty

/** Шаг изменения для весовых товаров (грамм). */
const val WEIGHT_STEP_GRAMS = 100

/** Возвращает текущее число (штуки или граммы) или 0. */
fun Qty?.amount(): Int = when (this) {
    is Qty.Pieces -> value
    is Qty.Grams -> value
    null -> 0
}

/** Подпись количества для UI: "3 шт" или "700 г". */
fun Qty?.label(): String = when (this) {
    is Qty.Pieces -> "${value} шт"
    is Qty.Grams -> "${value} г"
    null -> "0"
}

/** Шаг изменения по типу товара. */
fun stepFor(isWeight: Boolean): Int = if (isWeight) WEIGHT_STEP_GRAMS else 1

/** Единица измерения для подписи в строке товара. */
fun unitLabel(isWeight: Boolean): String = if (isWeight) "кг" else "шт"

/**
 * Максимально возможное значение Qty по остатку.
 * Для штучного — целое quantity.
 * Для весового — quantity (кг) → граммы, округляем вниз до шага 100.
 */
fun maxQtyValue(isWeight: Boolean, quantity: Double): Int {
    if (quantity <= 0.0) return 0
    return if (isWeight) {
        val grams = (quantity * 1000).toInt()
        (grams / WEIGHT_STEP_GRAMS) * WEIGHT_STEP_GRAMS
    } else {
        quantity.toInt()
    }
}

/** "47,80 ₽ / шт" или "120,00 ₽ / кг". */
fun priceLabel(price: Double, isWeight: Boolean): String {
    val unit = unitLabel(isWeight)
    return "${formatRub(price)} / $unit"
}

/** "В наличии: 106 шт" или "В наличии: 2.5 кг". */
fun stockLabel(quantity: Double, isWeight: Boolean): String {
    val unit = unitLabel(isWeight)
    val text = if (isWeight) {
        // Округлим до сотых, без лишних нулей
        val rounded = (quantity * 100).toLong() / 100.0
        if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString()
        else rounded.toString()
    } else {
        quantity.toInt().toString()
    }
    return "В наличии: $text $unit"
}

/** Форматтер цены: 1234.5 → "1 234,50 ₽". */
fun formatRub(price: Double): String {
    val cents = (price * 100 + if (price >= 0) 0.5 else -0.5).toLong()
    val whole = cents / 100
    val frac = (cents % 100).let { if (it < 0) -it else it }
    val wholeStr = whole.toString()
        .let { if (it.startsWith("-")) it.drop(1) else it }
        .reversed()
        .chunked(3)
        .joinToString(" ")
        .reversed()
    val sign = if (whole < 0) "-" else ""
    return "$sign$wholeStr,${frac.toString().padStart(2, '0')} ₽"
}