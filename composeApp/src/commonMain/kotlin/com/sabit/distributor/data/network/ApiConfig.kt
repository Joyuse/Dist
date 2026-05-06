package com.sabit.distributor.data.network

object ApiConfig {
    const val BASE_URL = "http://192.168.88.54:81"
    const val API_PATH = "/api"

    // эндпоинты
    const val EP_LOGIN_QR = "$API_PATH/auth/qr"     // POST { qr } -> { token } — заглушка под будущий API
    const val EP_PRODUCTS = "$API_PATH/products/"   // GET
    const val EP_ORDERS = "$API_PATH/orders/"       // POST + GET статус (на будущее)
}