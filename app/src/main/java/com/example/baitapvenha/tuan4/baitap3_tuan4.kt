package com.example.baitapvenha.tuan4

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaiTap3Tuan4Screen() {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Tất cả UI Cơ bản", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Banner Tự tìm hiểu
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFCDD2))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Tự tìm hiểu",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFFC62828)
                    )
                    Text(
                        text = "Tìm ra tất cả các thành phần UI Cơ bản",
                        fontSize = 14.sp,
                        color = Color(0xFFD32F2F)
                    )
                }
            }

            // 1. Nhóm Display
            SectionTitle(title = "Display")
            UIItemCard(title = "Text", desc = "Displays text")
            UIItemCard(title = "Image", desc = "Displays an image")

            // 2. Nhóm Input
            SectionTitle(title = "Input")
            UIItemCard(title = "TextField", desc = "Input field for text")
            UIItemCard(title = "PasswordField", desc = "Input field for passwords")
            UIItemCard(title = "Toggle", desc = "On/off switch")
            UIItemCard(title = "Slider", desc = "Selects a value from a range")
            UIItemCard(title = "DatePicker", desc = "Selects a date and time")

            // 3. Nhóm Selection
            SectionTitle(title = "Selection")
            UIItemCard(title = "Button", desc = "Triggers an action when tapped")
            UIItemCard(title = "Checkbox", desc = "Selects one or multiple options")
            UIItemCard(title = "RadioButton", desc = "Selects a single option")
            UIItemCard(title = "Picker", desc = "Selects a value from a list")

            // 4. Nhóm Navigation
            SectionTitle(title = "Navigation")
            UIItemCard(title = "NavigationView", desc = "Navigation container with title and back button")
            UIItemCard(title = "TabBar", desc = "Switches between main sections")
            UIItemCard(title = "Menu", desc = "Shows a menu with multiple actions")

            // 5. Nhóm Content
            SectionTitle(title = "Content")
            UIItemCard(title = "List", desc = "Displays a list of items")
            UIItemCard(title = "Card", desc = "Container with content and style")
            UIItemCard(title = "Divider", desc = "Separates content into sections")

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = Color.Gray,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun UIItemCard(title: String, desc: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFD6E4FF))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E293B))
            Text(text = desc, fontSize = 13.sp, color = Color(0xFF475569))
        }
    }
}