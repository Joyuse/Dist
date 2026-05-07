package com.sabit.distributor.data.api

import com.sabit.distributor.data.catalog.ProductDto
import com.sabit.distributor.data.network.ApiConfig
import com.sabit.distributor.data.network.AppError
import com.sabit.distributor.data.network.NetworkException
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginQrRequest(@SerialName("qr") val qr: String)

@Serializable
data class LoginQrResponse(@SerialName("token") val token: String)

@Serializable
data class OrderRequest(
    @SerialName("guid") val guid: String,
    @SerialName("date") val date: String,
    @SerialName("customer") val customer: String,
    @SerialName("comment") val comment: String,
    @SerialName("products") val products: List<OrderProductDto>
)

@Serializable
data class OrderProductDto(
    @SerialName("guid") val guid: String,
    @SerialName("count") val count: Double,
    @SerialName("price") val price: Double
)
@Serializable
data class OrderResponse(
    @SerialName("orderId") val orderId: String,
    @SerialName("status") val status: String
)

@Serializable
data class OrderStatusDto(
    @SerialName("orderId") val orderId: String,
    @SerialName("status") val status: String,           // "pending" | "processing" | "ready" | "done"
    @SerialName("updatedAt") val updatedAt: String? = null
)

class ApiService(private val client: HttpClient) {

    private fun url(path: String) = "${ApiConfig.BASE_URL}$path"

    suspend fun loginByQr(qrCode: String): LoginQrResponse = safeCall {
        client.post(url(ApiConfig.EP_LOGIN_QR)) {
            contentType(ContentType.Application.Json)
            setBody(LoginQrRequest(qrCode))
        }.body()
    }

    suspend fun getProducts(): List<ProductDto> = safeCall {
        client.get(url(ApiConfig.EP_PRODUCTS)).body()
    }

    suspend fun submitOrder(request: OrderRequest): Unit = safeCall {
        client.post(url(ApiConfig.EP_ORDERS)) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        // тело не читаем — на успех приходит пустой 200, на ошибку safeCall сам бросит NetworkException
    }

    suspend fun getOrderStatus(orderId: String): OrderStatusDto = safeCall {
        client.get(url("${ApiConfig.EP_ORDERS}$orderId")).body()
    }

    /**
     * Преобразует низкоуровневые исключения Ktor в наш доменный NetworkException.
     */
    private suspend inline fun <T> safeCall(block: () -> T): T {
        return try {
            block()
        } catch (e: HttpRequestTimeoutException) {
            throw NetworkException(AppError.Network.Timeout, e)
        } catch (e: ClientRequestException) {
            val code = e.response.status.value
            if (e.response.status == HttpStatusCode.Unauthorized) {
                throw NetworkException(AppError.Network.Unauthorized, e)
            }
            throw NetworkException(AppError.Network.Http(code, e.message), e)
        } catch (e: ServerResponseException) {
            throw NetworkException(
                AppError.Network.Http(e.response.status.value, e.message), e
            )
        } catch (e: ResponseException) {
            throw NetworkException(
                AppError.Network.Http(e.response.status.value, e.message), e
            )
        } catch (e: Exception) {
            throw NetworkException(AppError.Network.Unknown(e.message), e)
        }
    }
}