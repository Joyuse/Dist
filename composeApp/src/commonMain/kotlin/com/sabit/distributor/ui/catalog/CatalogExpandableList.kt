package com.sabit.distributor.ui.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sabit.distributor.data.catalog.CatalogRow
import com.sabit.distributor.ui.viewmodel.Qty

/**
 * Плоский список строк каталога (группы + товары).
 * Корневые группы (level == 0) — отдельные Card.
 * Подгруппы и товары рисуются отступом (level * 16dp).
 *
 * rows — результат flattenForUi(buildCatalogTree(items), expandedIds).
 */
@Composable
fun CatalogList(
    rows: List<CatalogRow>,
    qtyById: Map<String, Qty>,
    onToggleGroup: (String) -> Unit,
    onSetQty: (productId: String, isWeight: Boolean, newValue: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Группируем строки по корневым "блокам": каждая Group level==0 открывает блок,
    // в него попадают все следующие строки до следующей группы level==0.
    val blocks = remember(rows) { splitByRootGroups(rows) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        blocks.forEach { block ->
            val first = block.firstOrNull() ?: return@forEach
            if (first is CatalogRow.Group && first.level == 0) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        block.forEachIndexed { index, row ->
                            RenderRow(
                                row = row,
                                qtyById = qtyById,
                                onToggleGroup = onToggleGroup,
                                onSetQty = onSetQty
                            )
                            // Разделитель между двумя соседними товарами одного уровня
                            val next = block.getOrNull(index + 1)
                            if (row is CatalogRow.Product &&
                                next is CatalogRow.Product &&
                                row.level == next.level
                            ) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = (16 + row.level * 16).dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Корневой товар без группы — заворачиваем в свою Card.
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        block.forEach { row ->
                            RenderRow(
                                row = row,
                                qtyById = qtyById,
                                onToggleGroup = onToggleGroup,
                                onSetQty = onSetQty
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Делит плоский список на блоки, начинающиеся с корневой группы (level==0). */
private fun splitByRootGroups(rows: List<CatalogRow>): List<List<CatalogRow>> {
    if (rows.isEmpty()) return emptyList()
    val out = mutableListOf<MutableList<CatalogRow>>()
    var current: MutableList<CatalogRow>? = null

    for (row in rows) {
        val isRoot = row.level == 0
        if (isRoot) {
            current = mutableListOf(row)
            out += current
        } else {
            // Если по какой-то причине пришёл вложенный без корня — кладём в новый блок.
            if (current == null) {
                current = mutableListOf(row)
                out += current
            } else {
                current.add(row)
            }
        }
    }
    return out
}

@Composable
private fun RenderRow(
    row: CatalogRow,
    qtyById: Map<String, Qty>,
    onToggleGroup: (String) -> Unit,
    onSetQty: (productId: String, isWeight: Boolean, newValue: Int) -> Unit
) {
    when (row) {
        is CatalogRow.Group -> GroupHeader(row = row, onToggle = { onToggleGroup(row.id) })
        is CatalogRow.Product -> {
            val qty = qtyById[row.id]
            val current = qty.amount()
            val max = maxQtyValue(row.isWeight, row.quantity)
            val step = stepFor(row.isWeight)
            val canIncrement = current + step <= max

            ProductRow(
                row = row,
                qty = qty,
                canIncrement = canIncrement,
                onIncrement = {
                    onSetQty(row.id, row.isWeight, (current + step).coerceAtMost(max))
                },
                onDecrement = {
                    onSetQty(row.id, row.isWeight, (current - step).coerceAtLeast(0))
                }
            )
        }
    }
}

@Composable
private fun GroupHeader(
    row: CatalogRow.Group,
    onToggle: () -> Unit
) {
    val isRoot = row.level == 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(
                start = (16 + row.level * 16).dp,
                end = 16.dp,
                top = 14.dp,
                bottom = 14.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (row.expanded) "▾" else "▸",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = row.name,
            style = if (isRoot) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        if (row.childrenCount > 0) {
            Text(
                text = row.childrenCount.toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
    if (isRoot && row.expanded) HorizontalDivider()
}

@Composable
private fun ProductRow(
    row: CatalogRow.Product,
    qty: Qty?,
    canIncrement: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = (16 + row.level * 16).dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ProductThumb(rawUrl = row.image, size = 88.dp)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Название (до 2 строк)
            Text(
                text = row.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Цена за единицу
            Text(
                text = priceLabel(row.price, row.isWeight),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            // Остаток
            Text(
                text = stockLabel(row.quantity, row.isWeight),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            // Степпер на всю ширину снизу
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QtyStepper(
                    qtyLabel = qty.label(),
                    canDecrement = qty.amount() > 0,
                    canIncrement = canIncrement,
                    onDecrement = onDecrement,
                    onIncrement = onIncrement
                )
            }
        }
    }
}

// remember нужен — добавляем импорт здесь, чтобы не путать сверху
@Composable
private fun <T> remember(key: Any?, calc: () -> T): T =
    androidx.compose.runtime.remember(key) { calc() }