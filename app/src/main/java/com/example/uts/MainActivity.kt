package com.example.uts

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.uts.notify.AnnouncementScheduler
import com.example.uts.ui.screens.AddEditMemberScreen
import com.example.uts.ui.screens.CommunityEditScreen
import com.example.uts.ui.screens.CommunityInfoScreen
import com.example.uts.ui.screens.EditProfileScreen
import com.example.uts.ui.screens.HomeScreen
import com.example.uts.ui.screens.LoginScreen
import com.example.uts.ui.screens.MemberDetailScreen
import com.example.uts.ui.screens.MembersScreen
import com.example.uts.ui.screens.NotificationsScreen
import com.example.uts.ui.screens.RegisterScreen
import com.example.uts.ui.screens.SettingsScreen
import com.example.uts.ui.screens.StatisticsScreen
import com.example.uts.ui.theme.AppColors
import com.example.uts.ui.theme.BirthdayReminderTheme
import kotlinx.coroutines.launch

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

    // Detail / others
    object MemberDetail : Screen("member_detail/{memberId}", "Member Details", Icons.Default.Person)
    object AddMember : Screen("add_member", "Add Member", Icons.Default.Person)
    object Statistics : Screen("statistics", "Statistics", Icons.Default.Home)
    object EditProfile : Screen("edit_profile", "Edit Profile", Icons.Default.Person)

    // Info & Admin edit
    object CommunityInfo : Screen("community_info", "Community Info", Icons.Default.Home)
    object CommunityEdit : Screen("community_edit", "Edit Community", Icons.Default.Home) // NEW
}

// --------------------------------------------
// Activity
// --------------------------------------------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Jadwalkan worker “Admin Blast” sekali saat app dibuka
        AnnouncementScheduler.schedule(this)

        setContent {
            BirthdayReminderTheme {
                // Mulai dari Login (akan auto-skip kalau session sudah ada)
                BirthdayReminderApp(startDestination = Screen.Login.route)
            }
        }
    }
}

// --------------------------------------------
// App Scaffold + NavHost
// --------------------------------------------
@Composable
fun BirthdayReminderApp(startDestination: String = Screen.Login.route) {
    val nav = rememberNavController()
    val navBackStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Sync cloud -> Room sekali
    val app = LocalContext.current.applicationContext as Application
    val repo = remember { ServiceLocator.provideRepository(app) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        scope.launch {
            try { repo.syncFromCloud() } catch (_: Throwable) { /* abaikan offline/first-run */ }
        }
    }

    Scaffold(
        bottomBar = {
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
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            // ---------------- AUTH ----------------
            composable(Screen.Login.route) {
                LoginScreen(
                    onLogin = {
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
                    onProfileClick = { nav.navigate(Screen.EditProfile.route) },
                    onCommunityClick = { nav.navigate(Screen.CommunityInfo.route) },
                    onCommunityEditClick = { nav.navigate(Screen.CommunityEdit.route) } // NEW
                )
            }

            composable(Screen.Members.route) {
                MembersScreen(
                    onMemberClick = { id -> nav.navigate("member_detail/$id") }
                )
            }

            composable(Screen.Notifications.route) { NotificationsScreen() }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    onLoggedOut = {
                        nav.navigate(Screen.Login.route) {
                            popUpTo(0)
                            launchSingleTop = true
                        }
                    }
                )
            }

            // ---------------- DETAIL / OTHERS ----------------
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

            // Info community
            composable(Screen.CommunityInfo.route) {
                CommunityInfoScreen(onBack = { nav.popBackStack() })
            }

            // NEW: Community edit (admin)
            composable(Screen.CommunityEdit.route) {
                CommunityEditScreen(onBack = { nav.popBackStack() })
            }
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
