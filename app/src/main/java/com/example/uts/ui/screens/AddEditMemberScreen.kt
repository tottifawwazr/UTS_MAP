package com.example.uts.ui.screens

import android.app.Application
import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.uts.ServiceLocator
import com.example.uts.data.local.entity.MemberEntity
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar

@Composable
fun AddEditMemberScreen(
    isEditMode: Boolean = false,
    existingId: Long? = null,
    onBack: () -> Unit = {}
) {
    val app = LocalContext.current.applicationContext as Application
    val repo = remember { ServiceLocator.provideRepository(app) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf(LocalDate.now()) }
    var saving by remember { mutableStateOf(false) }

    val dateText = remember(birthDate) {
        birthDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
    }

    Scaffold(
        topBar = {
            TopBar(
                title = if (isEditMode) "Edit Member" else "Add Member",
                onBack = onBack
            )
        },
        containerColor = AppColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.LightBlue)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = AppColors.PrimaryBlue)
                        Spacer(Modifier.height(6.dp))
                        Text("Upload Photo", color = AppColors.PrimaryBlue)
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = dateText,
                onValueChange = {},
                label = { Text("Birth Date") },
                trailingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        showDatePickerDialog(
                            initial = birthDate,
                            onShow = { y, m, d ->
                                DatePickerDialog(
                                    context,
                                    { _, yy, mm, dd ->
                                        birthDate = LocalDate.of(yy, mm + 1, dd)
                                    },
                                    y, m, d
                                ).show()
                            },
                            onPicked = { /* not used here */ }
                        )
                    },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledContainerColor = AppColors.CardWhite,
                    disabledTextColor = LocalContentColor.current
                )
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    scope.launch {
                        saving = true
                        try {
                            val entity = MemberEntity(
                                id = existingId ?: 0L,
                                name = name.trim(),
                                email = email.trim(), // wajib non-null
                                phone = phone.trim().ifBlank { null },
                                birthDate = birthDate
                            )
                            repo.upsertMember(entity)      // kontrak CloudRepository (Unit)
                            onBack()
                        } finally {
                            saving = false
                        }
                    }
                },
                enabled = name.isNotBlank() && email.isNotBlank() && !saving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (saving) "Saving..." else "Save Member", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun showDatePickerDialog(
    onPicked: (LocalDate) -> Unit = {},
    initial: LocalDate,
    onShow: (year: Int, month0: Int, day: Int) -> Unit
) {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, initial.year)
        set(Calendar.MONTH, initial.monthValue - 1)
        set(Calendar.DAY_OF_MONTH, initial.dayOfMonth)
    }
    onShow(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
}
