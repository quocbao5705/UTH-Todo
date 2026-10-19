package com.example.baitapvenha

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.baitapvenha.tuan4.BaiTap2Tuan4Screen
import com.example.baitapvenha.tuan4.BaiTap3Tuan4Screen
import com.example.baitapvenha.tuan4.theme.BaitapvenhaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BaitapvenhaTheme {
                // Gọi chạy Bài 2 Tuần 4
                BaiTap3Tuan4Screen()
            }
        }
    }
}