package com.example.uts.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors

@Composable
fun StatisticsScreen(onBack: () -> Unit = {}) {
    val byMonth = remember {
        // (label, count, percent[0f..1f])
        listOf(
            Triple("Jan", 5, 0.50f),
            Triple("Feb", 3, 0.30f),
            Triple("Mar", 10, 1.00f),
            Triple("Apr", 6, 0.60f),
            Triple("May", 5, 0.50f),
            Triple("Jun", 6, 0.60f),
            Triple("Jul", 1, 0.10f),
        )
    }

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
            // Dua kartu angka
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatNumberCard("Total Members", "120", Modifier.weight(1f))
                StatNumberCard("This Month", "10", Modifier.weight(1f))
            }

            Text("Birthdays by Month", style = MaterialTheme.typography.titleMedium)

            // Daftar progress bar
            Card(
                colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    byMonth.forEach { (label, count, pct) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(label, modifier = Modifier.width(32.dp), color = AppColors.TextSecondary)
                            LinearProgressIndicator(
                                progress = { pct },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp),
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
