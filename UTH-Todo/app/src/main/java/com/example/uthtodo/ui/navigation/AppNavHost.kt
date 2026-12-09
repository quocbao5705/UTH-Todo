package com.example.uthtodo.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.example.uthtodo.UthTodoApp
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.uthtodo.domain.model.Category
import com.example.uthtodo.ui.appViewModelFactory
import com.example.uthtodo.ui.screens.auth.ForgotConfirmScreen
import com.example.uthtodo.ui.screens.auth.ForgotEmailScreen
import com.example.uthtodo.ui.screens.auth.ForgotNewPasswordScreen
import com.example.uthtodo.ui.screens.auth.ForgotOtpScreen
import com.example.uthtodo.ui.screens.auth.LoginScreen
import com.example.uthtodo.ui.screens.auth.RegisterScreen
import com.example.uthtodo.ui.screens.detail.TaskDetailScreen
import com.example.uthtodo.ui.screens.detail.TaskDetailViewModel
import com.example.uthtodo.ui.screens.edit.TaskEditScreen
import com.example.uthtodo.ui.screens.edit.TaskEditViewModel
import com.example.uthtodo.ui.screens.home.HomeScreen
import com.example.uthtodo.ui.screens.home.HomeViewModel
import com.example.uthtodo.ui.screens.list.TaskListScreen
import com.example.uthtodo.ui.screens.list.TaskListViewModel
import com.example.uthtodo.ui.screens.notifications.NotificationsScreen
import com.example.uthtodo.ui.screens.notifications.NotificationsViewModel
import com.example.uthtodo.ui.screens.onboarding.OnboardingScreen
import com.example.uthtodo.ui.screens.permissions.PermissionsScreen
import com.example.uthtodo.ui.screens.profile.ProfileScreen
import com.example.uthtodo.ui.screens.profile.ProfileViewModel
import com.example.uthtodo.data.notification.DailySummaryScheduler
import com.example.uthtodo.ui.screens.settings.SettingsScreen
import com.example.uthtodo.ui.screens.settings.SettingsViewModel
import com.example.uthtodo.ui.screens.splash.SplashScreen
import com.example.uthtodo.ui.screens.splash.SplashViewModel

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    openTaskId: Int? = null,
    onTaskOpened: () -> Unit = {},
) {
    val container = (LocalContext.current.applicationContext as UthTodoApp).container
    val unread by container.notificationRepository.unreadCount.collectAsState(initial = 0)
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
                    unreadCount = unread,
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Route.Splash,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            startGraph(navController)
            authGraph(navController)
            mainGraph(navController)
        }
    }

    // Bấm vào thông báo nhắc việc -> mở thẳng Chi tiết công việc (khi đã vào tới Trang chủ)
    val onMainScreen = currentTab != null
    LaunchedEffect(openTaskId, onMainScreen) {
        if (openTaskId != null && openTaskId >= 0 && onMainScreen) {
            navController.navigate(Route.TaskDetail(openTaskId))
            onTaskOpened()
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

/** Splash -> Onboarding -> Đăng nhập. */
private fun NavGraphBuilder.startGraph(navController: NavHostController) {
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
}

/** Đăng nhập, đăng ký, quên mật khẩu (4 màn truyền dữ liệu qua route) và hồ sơ. */
private fun NavGraphBuilder.authGraph(navController: NavHostController) {
    // Đăng nhập xong -> màn xin quyền (chỉ hiện lần đầu) -> Trang chủ
    val goHome: () -> Unit = {
        navController.navigate(Route.Permissions) { popUpTo(0) { inclusive = true } }
    }
    composable<Route.Permissions> {
        val c = (LocalContext.current.applicationContext as UthTodoApp).container
        PermissionsScreen(c.settingsStore, onDone = {
            navController.navigate(Route.Home) { popUpTo(0) { inclusive = true } }
        })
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
        val vm: ProfileViewModel = viewModel(factory = appViewModelFactory { c ->
            ProfileViewModel(c.authRepository, c.taskRepository.tasks, onSignedOut = { c.reminderScheduler.cancelAll() })
        })
        ProfileScreen(
            viewModel = vm,
            onBack = { navController.popBackStack() },
            onSignedOut = { navController.navigate(Route.Login) { popUpTo(0) { inclusive = true } } },
        )
    }
}

/** 4 tab chính + Chi tiết + Thêm/Sửa. */
private fun NavGraphBuilder.mainGraph(navController: NavHostController) {
    val openTask: (Int) -> Unit = { id -> navController.navigate(Route.TaskDetail(id)) }
    val addTask: () -> Unit = { navController.navigate(Route.TaskEdit()) }

    composable<Route.Home> {
        val vm: HomeViewModel = viewModel(factory = appViewModelFactory { c ->
            HomeViewModel(
                c.taskRepository, c.authRepository, c.notificationRepository.unreadCount,
                c.remoteConfig.motivation, c.remoteConfig.greeting,
            )
        })
        HomeScreen(
            viewModel = vm,
            onOpenProfile = { navController.navigate(Route.Profile) },
            onOpenNotifications = { navController.navigateToTab(MainTab.NOTIFICATIONS) },
            onOpenTask = openTask,
            onOpenList = { category ->
                navController.navigate(Route.TaskList(category?.apiValue)) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = false }
                    launchSingleTop = true
                }
            },
            onAddTask = addTask,
        )
    }
    composable<Route.TaskList> { entry ->
        val args = entry.toRoute<Route.TaskList>()
        val vm: TaskListViewModel = viewModel(factory = appViewModelFactory { c ->
            TaskListViewModel(c.taskRepository, args.category?.let(Category::fromApi))
        })
        TaskListScreen(viewModel = vm, onOpenTask = openTask, onAddTask = addTask)
    }
    composable<Route.Notifications> {
        val vm: NotificationsViewModel = viewModel(factory = appViewModelFactory { c -> NotificationsViewModel(c.notificationRepository) })
        NotificationsScreen(
            viewModel = vm,
            onOpenTask = openTask,
            onAddTask = addTask,
            onOpenSettings = { navController.navigateToTab(MainTab.SETTINGS) },
        )
    }
    composable<Route.Settings> {
        val appContext = LocalContext.current.applicationContext
        val vm: SettingsViewModel = viewModel(factory = appViewModelFactory { c ->
            SettingsViewModel(
                settingsStore = c.settingsStore,
                user = c.authRepository.currentUser,
                taskRepository = c.taskRepository,
                isCloud = c.firebaseEnabled,
                analytics = c.analytics,
                onDailySummaryChanged = { DailySummaryScheduler.setEnabled(appContext, it) },
                signOutAction = { c.signOut() },
            )
        })
        SettingsScreen(
            viewModel = vm,
            onOpenProfile = { navController.navigate(Route.Profile) },
            onSignedOut = { navController.navigate(Route.Login) { popUpTo(0) { inclusive = true } } },
        )
    }

    composable<Route.TaskDetail> { entry ->
        val args = entry.toRoute<Route.TaskDetail>()
        val vm: TaskDetailViewModel = viewModel(factory = appViewModelFactory { c ->
            TaskDetailViewModel(args.taskId, c.taskRepository)
        })
        val previous = navController.previousBackStackEntry?.destination
        val backLabel = when {
            previous?.hasRoute(Route.Home::class) == true -> "Trang chủ"
            previous?.hasRoute(Route.TaskList::class) == true -> "Danh sách"
            previous?.hasRoute(Route.Notifications::class) == true -> "Thông báo"
            else -> "Quay lại"
        }
        TaskDetailScreen(
            viewModel = vm,
            backLabel = backLabel,
            onBack = { navController.popBackStack() },
            onEdit = { id -> navController.navigate(Route.TaskEdit(id)) },
        )
    }
    composable<Route.TaskEdit> { entry ->
        val args = entry.toRoute<Route.TaskEdit>()
        val vm: TaskEditViewModel = viewModel(factory = appViewModelFactory { c ->
            TaskEditViewModel(args.taskId, c.taskRepository, c.analytics)
        })
        TaskEditScreen(viewModel = vm, onClose = { navController.popBackStack() })
    }
}
