package com.example.uts.ui.screens

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.uts.ServiceLocator
import com.example.uts.data.local.entity.CommunityEntity
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors
import kotlinx.coroutines.launch

@Composable
fun CommunityEditScreen(onBack: () -> Unit = {}) {
    val app = LocalContext.current.applicationContext as Application
    // Repo yang mengimplement CloudRepository versi BARU (di package repo/*)
    val repo = remember { ServiceLocator.provideRepository(app) }
    val scope = rememberCoroutineScope()
    val snack = remember { SnackbarHostState() }

    // Ambil snapshot awal dari DB/Cloud
    val community by repo.observeCommunity().collectAsState(initial = null)

    var name by remember(community) { mutableStateOf(community?.name ?: "") }
    var description by remember(community) { mutableStateOf(community?.description ?: "") }
    var eventName by remember(community) { mutableStateOf(community?.nextEventName ?: "") }
    var lat by remember(community) { mutableStateOf(community?.nextEventLat?.toString().orEmpty()) }
    var lng by remember(community) { mutableStateOf(community?.nextEventLng?.toString().orEmpty()) }

    Scaffold(
        topBar = { TopBar(title = "Edit Community", onBack = onBack) },
        snackbarHost = { SnackbarHost(snack) },
        containerColor = AppColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = eventName,
                onValueChange = { eventName = it },
                label = { Text("Next Event Name (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = lat,
                    onValueChange = { lat = it },
                    label = { Text("Lat (optional)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = lng,
                    onValueChange = { lng = it },
                    label = { Text("Lng (optional)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    scope.launch {
                        try {
                            val c = CommunityEntity(
                                id = 1,
                                name = name.trim(),
                                description = description.trim(),
                                logoUrl = community?.logoUrl,
                                nextEventName = eventName.trim().ifBlank { null },
                                nextEventLat = lat.toDoubleOrNull(),
                                nextEventLng = lng.toDoubleOrNull()
                            )
                            // PENTING: gunakan updateCommunity() (Unit)
                            repo.updateCommunity(c)
                            snack.showSnackbar("Community updated")
                            onBack()
                        } catch (_: Throwable) {
                            snack.showSnackbar("Failed to update")
                        }
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
