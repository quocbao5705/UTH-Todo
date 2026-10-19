package com.example.baitapvenha.tuan2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BaiTap1Screen() {
    // 1. Quản lý trạng thái (State) cho 2 ô nhập liệu, phép toán và kết quả
    var num1 by remember { mutableStateOf("") }
    var num2 by remember { mutableStateOf("") }
    var selectedOp by remember { mutableStateOf<String?>(null) }
    var resultText by remember { mutableStateOf("") }

    // 2. Hàm tính toán tự động cập nhật ngay lập tức
    fun calculate(op: String, n1Str: String, n2Str: String) {
        val n1 = n1Str.toDoubleOrNull()
        val n2 = n2Str.toDoubleOrNull()

        if (n1 == null || n2 == null) {
            resultText = ""
            return
        }

        resultText = when (op) {
            "+" -> (n1 + n2).let { if (it % 1 == 0.0) it.toInt().toString() else it.toString() }
            "-" -> (n1 - n2).let { if (it % 1 == 0.0) it.toInt().toString() else it.toString() }
            "*" -> (n1 * n2).let { if (it % 1 == 0.0) it.toInt().toString() else it.toString() }
            "/" -> if (n2 == 0.0) "Không thể chia cho 0" else (n1 / n2).let { if (it % 1 == 0.0) it.toInt().toString() else it.toString() }
            else -> ""
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tiêu đề
            Text(
                text = "Thực hành 03",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2C3E50),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Ô nhập số thứ nhất
            OutlinedTextField(
                value = num1,
                onValueChange = {
                    num1 = it
                    selectedOp?.let { op -> calculate(op, it, num2) }
                },
                placeholder = { Text("Nhập số thứ nhất...", color = Color.LightGray) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 4 nút phép toán (+, -, *, /)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val operations = listOf(
                    "+" to Color(0xFFE55039), // Đỏ
                    "-" to Color(0xFFF6B93B), // Cam
                    "*" to Color(0xFF6C5CE7), // Tím
                    "/" to Color(0xFF2D3436)  // Đen xám
                )

                operations.forEach { (op, btnColor) ->
                    val isSelected = selectedOp == op
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(
                                color = btnColor,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .then(
                                if (isSelected) Modifier.border(3.dp, Color.Black, RoundedCornerShape(10.dp))
                                else Modifier
                            )
                            .clickable {
                                selectedOp = op
                                calculate(op, num1, num2)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = op,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Ô nhập số thứ hai
            OutlinedTextField(
                value = num2,
                onValueChange = {
                    num2 = it
                    selectedOp?.let { op -> calculate(op, num1, it) }
                },
                placeholder = { Text("Nhập số thứ hai...", color = Color.LightGray) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Kết quả
            Text(
                text = if (resultText.isNotEmpty()) "Kết quả: $resultText" else "Kết quả:",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                modifier = Modifier.align(Alignment.Start)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BaiTap1Preview() {
    BaiTap1Screen()
}