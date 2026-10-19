package com.example.baitapvenha.tuan2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1 & 2. Hàm nhận vào điểm, dùng if/else để xếp loại và gán màu chữ tương ứng
fun evaluateScore(score: Double): Pair<String, Color> {
    return if (score < 0 || score > 10) {
        "Không hợp lệ" to Color(0xFF7F8C8D) // Xám
    } else if (score >= 8.0) {
        "Giỏi" to Color(0xFF27AE60) // Xanh lá
    } else if (score >= 6.5) {
        "Khá" to Color(0xFF2980B9) // Xanh dương
    } else if (score >= 5.0) {
        "Trung bình" to Color(0xFFE67E22) // Cam
    } else {
        "Yếu" to Color(0xFFC0392B) // Đỏ
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaiTap3Screen() {
    // Khai báo điểm chính là 8.5
    val currentScore = 8.5
    val (currentRank, currentColor) = evaluateScore(currentScore)

    // Danh sách điểm kiểm tra thêm: 9, 7, 5.5, 3 và 11
    val extraScores = listOf(9.0, 7.0, 5.5, 3.0, 11.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Xếp loại học lực", color = Color.White, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C3E50))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8F9FA))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Thẻ hiển thị điểm chính 8.5
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Điểm trung bình",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$currentScore",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2C3E50)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Box hiển thị chữ Giỏi bo tròn màu xanh nhạt
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .background(currentColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentRank,
                            color = currentColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tiêu đề phần kiểm tra thêm
            Text(
                text = "KIỂM TRA THÊM",
                color = Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Danh sách các điểm kiểm tra thêm
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    extraScores.forEachIndexed { index, score ->
                        val (rank, color) = evaluateScore(score)
                        val displayScore = if (score % 1.0 == 0.0) score.toInt().toString() else score.toString()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Điểm $displayScore",
                                fontSize = 14.sp,
                                color = Color(0xFF2C3E50)
                            )
                            Box(
                                modifier = Modifier
                                    .background(color.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = rank,
                                    color = color,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (index < extraScores.size - 1) {
                            HorizontalDivider(color = Color(0xFFF1F2F6), thickness = 0.8.dp)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BaiTap3Preview() {
    BaiTap3Screen()
}