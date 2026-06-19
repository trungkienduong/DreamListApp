package com.example.dream_list

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import com.example.dream_list.ui.component.NavigationRouter

// 👇 IMPORT CHÍNH XÁC BIẾN TỪ FILE HELPER BẠN VỪA GỬI QUA ĐÂY
import com.example.dream_list.ui.component.LocalWindowSizeClass

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        setContent {
            // 1. Tính toán kích thước màn hình thực tế tại MainActivity
            val windowSizeClass = calculateWindowSizeClass(activity = this)

            // 2. Bơm data vào biến LocalWindowSizeClass của file Helper
            CompositionLocalProvider(LocalWindowSizeClass provides windowSizeClass) {
                NavigationRouter()
            }
        }
    }
}