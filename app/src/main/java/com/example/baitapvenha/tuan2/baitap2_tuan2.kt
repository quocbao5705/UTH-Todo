package com.example.baitapvenha.tuan2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. Data class Student
data class Student(
    val name: String,
    val email: String?,
    val phone: String?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaiTap2Screen() {
    // 2. Tạo danh sách 5 sinh viên
    val students = listOf(
        Student("Nguyễn Văn An", "an@sv.edu.vn", "0901 234 567"),
        Student("Trần Thị Bình", null, "0912 888 999"),
        Student("Lê Minh Trí", "tri@sv.edu.vn", null),
        Student("Phạm Quốc Dũng", null, null),
        Student("Võ Thanh Em", "em@sv.edu.vn", "0933 111 222")
    )

    // Đếm số sinh viên thiếu email bằng vòng lặp for
    var missingEmailCount = 0
    for (s in students) {
        if (s.email == null) missingEmailCount++
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Danh sách sinh viên", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C3E50))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F6FA))
                .padding(16.dp)
        ) {
            // 3. Dùng for tạo thẻ sinh viên
            Column(modifier = Modifier.weight(1f)) {
                for (item in students) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = item.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            // 4. Xử lý nullable bằng toán tử ?:
                            Text(
                                text = "Email: ${item.email ?: "Chưa cập nhật"}",
                                fontSize = 13.sp,
                                color = if (item.email == null) Color.Red else Color.Gray
                            )
                            Text(
                                text = "SĐT: ${item.phone ?: "Chưa cập nhật"}",
                                fontSize = 13.sp,
                                color = if (item.phone == null) Color.Red else Color.Gray
                            )
                        }
                    }
                }
            }

            // 5. Thống kê ở cuối danh sách
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFD6E4FF), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Tổng: ${students.size} sinh viên", fontWeight = FontWeight.Bold)
                Text(text = "Thiếu email: $missingEmailCount", color = Color.Red, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BaiTap2Preview() {
    BaiTap2Screen()
}