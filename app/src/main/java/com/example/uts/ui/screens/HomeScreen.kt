package com.example.uts.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Upcoming
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors

data class DummyMember(
    val id: String,
    val name: String,
    val date: String,
    val isToday: Boolean = false
)

@Composable
fun HomeScreen(
    onMemberClick: (String) -> Unit = {},
    onStatisticsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val members = remember {
        listOf(
            DummyMember("10", "Aiden Brooks", "Oct 10, 2025", true),
            DummyMember("1", "Sophia Carter", "Oct 12, 2025"),
            DummyMember("6", "Liam Foster", "Oct 14, 2025"),
        )
    }
    val todayBirthdays = members.filter { it.isToday }
    val upcomingBirthdays = members.filterNot { it.isToday }

    Scaffold(
        topBar = { TopBar(title = "Home") },
        containerColor = AppColors.Background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header profil (klik untuk ke Edit Profile)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onProfileClick() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        color = AppColors.LightBlue,
                        shape = CircleShape
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("A", color = AppColors.PrimaryBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Hi, Alex", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Home", color = AppColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // 3 kartu statistik kecil
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SimpleStatCard(
                        title = "Total Members",
                        value = "10",
                        icon = Icons.Default.People,
                        modifier = Modifier.weight(1f)
                    )
                    SimpleStatCard(
                        title = "This Month",
                        value = "3",
                        icon = Icons.Default.CalendarMonth,
                        modifier = Modifier.weight(1f)
                    )
                    SimpleStatCard(
                        title = "Upcoming",
                        value = "2",
                        icon = Icons.Default.Upcoming,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Today
            if (todayBirthdays.isNotEmpty()) {
                item { SectionTitle("Today’s Birthday") }
                items(todayBirthdays) { member ->
                    MemberItem(member) { onMemberClick(member.id) }
                }
            }

            // Upcoming
            if (upcomingBirthdays.isNotEmpty()) {
                item { SectionTitle("Upcoming Birthdays") }
                items(upcomingBirthdays) { member ->
                    MemberItem(member) { onMemberClick(member.id) }
                }
            }

            // Summary (kartu angka + Statistics)
            item { SectionTitle("Summary") }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Total members (angka besar)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Members", color = AppColors.TextSecondary)
                            Text(
                                "125",
                                style = MaterialTheme.typography.headlineLarge,
                                color = AppColors.PrimaryBlue,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Statistics (klik menuju halaman statistik)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp)
                            .clickable { onStatisticsClick() },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.LightBlue),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.BarChart,
                                    contentDescription = null,
                                    tint = AppColors.PrimaryBlue
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Statistics",
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.PrimaryBlue
                                )
                            }
                            Text(
                                "View community insights",
                                color = AppColors.TextSecondary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = AppColors.TextPrimary
    )
}

@Composable
private fun SimpleStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = AppColors.PrimaryBlue)
            Text(title, color = AppColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
            Text(value, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MemberItem(member: DummyMember, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (member.isToday) AppColors.LightBlue else AppColors.CardWhite
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                color = AppColors.LightBlue
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        member.name.first().toString(),
                        color = AppColors.PrimaryBlue,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(member.name, fontWeight = FontWeight.SemiBold)
                Text(member.date, color = AppColors.TextSecondary)
            }
        }
    }
}
