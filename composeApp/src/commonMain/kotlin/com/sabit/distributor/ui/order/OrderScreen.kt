package com.sabit.distributor.ui.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sabit.distributor.ui.viewmodel.CatalogViewModel
import com.sabit.distributor.ui.viewmodel.OrderViewModel

@Composable
fun OrderScreen(
    catalogVm: CatalogViewModel,
    orderVm: OrderViewModel,
    onBack: () -> Unit,
    onOrderSubmitted: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Order (заглушка) — будет в Части 3.3")
        Button(onClick = onBack) { Text("Назад в каталог") }
        Button(onClick = onOrderSubmitted) { Text("Отправить (имитация)") }
    }
}