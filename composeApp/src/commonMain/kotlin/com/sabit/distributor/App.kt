package com.sabit.distributor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import coil3.compose.LocalPlatformContext
import coil3.compose.setSingletonImageLoaderFactory
import com.sabit.distributor.di.AppContainer
import com.sabit.distributor.ui.navigation.AppNavigator
import com.sabit.distributor.ui.theme.AppTheme

@Composable
fun App() {
    val platformContext = LocalPlatformContext.current
    val container = remember { AppContainer(platformContext) }

    setSingletonImageLoaderFactory { container.imageLoader }

    AppTheme {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                AppNavigator(container)
            }
        }
    }
}