package com.sabit.distributor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabit.distributor.data.auth.AuthRepository
import com.sabit.distributor.data.network.NetworkException
import com.sabit.distributor.data.network.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginState(
    val qrInput: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val authorized: Boolean = false
)

sealed interface LoginEffect {
    data object LoginSuccess : LoginEffect
}

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    init {
        // Если токен уже сохранён — сразу считаем пользователя авторизованным.
        viewModelScope.launch {
            val authorized = authRepository.isAuthorizedNow()
            _state.update { it.copy(authorized = authorized) }
        }
    }

    fun onQrInputChange(value: String) {
        _state.update { it.copy(qrInput = value, error = null) }
    }

    /**
     * Логин по QR-коду. Сейчас бэк может ещё не поддерживать — тогда
     * получите ошибку. Для дев-режима используйте saveDevToken().
     */
    fun submitQr() {
        val qr = state.value.qrInput.trim()
        if (qr.isBlank()) {
            _state.update { it.copy(error = "Введите/отсканируйте QR-код") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            authRepository.loginByQr(qr)
                .onSuccess {
                    _state.update {
                        it.copy(isLoading = false, authorized = true)
                    }
                }
                .onFailure { e ->
                    val msg = (e as? NetworkException)?.networkError?.toUserMessage()
                        ?: "Ошибка: ${e.message ?: "неизвестная"}"
                    _state.update { it.copy(isLoading = false, error = msg) }
                }
        }
    }

    /**
     * Дев-режим: сохранить токен вручную, минуя реальный QR-эндпоинт.
     * Удалите этот метод, когда бэк начнёт выдавать токены по QR.
     */
    fun saveDevToken(token: String) {
        viewModelScope.launch {
            authRepository.saveTokenManually(token)
            _state.update { it.copy(authorized = true) }
        }
    }
}