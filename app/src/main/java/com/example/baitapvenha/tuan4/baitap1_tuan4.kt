package com.example.baitapvenha.tuan4

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

// --- 1. ĐIỀU HƯỚNG TỔNG THỂ (NAVHOST) ---
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "welcome_screen") {
        composable("welcome_screen") {
            WelcomeScreen(navController)
        }
        composable("list_screen") {
            ComponentsListScreen(navController)
        }
        composable("text_detail_screen") {
            TextDetailScreen(navController)
        }
    }
}

// --- 2. MÀN HÌNH 1: I'M READY (WELCOME) ---
@Composable
fun WelcomeScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Cụm Logo và Nội dung ở giữa
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Logo Jetpack Compose",
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Jetpack Compose",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Jetpack Compose is a modern UI toolkit for building native Android applications using a declarative programming approach.",
                textAlign = TextAlign.Center,
                color = Color.Gray,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Nút I'm ready ở dưới cùng
        Button(
            onClick = { navController.navigate("list_screen") },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
            shape = RoundedCornerShape(25.dp)
        ) {
            Text(text = "I'm ready", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// --- 3. MÀN HÌNH 2: UI COMPONENTS LIST ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComponentsListScreen(navController: NavController) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("UI Components List", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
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
            // Nhóm Display
            SectionHeader(title = "Display")
            ComponentCard(
                title = "Text",
                desc = "Displays text",
                onClick = { navController.navigate("text_detail_screen") }
            )
            ComponentCard(title = "Image", desc = "Displays an image")

            Spacer(modifier = Modifier.height(16.dp))

            // Nhóm Input
            SectionHeader(title = "Input")
            ComponentCard(title = "TextField", desc = "Input field for text")
            ComponentCard(title = "PasswordField", desc = "Input field for passwords")

            Spacer(modifier = Modifier.height(16.dp))

            // Nhóm Layout
            SectionHeader(title = "Layout")
            ComponentCard(title = "Column", desc = "Arranges elements vertically")
            ComponentCard(title = "Row", desc = "Arranges elements horizontally")

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// --- 4. MÀN HÌNH 3: TEXT DETAIL ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextDetailScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Text Detail", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Câu văn phối hợp nhiều phong cách chữ khác nhau
            Text(
                text = buildAnnotatedString {
                    append("The ")
                    withStyle(style = SpanStyle(fontSize = 18.sp, fontStyle = FontStyle.Italic)) {
                        append("quick ")
                    }
                    withStyle(style = SpanStyle(fontSize = 32.sp, color = Color(0xFFA0522D), fontWeight = FontWeight.Bold)) {
                        append("Brown ")
                    }
                    append("\n")
                    withStyle(style = SpanStyle(fontSize = 24.sp, fontFamily = FontFamily.Monospace)) {
                        append("fox ")
                    }
                    append("j u m p s ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)) {
                        append("over ")
                    }
                    append("\n")
                    withStyle(style = SpanStyle(textDecoration = TextDecoration.Underline)) {
                        append("the")
                    }
                    append(" ")
                    withStyle(style = SpanStyle(letterSpacing = 4.sp)) {
                        append("lazy")
                    }
                    append(" dog.")
                },
                fontSize = 22.sp,
                lineHeight = 40.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// --- CÁC THÀNH PHẦN HỖ TRỢ GIAO DIỆN ---
@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = Color.Gray,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun ComponentCard(title: String, desc: String, onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFD6E4FF))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E293B))
            Text(text = desc, fontSize = 13.sp, color = Color(0xFF475569))
        }
    }
}