package com.sabit.distributor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import coil3.compose.LocalPlatformContext
import coil3.compose.setSingletonImageLoaderFactory
import com.sabit.distributor.di.AppContainer
@Composable
fun App() {
    val platformContext = LocalPlatformContext.current
    val container = remember { AppContainer(platformContext) }

    // Регистрируем глобальный ImageLoader для Coil — чтобы AsyncImage везде
    // использовал наш HTTP-клиент с bearer-токеном.
    setSingletonImageLoaderFactory { container.imageLoader }

    MaterialTheme {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Distributor — каркас готов. Сетевой слой и DI работают.")
            }
        }
    }
}