package com.sabit.distributor.ui.catalog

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

@Composable
fun CatalogScreen(
    vm: CatalogViewModel,
    onOpenOrder: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Catalog (заглушка) — будет в Части 3.2")
        Button(onClick = onOpenOrder) { Text("Открыть заказ") }
    }
}