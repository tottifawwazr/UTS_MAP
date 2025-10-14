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
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors
import java.time.LocalDate
import java.time.Month

@Composable
fun StatisticsScreen(onBack: () -> Unit = {}) {
    val app = LocalContext.current.applicationContext as Application
    val repo = remember { ServiceLocator.provideRepository(app) }
    val members by repo.observeMembers().collectAsState(initial = emptyList())

    val total = members.size
    val now = LocalDate.now()
    val thisMonth = members.count { it.birthDate.month == now.month }
    val thisWeek = members.count {
        val d = it.birthDate.withYear(now.year)
        val start = now.with(java.time.DayOfWeek.MONDAY)
        val end = start.plusDays(6)
        !d.isBefore(start) && !d.isAfter(end)
    }
    val byMonth = remember(members) {
        Month.values().associateWith { m -> members.count { it.birthDate.month == m } }
    }
    val maxCount = (byMonth.values.maxOrNull() ?: 1).coerceAtLeast(1)

    Scaffold(
        topBar = { TopBar(title = "Statistics", onBack = onBack) },
        containerColor = AppColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatNumberCard("Total Members", total.toString(), Modifier.weight(1f))
                StatNumberCard("This Month", thisMonth.toString(), Modifier.weight(1f))
                StatNumberCard("This Week", thisWeek.toString(), Modifier.weight(1f))
            }

            Text("Birthdays by Month", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            Card(
                colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Month.values().forEach { m ->
                        val count = byMonth[m] ?: 0
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(m.name.take(3), modifier = Modifier.width(32.dp), color = AppColors.TextSecondary)
                            LinearProgressIndicator(
                                progress = { count.toFloat() / maxCount.toFloat() },
                                modifier = Modifier.weight(1f).height(8.dp),
                                color = AppColors.PrimaryBlue,
                                trackColor = AppColors.Background
                            )
                            Text("$count", color = AppColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatNumberCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = AppColors.TextSecondary)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = AppColors.TextPrimary)
        }
    }
}
