package com.ultinizer.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ultinizer.app.presentation.screens.auth.*
import com.ultinizer.app.presentation.screens.dashboard.DashboardScreen
import com.ultinizer.app.presentation.screens.notification.NotificationScreen
import com.ultinizer.app.presentation.screens.profile.ChangePasswordScreen
import com.ultinizer.app.presentation.screens.profile.EditProfileScreen
import com.ultinizer.app.presentation.screens.profile.ProfileScreen
import com.ultinizer.app.presentation.screens.statistics.StatisticsScreen
import com.ultinizer.app.presentation.screens.task.*
import com.ultinizer.app.presentation.theme.Magenta500

data class BottomNavItem(
    val route: Route,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

val bottomNavItems = listOf(
    BottomNavItem(Route.Dashboard, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Route.TaskList, "Tasks", Icons.Filled.CheckBox, Icons.Outlined.CheckBox),
    BottomNavItem(Route.Calendar, "Calendar", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    BottomNavItem(Route.Statistics, "Stats", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    BottomNavItem(Route.Profile, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
)

@Composable
fun AppNavigation() {
    val rootNavController = rememberNavController()

    NavHost(
        navController = rootNavController,
        startDestination = Route.Login,
    ) {
        composable<Route.Login> {
            LoginScreen(
                onNavigateToDashboard = {
                    rootNavController.navigate(Route.Main) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                },
                onNavigateToHouseholdSetup = {
                    rootNavController.navigate(Route.HouseholdSetup) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                },
                onNavigateToRegister = { rootNavController.navigate(Route.Register) },
                onNavigateToForgotPassword = { rootNavController.navigate(Route.ForgotPassword) },
            )
        }

        composable<Route.Register> {
            RegisterScreen(
                onNavigateToHouseholdSetup = {
                    rootNavController.navigate(Route.HouseholdSetup) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                },
                onNavigateBack = { rootNavController.popBackStack() },
            )
        }

        composable<Route.ForgotPassword> {
            ForgotPasswordScreen(
                onNavigateBack = { rootNavController.popBackStack() },
            )
        }

        composable<Route.ResetPassword> {
            ResetPasswordScreen(
                onNavigateToLogin = {
                    rootNavController.navigate(Route.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        composable<Route.HouseholdSetup> {
            HouseholdSetupScreen(
                onNavigateToDashboard = {
                    rootNavController.navigate(Route.Main) {
                        popUpTo<Route.HouseholdSetup> { inclusive = true }
                    }
                },
            )
        }

        composable<Route.Main> {
            MainScreen(rootNavController = rootNavController)
        }

        // Full-screen routes outside bottom nav
        composable<Route.TaskDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.TaskDetail>()
            TaskDetailScreen(
                onNavigateBack = { rootNavController.popBackStack() },
                onNavigateToEdit = { taskId ->
                    rootNavController.navigate(Route.EditTask(taskId))
                },
            )
        }

        composable<Route.CreateTask> {
            CreateTaskScreen(
                onNavigateBack = { rootNavController.popBackStack() },
            )
        }

        composable<Route.EditTask> { backStackEntry ->
            // Reuse CreateTaskScreen with pre-populated data (simplified)
            CreateTaskScreen(
                onNavigateBack = { rootNavController.popBackStack() },
            )
        }

        composable<Route.EditProfile> {
            EditProfileScreen(
                onNavigateBack = { rootNavController.popBackStack() },
            )
        }

        composable<Route.ChangePassword> {
            ChangePasswordScreen(
                onNavigateBack = { rootNavController.popBackStack() },
            )
        }

        composable<Route.Notifications> {
            NotificationScreen(
                onNavigateBack = { rootNavController.popBackStack() },
                onNavigateToTask = { taskId ->
                    rootNavController.navigate(Route.TaskDetail(taskId))
                },
            )
        }
    }
}

@Composable
fun MainScreen(rootNavController: androidx.navigation.NavHostController) {
    val bottomNavController = rememberNavController()
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                bottomNavItems.forEach { item ->
                    val selected = navBackStackEntry?.destination?.hasRoute(item.route::class) == true

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            bottomNavController.navigate(item.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Magenta500,
                            selectedTextColor = Magenta500,
                            indicatorColor = Magenta500.copy(alpha = 0.1f),
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = Route.Dashboard,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<Route.Dashboard> {
                DashboardScreen(
                    onNavigateToTaskDetail = { rootNavController.navigate(Route.TaskDetail(it)) },
                    onNavigateToCreateTask = { rootNavController.navigate(Route.CreateTask) },
                    onNavigateToTaskList = {
                        bottomNavController.navigate(Route.TaskList) {
                            popUpTo(bottomNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToProfile = {
                        bottomNavController.navigate(Route.Profile) {
                            popUpTo(bottomNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }

            composable<Route.TaskList> {
                TaskListScreen(
                    onNavigateToTaskDetail = { rootNavController.navigate(Route.TaskDetail(it)) },
                    onNavigateToCreateTask = { rootNavController.navigate(Route.CreateTask) },
                )
            }

            composable<Route.Calendar> {
                CalendarScreen(
                    onNavigateToTaskDetail = { rootNavController.navigate(Route.TaskDetail(it)) },
                )
            }

            composable<Route.Statistics> {
                StatisticsScreen()
            }

            composable<Route.Profile> {
                ProfileScreen(
                    onNavigateToLogin = {
                        rootNavController.navigate(Route.Login) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateToEditProfile = {
                        rootNavController.navigate(Route.EditProfile)
                    },
                    onNavigateToChangePassword = {
                        rootNavController.navigate(Route.ChangePassword)
                    },
                    onNavigateToNotifications = {
                        rootNavController.navigate(Route.Notifications)
                    },
                )
            }
        }
    }
}
