package com.sabit.distributor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabit.distributor.data.catalog.CatalogRepository
import com.sabit.distributor.data.catalog.ProductDto
import com.sabit.distributor.data.network.NetworkException
import com.sabit.distributor.data.network.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface Qty {
    data class Pieces(val value: Int) : Qty
    data class Grams(val value: Int) : Qty
}

data class CatalogState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val items: List<ProductDto> = emptyList(),
    val expandedIds: Set<String> = emptySet(),
    val qtyById: Map<String, Qty> = emptyMap()
)

class CatalogViewModel(
    private val repo: CatalogRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CatalogState())
    val state = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            repo.getProducts()
                .onSuccess { list ->
                    _state.update { it.copy(isLoading = false, items = list) }
                }
                .onFailure { e ->
                    val msg = (e as? NetworkException)?.networkError?.toUserMessage()
                        ?: "Ошибка: ${e.message ?: "неизвестная"}"
                    _state.update { it.copy(isLoading = false, error = msg) }
                }
        }
    }

    fun refresh() = load()

    fun toggleGroup(groupId: String) {
        _state.update { st ->
            val set = st.expandedIds
            st.copy(expandedIds = if (groupId in set) set - groupId else set + groupId)
        }
    }

    fun setQty(productId: String, isWeight: Boolean, value: Int) {
        val v = value.coerceAtLeast(0)
        _state.update { st ->
            val newMap = if (v == 0) {
                st.qtyById - productId
            } else {
                val qty: Qty = if (isWeight) Qty.Grams(v) else Qty.Pieces(v)
                st.qtyById + (productId to qty)
            }
            st.copy(qtyById = newMap)
        }
    }

    fun getQty(productId: String): Int = when (val q = state.value.qtyById[productId]) {
        is Qty.Pieces -> q.value
        is Qty.Grams -> q.value
        else -> 0
    }

    /** Очистить весь заказ (например, после успешной отправки). */
    fun clearOrder() {
        _state.update { it.copy(qtyById = emptyMap()) }
    }
}