package com.example.uts.ui.screens

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.uts.ServiceLocator
import com.example.uts.notify.AnnouncementScheduler
import com.example.uts.ui.theme.AppColors
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLogin: () -> Unit,          // navigate ke Home (clear backstack) setelah sukses
    onRegisterClick: () -> Unit   // navigate ke Register
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val app = LocalContext.current.applicationContext as Application
    val ctx = LocalContext.current
    val auth = remember { ServiceLocator.provideAuthRepository(app) }
    val session = remember { ServiceLocator.provideSession(app) }

    // === Auto-skip login jika sesi sudah ada ===
    val userName by session.userNameFlow.collectAsState(initial = null)
    LaunchedEffect(userName) {
        if (!userName.isNullOrBlank()) {
            onLogin() // langsung ke Home, popUpTo(0) ditangani di Nav
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = AppColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))

            // Icon + Title
            Surface(
                color = AppColors.PrimaryBlue.copy(alpha = 0.15f),
                shape = CircleShape
            ) {
                Icon(
                    Icons.Default.Cake,
                    contentDescription = null,
                    tint = AppColors.PrimaryBlue,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Birthday Reminder",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(28.dp))
            Text("Welcome Back!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = email, onValueChange = { email = it },
                label = { Text("Email or Username") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { /* TODO: forgot password */ }) {
                    Text("Forgot Password?")
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    scope.launch {
                        val emailStr = email.trim()
                        val passStr  = password.trim()

                        // ==== 1) Hardcode ADMIN login ====
                        if (emailStr.equals("123@admin.com", ignoreCase = true) && passStr == "admin123") {
                            // Pakai id positif agar dianggap logged in
                            session.setUser(id = 9_999_999L, name = "Admin", isAdmin = true)
                            AnnouncementScheduler.schedule(ctx)
                            onLogin()
                            return@launch
                        }

                        // ==== 2) User biasa lewat AuthRepository ====
                        val user = auth.login(emailStr, passStr)
                        if (user != null) {
                            session.setUser(id = user.id, name = user.name, isAdmin = false)
                            AnnouncementScheduler.schedule(ctx)
                            onLogin() // nav ke Home (clear backstack)
                        } else {
                            snackbarHostState.showSnackbar("Invalid email or password")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(28.dp)
            ) { Text("Log In") }

            Spacer(Modifier.weight(1f))

            Text(
                text = "Don't have an account?",
                color = AppColors.TextSecondary,
                textAlign = TextAlign.Center
            )
            TextButton(onClick = onRegisterClick) { Text("Register", fontWeight = FontWeight.Bold) }

            Spacer(Modifier.height(24.dp))
        }
    }
}
