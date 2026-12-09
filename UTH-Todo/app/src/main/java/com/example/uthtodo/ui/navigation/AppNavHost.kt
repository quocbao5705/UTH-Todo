package com.example.uthtodo.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.toRoute
import com.example.uthtodo.ui.appViewModelFactory
import com.example.uthtodo.ui.components.PlaceholderScreen
import com.example.uthtodo.ui.screens.auth.ForgotConfirmScreen
import com.example.uthtodo.ui.screens.auth.ForgotEmailScreen
import com.example.uthtodo.ui.screens.auth.ForgotNewPasswordScreen
import com.example.uthtodo.ui.screens.auth.ForgotOtpScreen
import com.example.uthtodo.ui.screens.auth.LoginScreen
import com.example.uthtodo.ui.screens.auth.RegisterScreen
import com.example.uthtodo.ui.screens.profile.ProfileScreen
import com.example.uthtodo.ui.screens.profile.ProfileViewModel
import com.example.uthtodo.ui.screens.onboarding.OnboardingScreen
import com.example.uthtodo.ui.screens.splash.SplashScreen
import com.example.uthtodo.ui.screens.splash.SplashViewModel

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val backStack by navController.currentBackStackEntryAsState()
    val destination = backStack?.destination
    val currentTab = MainTab.entries.firstOrNull { tab -> destination?.hasRoute(tab.route::class) == true }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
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
            startDestination = Route.Splash,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            composable<Route.Splash> {
                SplashScreen(onFinished = { dest ->
                    val target: Route = when (dest) {
                        SplashViewModel.Destination.ONBOARDING -> Route.Onboarding
                        SplashViewModel.Destination.LOGIN -> Route.Login
                        SplashViewModel.Destination.HOME -> Route.Home
                    }
                    navController.navigate(target) { popUpTo(Route.Splash) { inclusive = true } }
                })
            }
            composable<Route.Onboarding> {
                OnboardingScreen(onFinished = {
                    navController.navigate(Route.Login) { popUpTo(Route.Onboarding) { inclusive = true } }
                })
            }
            authGraph(navController)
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

/** Đăng nhập, đăng ký, quên mật khẩu (4 màn truyền dữ liệu qua route) và hồ sơ. */
private fun NavGraphBuilder.authGraph(navController: NavHostController) {
    val goHome: () -> Unit = {
        navController.navigate(Route.Home) { popUpTo(0) { inclusive = true } }
    }
    composable<Route.Login> {
        LoginScreen(
            onLoggedIn = goHome,
            onRegister = { navController.navigate(Route.Register) },
            onForgotPassword = { navController.navigate(Route.ForgotEmail) },
        )
    }
    composable<Route.Register> {
        RegisterScreen(onBack = { navController.popBackStack() }, onRegistered = goHome)
    }
    composable<Route.ForgotEmail> {
        ForgotEmailScreen(
            onBack = { navController.popBackStack() },
            onNext = { email -> navController.navigate(Route.ForgotOtp(email)) },
        )
    }
    composable<Route.ForgotOtp> { entry ->
        val args = entry.toRoute<Route.ForgotOtp>()
        ForgotOtpScreen(
            email = args.email,
            onBack = { navController.popBackStack() },
            onNext = { otp -> navController.navigate(Route.ForgotNewPassword(args.email, otp)) },
        )
    }
    composable<Route.ForgotNewPassword> { entry ->
        val args = entry.toRoute<Route.ForgotNewPassword>()
        ForgotNewPasswordScreen(
            onBack = { navController.popBackStack() },
            onNext = { pw -> navController.navigate(Route.ForgotConfirm(args.email, args.otp, pw)) },
        )
    }
    composable<Route.ForgotConfirm> { entry ->
        val args = entry.toRoute<Route.ForgotConfirm>()
        ForgotConfirmScreen(
            email = args.email, otp = args.otp, password = args.password,
            onBack = { navController.popBackStack() },
            onDone = { navController.popBackStack(Route.Login, inclusive = false) },
        )
    }
    composable<Route.Profile> {
        val vm: ProfileViewModel = viewModel(factory = appViewModelFactory { c -> ProfileViewModel(c.authRepository) })
        ProfileScreen(
            viewModel = vm,
            onBack = { navController.popBackStack() },
            onSignedOut = { navController.navigate(Route.Login) { popUpTo(0) { inclusive = true } } },
        )
    }
}
