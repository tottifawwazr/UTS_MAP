package com.example.uts.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.uts.ui.components.TopBar

@Composable
fun CommunityManagementScreen(onBack: () -> Unit = {}) {
    var name by remember { mutableStateOf("Komunitas") }
    var description by remember { mutableStateOf("Pengingat HUT Anggota Komunitas") }
    var logoUrl by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopBar("Community Management", onBack = onBack) }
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp))
                    .clickable { /* TODO: pick logo */ },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Image, null)
                    Spacer(Modifier.height(6.dp))
                    Text(if (logoUrl.isEmpty()) "Upload Logo" else "Change Logo")
                }
            }

            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Community Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description, onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                minLines = 4
            )

            Button(
                onClick = { saved = true },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Save Changes") }

            if (saved) Snackbar { Text("Community updated (dummy)") }
        }
    }
}
