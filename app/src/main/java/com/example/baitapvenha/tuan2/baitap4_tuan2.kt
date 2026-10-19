package com.example.baitapvenha.tuan2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// 1. Tạo data class Student gồm name (String) và score (Double?)
data class StudentScoreData(
    val name: String,
    val score: Double?
)

// Hàm xếp loại học lực và lấy màu tương ứng
fun getClassification(score: Double?): Pair<String, Color> {
    if (score == null) return "Chưa có điểm" to Color(0xFF95A5A6)
    return when {
        score >= 8.0 -> "Giỏi" to Color(0xFF27AE60)
        score >= 6.5 -> "Khá" to Color(0xFF2980B9)
        score >= 5.0 -> "Trung bình" to Color(0xFFE67E22)
        else -> "Yếu" to Color(0xFFC0392B)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaiTap4Screen() {
    // Dữ liệu theo đề: An 9.0 - Bình 7.2 - Chi (chưa có) - Dũng 4.5 - Em 5.8
    val students = listOf(
        StudentScoreData("Nguyễn Văn An", 9.0),
        StudentScoreData("Trần Thị Bình", 7.2),
        StudentScoreData("Lê Minh Chi", null),
        StudentScoreData("Phạm Quốc Dũng", 4.5),
        StudentScoreData("Võ Thanh Em", 5.8)
    )

    // 3. Dùng for + if để tính toán các chỉ số thống kê
    var totalScore = 0.0
    var countHaveScore = 0
    var countGioi = 0
    var countNoScore = 0
    var maxScore = 0.0

    for (s in students) {
        if (s.score != null) {
            totalScore += s.score
            countHaveScore++
            if (s.score >= 8.0) {
                countGioi++
            }
            if (s.score > maxScore) {
                maxScore = s.score
            }
        } else {
            countNoScore++
        }
    }

    val avgScoreText = if (countHaveScore > 0) {
        String.format(Locale.US, "%.2f", totalScore / countHaveScore)
    } else {
        "0.00"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bảng điểm lớp", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E3A8A))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF3F4F6))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Khung thống kê điểm trung bình
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E3A8A))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Điểm trung bình lớp",
                        color = Color(0xFF93C5FD),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = avgScoreText,
                        color = Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Giỏi", color = Color(0xFF93C5FD), fontSize = 11.sp)
                            Text("$countGioi", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Chưa có điểm", color = Color(0xFF93C5FD), fontSize = 11.sp)
                            Text("$countNoScore", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Cao nhất", color = Color(0xFF93C5FD), fontSize = 11.sp)
                            Text("$maxScore", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tiêu đề danh sách
            Text(
                text = "DANH SÁCH - ${students.size} SINH VIÊN",
                color = Color(0xFF6B7280),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(10.dp))

            // 2. Dùng for hiển thị từng sinh viên
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (student in students) {
                    val (rank, rankColor) = getClassification(student.score)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = student.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1F2937)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = rank,
                                    fontSize = 12.sp,
                                    color = rankColor,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Text(
                                text = student.score?.toString() ?: "—",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (student.score != null) Color(0xFF1F2937) else Color(0xFF9CA3AF)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BaiTap4Preview() {
    BaiTap4Screen()
}