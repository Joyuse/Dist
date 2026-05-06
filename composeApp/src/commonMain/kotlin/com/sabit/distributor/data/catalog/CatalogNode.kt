package com.sabit.distributor.data.catalog

data class CatalogNode(
    val item: ProductDto,
    val children: MutableList<CatalogNode> = mutableListOf()
)

sealed interface CatalogRow {
    val id: String
    val level: Int

    data class Group(
        override val id: String,
        val name: String,
        val childrenCount: Int,
        val expanded: Boolean,
        override val level: Int
    ) : CatalogRow

    data class Product(
        override val id: String,
        val name: String,
        val isWeight: Boolean,
        val image: String?,
        val price: Double,
        val quantity: Double,
        override val level: Int
    ) : CatalogRow
}

fun buildCatalogTree(raw: List<ProductDto>): List<CatalogNode> {
    val items = raw.filter { !it.deleted }
    val byId = items.associateBy { it.guid }
    val childrenByParent = items.groupBy { it.parent }

    fun buildNode(item: ProductDto): CatalogNode {
        val node = CatalogNode(item)
        val children = childrenByParent[item.guid].orEmpty()
            .sortedBy { it.name }
            .map { buildNode(it) }
        node.children += children
        return node
    }

    val roots = items.filter { it.parent == null || byId[it.parent] == null }
        .sortedBy { it.name }
        .map { buildNode(it) }

    return roots
}

fun flattenForUi(
    nodes: List<CatalogNode>,
    expandedIds: Set<String>,
    level: Int = 0
): List<CatalogRow> {
    val out = mutableListOf<CatalogRow>()
    for (node in nodes) {
        val i = node.item
        if (i.isGroup) {
            val expanded = i.guid in expandedIds
            out += CatalogRow.Group(
                id = i.guid,
                name = i.name,
                childrenCount = node.children.size,
                expanded = expanded,
                level = level
            )
            if (expanded) out += flattenForUi(node.children, expandedIds, level + 1)
        } else {
            out += CatalogRow.Product(
                id = i.guid,
                name = i.name,
                isWeight = i.isWeight,
                image = i.image,
                price = i.price,
                quantity = i.quantity,
                level = level
            )
        }
    }
    return out
}