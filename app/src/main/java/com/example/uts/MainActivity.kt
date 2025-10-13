package com.example.uts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.uts.ui.screens.*
import com.example.uts.ui.theme.AppColors
import com.example.uts.ui.theme.BirthdayReminderTheme
import androidx.compose.runtime.saveable.rememberSaveable


// --------------------------------------------
// Destinations
// --------------------------------------------
sealed class Screen(
    val route: String,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    // Auth
    object Login : Screen("login", "Login", Icons.Default.Person)
    object Register : Screen("register", "Register", Icons.Default.Person)

    // Main
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Members : Screen("members", "Members", Icons.Default.Person)
    object Notifications : Screen("notifications", "Notifications", Icons.Default.Notifications)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object MemberDetail : Screen("member_detail/{memberId}", "Member Details", Icons.Default.Person)
    object AddMember : Screen("add_member", "Add Member", Icons.Default.Person)
    object Statistics : Screen("statistics", "Statistics", Icons.Default.Home)
    object EditProfile : Screen("edit_profile", "Edit Profile", Icons.Default.Person)
}

// --------------------------------------------
// Activity
// --------------------------------------------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BirthdayReminderTheme {
                BirthdayReminderApp()
            }
        }
    }
}

// --------------------------------------------
// App Scaffold + NavHost
// --------------------------------------------
@Composable
fun BirthdayReminderApp() {
    val nav = rememberNavController()
    val navBackStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // DEMO: status login in-memory. Ganti ke DataStore/Firebase kalau perlu.
    var isLoggedIn by rememberSaveable { mutableStateOf(false) }
    val startRoute = if (isLoggedIn) Screen.Home.route else Screen.Login.route

    Scaffold(
        bottomBar = {
            // Sembunyikan bottom bar di halaman auth
            if (currentRoute in listOf(
                    Screen.Home.route,
                    Screen.Members.route,
                    Screen.Notifications.route,
                    Screen.Settings.route
                )
            ) {
                BottomNavBar(nav, currentRoute)
            }
        },
        containerColor = AppColors.Background
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = startRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            // ---------------- AUTH ----------------
            composable(Screen.Login.route) {
                LoginScreen(
                    onLogin = {
                        isLoggedIn = true
                        // Bersihkan backstack lalu ke Home
                        nav.navigate(Screen.Home.route) {
                            popUpTo(0)
                            launchSingleTop = true
                        }
                    },
                    onRegisterClick = { nav.navigate(Screen.Register.route) }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegister = {
                        isLoggedIn = true
                        nav.navigate(Screen.Home.route) {
                            popUpTo(0)
                            launchSingleTop = true
                        }
                    },
                    onBackToLogin = { nav.popBackStack() }
                )
            }

            // ---------------- MAIN ----------------
            composable(Screen.Home.route) {
                HomeScreen(
                    onMemberClick = { id -> nav.navigate("member_detail/$id") },
                    onStatisticsClick = { nav.navigate(Screen.Statistics.route) },
                    onProfileClick = { nav.navigate(Screen.EditProfile.route) }
                )
            }
            composable(Screen.Members.route) {
                MembersScreen(
                    onMemberClick = { id -> nav.navigate("member_detail/$id") },
                    onAddClick = { nav.navigate(Screen.AddMember.route) }
                )
            }
            composable(Screen.Notifications.route) { NotificationsScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }

            composable(
                route = Screen.MemberDetail.route,
                arguments = listOf(navArgument("memberId") { type = NavType.StringType })
            ) { backStack ->
                val id = backStack.arguments?.getString("memberId") ?: "1"
                MemberDetailScreen(
                    memberId = id,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate(Screen.AddMember.route) }
                )
            }

            composable(Screen.AddMember.route) {
                AddEditMemberScreen(isEditMode = false, onBack = { nav.popBackStack() })
            }

            composable(Screen.Statistics.route) { StatisticsScreen(onBack = { nav.popBackStack() }) }
            composable(Screen.EditProfile.route) { EditProfileScreen(onBack = { nav.popBackStack() }) }
        }
    }
}

// --------------------------------------------
// Bottom Navigation
// --------------------------------------------
@Composable
fun BottomNavBar(navController: NavHostController, currentRoute: String?) {
    NavigationBar(containerColor = AppColors.CardWhite) {
        listOf(Screen.Home, Screen.Members, Screen.Notifications, Screen.Settings).forEach { screen ->
            val selected = currentRoute == screen.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AppColors.PrimaryBlue,
                    selectedTextColor = AppColors.PrimaryBlue,
                    indicatorColor = AppColors.LightBlue,
                    unselectedIconColor = AppColors.TextSecondary,
                    unselectedTextColor = AppColors.TextSecondary
                )
            )
        }
    }
}
