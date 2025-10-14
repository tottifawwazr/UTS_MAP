package com.example.uts.ui.screens

import android.app.Application
import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.uts.ServiceLocator
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar

@Composable
fun RegisterScreen(
    onRegister: () -> Unit,    // navigate ke Home (clear backstack) setelah sukses
    onBackToLogin: () -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val app = LocalContext.current.applicationContext as Application
    val auth = remember { ServiceLocator.provideAuthRepository(app) }
    val session = remember { ServiceLocator.provideSession(app) }
    val ctx = LocalContext.current

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    // === Birth Date state ===
    var birthDate by remember { mutableStateOf<LocalDate?>(null) }
    val dateFmt = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

    fun showBirthDatePicker() {
        val cal = Calendar.getInstance().apply {
            if (birthDate == null) {
                add(Calendar.YEAR, -18) // default 18 tahun lalu
            } else {
                set(birthDate!!.year, birthDate!!.monthValue - 1, birthDate!!.dayOfMonth)
            }
        }
        DatePickerDialog(
            ctx,
            { _, y, m, d -> birthDate = LocalDate.of(y, m + 1, d) },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).apply {
            // tanggal maksimal = hari ini (opsional)
            datePicker.maxDate = LocalDate.now()
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }.show()
    }

    Scaffold(
        topBar = { TopBar(title = "Create an account", onBack = onBackToLogin) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = AppColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Let's get you started!", color = AppColors.TextSecondary)

            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = email, onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = confirm, onValueChange = { confirm = it },
                label = { Text("Confirm Password") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // === Birth Date (read-only + buka dialog) ===
            OutlinedTextField(
                value = birthDate?.format(dateFmt) ?: "",
                onValueChange = { /* readOnly */ },
                label = { Text("Birth Date") },
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { showBirthDatePicker() }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showBirthDatePicker() },
                shape = RoundedCornerShape(12.dp)
            )

            Button(
                onClick = {
                    scope.launch {
                        when {
                            name.isBlank() || email.isBlank() || password.isBlank() || confirm.isBlank() ->
                                snackbar.showSnackbar("Please fill all fields")
                            password != confirm ->
                                snackbar.showSnackbar("Passwords do not match")
                            birthDate == null ->
                                snackbar.showSnackbar("Please select birth date")
                            else -> {
                                try {
                                    val user = auth.register(
                                        name = name,
                                        email = email,
                                        password = password,
                                        birthDate = birthDate!!
                                    )
                                    // simpan sesi dan navigate
                                    session.setUser(user.id, user.name)
                                    onRegister()
                                } catch (e: IllegalStateException) {
                                    snackbar.showSnackbar(e.message ?: "Registration failed")
                                } catch (_: Throwable) {
                                    snackbar.showSnackbar("Unexpected error")
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Register", fontWeight = FontWeight.Bold) }

            TextButton(
                onClick = onBackToLogin,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Back to Login", fontWeight = FontWeight.Bold) }
        }
    }
}
