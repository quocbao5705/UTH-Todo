package com.example.baitapvenha.tuan4

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import coil.compose.AsyncImage

@Composable
fun BaiTap2Tuan4Screen() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list_screen") {
        composable("list_screen") { ComponentsListScreenBai2(navController) }
        composable("text_detail") { TextDetailScreenBai2(navController) }
        composable("image_detail") { ImageDetailScreenBai2(navController) }
        composable("textfield_detail") { TextFieldDetailScreenBai2(navController) }
        composable("row_layout_detail") { RowLayoutDetailScreenBai2(navController) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComponentsListScreenBai2(navController: NavController) {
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
            SectionHeaderBai2(title = "Display")
            ComponentCardBai2(
                title = "Text",
                desc = "Displays text",
                onClick = { navController.navigate("text_detail") }
            )
            ComponentCardBai2(
                title = "Image",
                desc = "Displays an image",
                onClick = { navController.navigate("image_detail") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            SectionHeaderBai2(title = "Input")
            ComponentCardBai2(
                title = "TextField",
                desc = "Input field for text",
                onClick = { navController.navigate("textfield_detail") }
            )
            ComponentCardBai2(title = "PasswordField", desc = "Input field for passwords")

            Spacer(modifier = Modifier.height(12.dp))

            SectionHeaderBai2(title = "Layout")
            ComponentCardBai2(title = "Column", desc = "Arranges elements vertically")
            ComponentCardBai2(
                title = "Row",
                desc = "Arranges elements horizontally",
                onClick = { navController.navigate("row_layout_detail") }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextDetailScreenBai2(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Text Detail", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageDetailScreenBai2(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Images", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AsyncImage(
                model = "https://giaothongvantaitphcm.edu.vn/wp-content/uploads/2021/01/Logo-GTVT.png",
                contentDescription = "Trụ sở UTH",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Text(
                text = "https://giaothongvantaitphcm.edu.vn/wp-content/uploads/2021/01/Logo-GTVT.png",
                fontSize = 11.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            AsyncImage(
                model = "https://giaothongvantaitphcm.edu.vn/wp-content/uploads/2021/01/Logo-GTVT.png",
                contentDescription = "UTH View",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Text(text = "in app", fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextFieldDetailScreenBai2(navController: NavController) {
    var textValue by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TextField", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            OutlinedTextField(
                value = textValue,
                onValueChange = { textValue = it },
                placeholder = { Text("Thông tin nhập") },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (textValue.isEmpty()) "Tự động cập nhật dữ liệu theo textfield" else textValue,
                color = Color.Red,
                fontSize = 13.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RowLayoutDetailScreenBai2(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Row Layout", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            repeat(4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(55.dp)
                            .background(Color(0xFFB9D7FE), RoundedCornerShape(8.dp))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(55.dp)
                            .background(Color(0xFF3B82F6), RoundedCornerShape(8.dp))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(55.dp)
                            .background(Color(0xFFB9D7FE), RoundedCornerShape(8.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeaderBai2(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = Color.Gray,
        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
    )
}

@Composable
private fun ComponentCardBai2(title: String, desc: String, onClick: () -> Unit = {}) {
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