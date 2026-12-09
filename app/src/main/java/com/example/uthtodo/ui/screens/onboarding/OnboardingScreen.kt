package com.example.uthtodo.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.domain.model.OnboardingPage
import com.example.uthtodo.ui.appViewModelFactory
import com.example.uthtodo.ui.components.CategoryTag
import com.example.uthtodo.ui.components.PageDots
import com.example.uthtodo.ui.components.PrimaryButton
import com.example.uthtodo.ui.components.UthLogo
import com.example.uthtodo.ui.components.UthWordmark
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = viewModel(factory = appViewModelFactory { OnboardingViewModel(it.settingsStore) }),
) {
    val pages = viewModel.pages
    val pagerState = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            UthLogo(size = 28.dp)
            Spacer(Modifier.width(8.dp))
            UthWordmark(fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { viewModel.finish(onFinished) }) {
                Text("Bỏ qua", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
            PageContent(pages[index])
        }

        PageDots(count = pages.size, current = pagerState.currentPage)
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = pages[pagerState.currentPage].buttonText,
            onClick = {
                if (pagerState.currentPage < pages.lastIndex) {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                } else viewModel.finish(onFinished)
            }
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PageContent(page: OnboardingPage) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(240.dp)
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            when (page.illustration) {
                OnboardingPage.Illustration.CHECKLIST -> ChecklistIllustration()
                OnboardingPage.Illustration.CATEGORIES -> CategoriesIllustration()
                OnboardingPage.Illustration.REMINDER -> ReminderIllustration()
            }
        }
        Spacer(Modifier.height(36.dp))
        Text(page.title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(10.dp))
        Text(
            page.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FakeRow(done: Boolean, widthFraction: Float) {
    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(18.dp).clip(CircleShape)
                    .background(if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                contentAlignment = Alignment.Center
            ) {
                if (done) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
            }
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier.fillMaxWidth(widthFraction).height(8.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outline)
            )
        }
    }
}

@Composable
private fun ChecklistIllustration() {
    Column(Modifier.padding(horizontal = 36.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FakeRow(true, 0.8f)
        FakeRow(false, 0.6f)
        FakeRow(false, 0.7f)
    }
}

@Composable
private fun CategoriesIllustration() {
    Column(Modifier.padding(horizontal = 36.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        listOf(Category.STUDY to 0.8f, Category.LIFE to 0.6f).forEach { (cat, w) ->
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    CategoryTag(cat)
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier.fillMaxWidth(w).height(8.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outline)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReminderIllustration() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Icon(
                Icons.Outlined.Notifications, null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(16.dp).size(32.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
            Text(
                "Ôn bài Toán lúc 19:00",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}
