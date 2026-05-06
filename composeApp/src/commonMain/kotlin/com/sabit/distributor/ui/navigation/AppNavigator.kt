package com.sabit.distributor.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import com.sabit.distributor.di.AppContainer
import com.sabit.distributor.ui.catalog.CatalogScreen
import com.sabit.distributor.ui.login.LoginScreen
import com.sabit.distributor.ui.order.OrderScreen
import com.sabit.distributor.ui.orderstatus.OrderStatusScreen
import com.sabit.distributor.ui.splash.SplashScreen
import com.sabit.distributor.ui.viewmodel.CatalogViewModel
import com.sabit.distributor.ui.viewmodel.LoginViewModel
import com.sabit.distributor.ui.viewmodel.OrderViewModel

sealed interface Screen {
    data object Splash : Screen
    data object Login : Screen
    data object Catalog : Screen
    data object Order : Screen
    data object OrderStatus : Screen
}

@Composable
fun AppNavigator(container: AppContainer) {
    var screen by remember { mutableStateOf<Screen>(Screen.Splash) }

    // Создаём ViewModel'и один раз на всё время жизни навигатора.
    // CatalogViewModel живёт долго, потому что qty (заказ) собирается в нём.
    val loginVm = remember { LoginViewModel(container.authRepository) }
    val catalogVm = remember { CatalogViewModel(container.catalogRepository) }
    val orderVm = remember { OrderViewModel(container.orderRepository) }

    when (screen) {
        Screen.Splash -> SplashScreen(
            authRepository = container.authRepository,
            onAuthorized = { screen = Screen.Catalog },
            onUnauthorized = { screen = Screen.Login }
        )

        Screen.Login -> {
            // Когда LoginViewModel сообщит, что пользователь авторизован — переходим в каталог.
            val state by loginVm.state.collectAsState()
            LaunchedEffect(state.authorized) {
                if (state.authorized) {
                    screen = Screen.Catalog
                }
            }
            LoginScreen(vm = loginVm)
        }

        Screen.Catalog -> CatalogScreen(
            vm = catalogVm,
            onGoToOrder = { screen = Screen.Order },
        )

        Screen.Order -> OrderScreen(
            catalogVm = catalogVm,
            orderVm = orderVm,
            onBack = { screen = Screen.Catalog },
            onOrderSubmitted = { screen = Screen.OrderStatus }
        )

        Screen.OrderStatus -> OrderStatusScreen(
            orderVm = orderVm,
            onBackToCatalog = {
                catalogVm.clearOrder()
                orderVm.reset()
                screen = Screen.Catalog
            }
        )
    }
}