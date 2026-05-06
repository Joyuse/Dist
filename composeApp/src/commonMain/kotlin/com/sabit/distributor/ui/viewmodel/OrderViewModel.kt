package com.sabit.distributor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabit.distributor.data.api.OrderItemDto
import com.sabit.distributor.data.network.NetworkException
import com.sabit.distributor.data.network.toUserMessage
import com.sabit.distributor.data.order.OrderRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class OrderStatusUi(val title: String) {
    Pending("Ожидает"),
    Processing("В обработке"),
    Ready("Готов"),
    Done("Выдан"),
    Unknown("Неизвестно");

    companion object {
        fun fromApi(raw: String?): OrderStatusUi = when (raw?.lowercase()) {
            "pending" -> Pending
            "processing" -> Processing
            "ready" -> Ready
            "done" -> Done
            else -> Unknown
        }
    }
}

data class OrderUiState(
    val isSubmitting: Boolean = false,
    val isPollingStatus: Boolean = false,
    val orderId: String? = null,
    val status: OrderStatusUi? = null,
    val error: String? = null
)

class OrderViewModel(
    private val repo: OrderRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OrderUiState())
    val state = _state.asStateFlow()

    private var pollJob: Job? = null

    /**
     * Отправить заказ на сервер. После успешной отправки автоматически
     * запускает polling статуса.
     */
    fun submit(items: List<OrderItemDto>) {
        if (items.isEmpty()) {
            _state.update { it.copy(error = "Заказ пуст") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }

            repo.submit(items)
                .onSuccess { response ->
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            orderId = response.orderId,
                            status = OrderStatusUi.fromApi(response.status)
                        )
                    }
                    startStatusPolling(response.orderId)
                }
                .onFailure { e ->
                    val msg = (e as? NetworkException)?.networkError?.toUserMessage()
                        ?: "Ошибка: ${e.message ?: "неизвестная"}"
                    _state.update { it.copy(isSubmitting = false, error = msg) }
                }
        }
    }

    /**
     * Polling статуса заказа раз в 5 секунд. Останавливается, когда
     * заказ перешёл в финальное состояние (Done) или ViewModel очищается.
     */
    private fun startStatusPolling(orderId: String) {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            _state.update { it.copy(isPollingStatus = true) }
            while (true) {
                repo.getStatus(orderId)
                    .onSuccess { dto ->
                        val newStatus = OrderStatusUi.fromApi(dto.status)
                        _state.update { it.copy(status = newStatus) }
                        if (newStatus == OrderStatusUi.Done) return@launch
                    }
                    .onFailure { e ->
                        // Не прерываем polling из-за временной ошибки сети
                        val msg = (e as? NetworkException)?.networkError?.toUserMessage()
                            ?: e.message
                        _state.update { it.copy(error = msg) }
                    }
                delay(5_000)
            }
        }
    }

    fun stopPolling() {
        pollJob?.cancel()
        pollJob = null
        _state.update { it.copy(isPollingStatus = false) }
    }

    /** Сбросить состояние, чтобы можно было оформить новый заказ. */
    fun reset() {
        stopPolling()
        _state.value = OrderUiState()
    }

    override fun onCleared() {
        super.onCleared()
        pollJob?.cancel()
    }
}