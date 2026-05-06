package com.sabit.distributor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sabit.distributor.data.network.AndroidTokenStorageInitializer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Инициализируем TokenStorage до setContent — иначе createTokenStorage() упадёт
        AndroidTokenStorageInitializer.init(applicationContext)

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App()
        }
    }
}