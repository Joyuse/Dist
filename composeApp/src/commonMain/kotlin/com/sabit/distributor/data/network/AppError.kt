package com.sabit.distributor.data.network

sealed class AppError {
    sealed class Network : AppError() {
        data object Timeout : Network()
        data object NoConnection : Network()
        data object Unauthorized : Network()
        data class Http(val code: Int, val message: String?) : Network()
        data class Unknown(val message: String?) : Network()
    }
}

typealias NetworkError = AppError.Network

class NetworkException(
    val networkError: NetworkError,
    cause: Throwable? = null
) : Exception(networkError.toString(), cause)

fun AppError.Network.toUserMessage(): String = when (this) {
    AppError.Network.Timeout -> "Не удалось подключиться к серверу. Проверьте сеть."
    AppError.Network.NoConnection -> "Нет подключения к интернету."
    AppError.Network.Unauthorized -> "Сессия истекла. Отсканируйте QR заново."
    is AppError.Network.Http -> "Ошибка сервера ($code): ${message ?: "без сообщения"}"
    is AppError.Network.Unknown -> "Неизвестная ошибка: ${message ?: "без сообщения"}"
}