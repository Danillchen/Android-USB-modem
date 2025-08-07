package com.example.usbtether

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {
    private val reqCode = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        maybeRequestShizuku()
        setContent {
            MaterialTheme {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Добавь плитку: шторка → ✎ → перетащи \"USB Tether\".")
                        Spacer(Modifier.height(16.dp))
                        Text("Работает без root. Нужен Shizuku (запущен) и выдано разрешение.")
                        Spacer(Modifier.height(8.dp))
                        Text("Подключи USB к ПК, затем нажимай плитку для включения/выключения.")
                    }
                }
            }
        }
    }

    private fun maybeRequestShizuku() {
        if (!Shizuku.pingBinder()) return
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) return
        Shizuku.addRequestPermissionResultListener { requestCode, grantResult ->
            // no-op; можно показать уведомление
        }
        Shizuku.requestPermission(reqCode)
    }
}