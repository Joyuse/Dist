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