package com.example.uts.ui.screens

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
import androidx.compose.ui.unit.dp
import com.example.uts.ui.components.TopBar
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun AddEditMemberScreen(
    isEditMode: Boolean = false,
    onBack: () -> Unit = {}
) {
    var name by remember { mutableStateOf(if (isEditMode) "Contoh Nama" else "") }
    var contact by remember { mutableStateOf(if (isEditMode) "contoh@email.com" else "") }
    var birthDate by remember { mutableStateOf(LocalDate.now()) }
    var showSaved by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopBar(title = if (isEditMode) "Edit Member" else "Add Member", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Upload photo (placeholder)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp))
                    .clickable { /* TODO: open image picker */ },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.height(6.dp))
                    Text("Upload Photo")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = contact,
                onValueChange = { contact = it },
                label = { Text("Contact") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = birthDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
                onValueChange = {},
                label = { Text("Birth Date") },
                trailingIcon = { Icon(Icons.Default.CalendarToday, null) },
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { /* TODO: date picker */ },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Button(
                onClick = { showSaved = true },
                enabled = name.isNotBlank() && contact.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Save Member") }

            if (showSaved) Snackbar { Text("Saved (dummy)") }
        }
    }
}
