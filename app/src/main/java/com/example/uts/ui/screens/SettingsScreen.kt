package com.example.uts.ui.screens

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.uts.ServiceLocator
import com.example.uts.data.local.AppDatabase
import com.example.uts.data.local.entity.NotificationSettingEntity
import com.example.uts.notify.AnnouncementScheduler
import com.example.uts.notify.ReminderScheduler
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    onLoggedOut: () -> Unit = {}
) {
    val app = LocalContext.current.applicationContext as Application
    val session = remember { ServiceLocator.provideSession(app) }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    // Load once from DB, then local state mirrors the values
    val setting by produceState<NotificationSettingEntity?>(initialValue = null, key1 = Unit) {
        value = withContext(Dispatchers.IO) { AppDatabase.get(ctx).notificationSettingDao().getOnce() }
    }

    var h1 by remember(setting) { mutableStateOf(setting?.remindDayBefore ?: true) }
    var h3 by remember(setting) { mutableStateOf(setting?.remindThreeDaysBefore ?: false) }
    var h0 by remember(setting) { mutableStateOf(setting?.remindOnDay ?: true) }

    fun persistAndReschedule() {
        scope.launch(Dispatchers.IO) {
            AppDatabase.get(ctx).notificationSettingDao().upsert(
                NotificationSettingEntity(
                    remindDayBefore = h1,
                    remindThreeDaysBefore = h3,
                    remindOnDay = h0
                )
            )
            // If at least one channel is ON, keep the worker scheduled. Otherwise cancel it.
            if (h1 || h3 || h0) ReminderScheduler.scheduleDaily(ctx) else ReminderScheduler.cancel(ctx)
        }
    }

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

            Text("Notifications", style = MaterialTheme.typography.headlineSmall)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingsSwitchRow(
                    title = "Birthday Reminders",
                    subtitle = "1 day before",
                    checked = h1,
                    onChange = { h1 = it; persistAndReschedule() }
                )
                SettingsSwitchRow(
                    title = "Birthday Reminders",
                    subtitle = "3 days before",
                    checked = h3,
                    onChange = { h3 = it; persistAndReschedule() }
                )
                SettingsSwitchRow(
                    title = "Birthday Reminders",
                    subtitle = "On the day",
                    checked = h0,
                    onChange = { h0 = it; persistAndReschedule() }
                )
            }

            Text("General", style = MaterialTheme.typography.headlineSmall)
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

            // Logout
            Button(
                onClick = {
                    scope.launch {
                        // Bersihkan sesi
                        session.clear()
                        // Batalkan semua worker terkait (Announcement + Reminder)
                        AnnouncementScheduler.cancel(ctx)
                        ReminderScheduler.cancel(ctx)

                        onLoggedOut()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Log out")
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
                if (subtitle != null) Text(subtitle, color = AppColors.TextSecondary)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}
