package com.example.uts.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors

@Composable
fun SettingsScreen() {
    // State dummy sesuai HTML: toggle H-1 aktif, H-3 & H0 mati; dark mode mati
    var remindH1 by remember { mutableStateOf(true) }
    var remindH3 by remember { mutableStateOf(false) }
    var remindH0 by remember { mutableStateOf(false) }
    var darkMode by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopBar(title = "Settings") },
        containerColor = AppColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Notifications section
            Text("Notifications", style = MaterialTheme.typography.headlineSmall)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingsSwitchRow(
                    title = "Birthday Reminders",
                    subtitle = "1 day before",
                    checked = remindH1,
                    onChange = { remindH1 = it }
                )
                SettingsSwitchRow(
                    title = "Birthday Reminders",
                    subtitle = "3 days before",
                    checked = remindH3,
                    onChange = { remindH3 = it }
                )
                SettingsSwitchRow(
                    title = "Birthday Reminders",
                    subtitle = "On the day",
                    checked = remindH0,
                    onChange = { remindH0 = it }
                )
            }

            // General section
            Text("General", style = MaterialTheme.typography.headlineSmall)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingsSwitchRow(
                    title = "Dark Mode",
                    subtitle = null,
                    checked = darkMode,
                    onChange = { darkMode = it }
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                    elevation = CardDefaults.cardElevation(1.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("App Version")
                        Text("1.0.0", color = AppColors.TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                if (subtitle != null) {
                    Text(subtitle, color = AppColors.TextSecondary)
                }
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}
