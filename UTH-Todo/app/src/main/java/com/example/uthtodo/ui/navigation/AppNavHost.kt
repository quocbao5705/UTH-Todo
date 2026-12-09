package com.example.uthtodo.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.uthtodo.ui.components.PlaceholderScreen

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val backStack by navController.currentBackStackEntryAsState()
    val destination = backStack?.destination
    val currentTab = MainTab.entries.firstOrNull { tab -> destination?.hasRoute(tab.route::class) == true }

    Scaffold(
        bottomBar = {
            if (currentTab != null) {
                UthBottomBar(
                    selected = currentTab,
                    onSelect = { navController.navigateToTab(it) },
                    onAdd = { navController.navigate(Route.TaskEdit()) },
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Route.Home,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            composable<Route.Home> { PlaceholderScreen("Trang chủ") }
            composable<Route.TaskList> { PlaceholderScreen("Danh sách") }
            composable<Route.Notifications> { PlaceholderScreen("Thông báo") }
            composable<Route.Settings> { PlaceholderScreen("Cài đặt") }
            composable<Route.TaskEdit> { PlaceholderScreen("Thêm việc") }
        }
    }
}

/** Chuyển tab: không tạo nhiều bản sao màn hình, giữ trạng thái cuộn của từng tab. */
fun NavHostController.navigateToTab(tab: MainTab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
