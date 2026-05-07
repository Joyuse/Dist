package com.sabit.distributor.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

    val loginVm = remember { LoginViewModel(container.authRepository) }
    val catalogVm = remember { CatalogViewModel(container.catalogRepository) }
    val orderVm = remember {
        OrderViewModel(container.orderRepository, container.authRepository)
    }

    when (screen) {
        Screen.Splash -> SplashScreen(
            authRepository = container.authRepository,
            onAuthorized = { screen = Screen.Catalog },
            onUnauthorized = { screen = Screen.Login }
        )

        Screen.Login -> {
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
            onGoToOrder = {
                // Перед переходом — подготавливаем заказ из текущего состояния каталога.
                val cat = catalogVm.state.value
                orderVm.prepareFrom(cat.items, cat.qtyById)
                screen = Screen.Order
            }
        )

        Screen.Order -> OrderScreen(
            vm = orderVm,
            onBack = { screen = Screen.Catalog },
            onSubmitted = { screen = Screen.OrderStatus }
        )

        Screen.OrderStatus -> OrderStatusScreen(
            onBackToCatalog = {
                catalogVm.clearOrder()
                orderVm.reset()
                screen = Screen.Catalog
            }
        )
    }
}