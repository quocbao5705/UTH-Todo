package com.example.baitapvenha

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.baitapvenha.ui.theme.BaitapvenhaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BaitapvenhaTheme {
                // Gọi màn hình Bài 1 ra đây
                BaiTap4Screen()
            }
        }
    }
}