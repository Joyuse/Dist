package com.sabit.distributor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabit.distributor.data.api.OrderProductDto
import com.sabit.distributor.data.api.OrderRequest
import com.sabit.distributor.data.auth.AuthRepository
import com.sabit.distributor.data.catalog.ProductDto
import com.sabit.distributor.data.network.ApiConfig
import com.sabit.distributor.data.network.NetworkException
import com.sabit.distributor.data.network.Uuid
import com.sabit.distributor.data.network.nowAsOrderDateString
import com.sabit.distributor.data.network.toUserMessage
import com.sabit.distributor.data.order.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderItemUi(
    val productGuid: String,
    val name: String,
    val isWeight: Boolean,
    val image: String?,
    val price: Double,
    val qty: Qty
)

data class OrderState(
    val items: List<OrderItemUi> = emptyList(),
    val comment: String = "",
    val isSending: Boolean = false,
    val error: String? = null,
    val submittedOk: Boolean = false
)

class OrderViewModel(
    private val repo: OrderRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OrderState())
    val state = _state.asStateFlow()

    /** Перед открытием экрана заказа — собираем список из текущего каталога. */
    fun prepareFrom(items: List<ProductDto>, qtyById: Map<String, Qty>) {
        val orderItems = items
            .filter { !it.isGroup && qtyById[it.guid] != null }
            .map { p ->
                OrderItemUi(
                    productGuid = p.guid,
                    name = p.name,
                    isWeight = p.isWeight,
                    image = p.image,
                    price = p.price,
                    qty = qtyById[p.guid]!!
                )
            }
        _state.update {
            OrderState(items = orderItems)
        }
    }

    fun setComment(text: String) {
        _state.update { it.copy(comment = text) }
    }

    fun submit() {
        val s = _state.value
        if (s.items.isEmpty() || s.isSending) return

        viewModelScope.launch {
            _state.update { it.copy(isSending = true, error = null) }

            val customer = authRepository.getCustomerGuid()
                ?: ApiConfig.DEV_CUSTOMER_GUID

            val products = s.items.map { item ->
                val count: Double = when (val q = item.qty) {
                    is Qty.Pieces -> q.value.toDouble()
                    is Qty.Grams -> q.value / 1000.0
                }
                OrderProductDto(
                    guid = item.productGuid,
                    count = count,
                    price = item.price
                )
            }

            val request = OrderRequest(
                guid = Uuid.random(),
                date = nowAsOrderDateString(),
                customer = customer,
                comment = s.comment,
                products = products
            )

            repo.submit(request)
                .onSuccess {
                    _state.update { it.copy(isSending = false, submittedOk = true) }
                }
                .onFailure { e ->
                    val msg = (e as? NetworkException)?.networkError?.toUserMessage()
                        ?: "Ошибка отправки: ${e.message ?: "неизвестная"}"
                    _state.update { it.copy(isSending = false, error = msg) }
                }
        }
    }

    fun reset() {
        _state.update { OrderState() }
    }
}