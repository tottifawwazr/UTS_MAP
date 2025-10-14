package com.example.uts.ui.screens

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.uts.ServiceLocator
import com.example.uts.data.local.entity.MemberEntity
import com.example.uts.ui.theme.AppColors
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun NotificationsScreen(
    onMemberClick: (id: String) -> Unit = {}
) {
    val app = LocalContext.current.applicationContext as Application
    val ctx = LocalContext.current
    val repo = remember { ServiceLocator.provideRepository(app) }
    val session = remember { ServiceLocator.provideSession(app) }
    val isAdmin by session.isAdminFlow.collectAsState(initial = false)

    val allMembers by repo.observeMembers().collectAsState(initial = emptyList())

    val today = remember { LocalDate.now() }
    val thisMonth = remember { YearMonth.from(today) }

    fun MemberEntity.birthdayThisYear(): LocalDate =
        LocalDate.of(today.year, birthDate.month, birthDate.dayOfMonth)

    val todayList = remember(allMembers, today) {
        allMembers
            .filter { it.birthDate.month == today.month && it.birthDate.dayOfMonth == today.dayOfMonth }
            .sortedBy { it.name }
    }

    val weekRange = today.plusDays(1)..today.plusDays(7)
    val weekList = remember(allMembers, today) {
        allMembers
            .filter {
                val d = it.birthdayThisYear()
                !d.isBefore(weekRange.start) && !d.isAfter(weekRange.endInclusive)
            }
            .sortedBy { it.birthdayThisYear() }
    }

    val monthRest = remember(allMembers, today) {
        val firstOfMonth = thisMonth.atDay(1)
        val lastOfMonth = thisMonth.atEndOfMonth()
        allMembers
            .filter {
                val d = it.birthdayThisYear()
                !d.isBefore(firstOfMonth) && !d.isAfter(lastOfMonth) && d !in weekRange && d != today
            }
            .sortedBy { it.birthdayThisYear() }
    }

    Scaffold(containerColor = AppColors.Background) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Text("Notifications", style = MaterialTheme.typography.headlineSmall) }

            // Admin blast HANYA jika ADMIN dan ada yang ulang tahun HARI INI
            if (isAdmin && todayList.isNotEmpty()) {
                item {
                    val namesText = todayList.joinToString(", ") { it.name }
                    AdminBlastCard(
                        ctx = ctx,
                        message = "Jangan lupa mengucapkan ulang tahun ke $namesText."
                    )
                }
            }

            // Today
            item { SectionHeader("Today") }
            if (todayList.isEmpty()) {
                item { EmptyRow("Tidak ada yang berulang tahun hari ini") }
            } else {
                items(todayList, key = { it.id }) { m ->
                    NotificationRow(
                        title = "${m.name}'s birthday",
                        subtitle = "Today",
                        initial = m.name.first().uppercaseChar(),
                        onClick = { onMemberClick(m.id.toString()) },
                        showSend = true,
                        onSend = { shareText(ctx, buildGreeting(m.name)) }
                    )
                }
            }

            // This Week (tanpa tombol Send)
            item { SectionHeader("This Week") }
            if (weekList.isEmpty()) {
                item { EmptyRow("Tidak ada ulang tahun dalam 7 hari ke depan") }
            } else {
                items(weekList, key = { it.id }) { m ->
                    val d = m.birthdayThisYear()
                    NotificationRow(
                        title = "Send a birthday greeting to ${m.name}",
                        subtitle = humanizeDiff(today, d),
                        initial = m.name.first().uppercaseChar(),
                        onClick = { onMemberClick(m.id.toString()) },
                        showSend = false
                    )
                }
            }

            // This Month (tanpa tombol Send)
            item { SectionHeader("This Month") }
            if (monthRest.isEmpty()) {
                item { EmptyRow("Tidak ada ulang tahun lain bulan ini") }
            } else {
                items(monthRest, key = { it.id }) { m ->
                    val d = m.birthdayThisYear()
                    NotificationRow(
                        title = "Send a birthday greeting to ${m.name}",
                        subtitle = d.format(monthDayFmt),
                        initial = m.name.first().uppercaseChar(),
                        onClick = { onMemberClick(m.id.toString()) },
                        showSend = false
                    )
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

/* ========== UI PARTS ========== */

@Composable
private fun AdminBlastCard(ctx: Context, message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Campaign, contentDescription = null, tint = AppColors.PrimaryBlue)
                Spacer(Modifier.width(8.dp))
                Text("Admin Blast", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            OutlinedTextField(
                value = message,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                singleLine = false,
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = { shareText(ctx, message) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Send, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Send blast")
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun EmptyRow(text: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                color = AppColors.LightBlue
            ) { Box(contentAlignment = Alignment.Center) { Text(":)") } }
            Spacer(Modifier.width(12.dp))
            Text(text, color = AppColors.TextSecondary)
        }
    }
}

@Composable
private fun NotificationRow(
    title: String,
    subtitle: String,
    initial: Char,
    onClick: () -> Unit,
    showSend: Boolean,
    onSend: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
                color = AppColors.LightBlue
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(initial.toString(), color = AppColors.PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = AppColors.TextSecondary)
            }

            if (showSend && onSend != null) {
                TextButton(onClick = onSend) { Text("Send") }
            }
        }
    }
}

/* ========== HELPERS ========== */

private val monthDayFmt: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())

private fun buildGreeting(name: String) =
    "Selamat ulang tahun, $name! Semoga sehat selalu dan sukses ke depannya 🎉"

private fun shareText(ctx: Context, message: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    ctx.startActivity(Intent.createChooser(intent, "Send with"))
}

private fun humanizeDiff(today: LocalDate, date: LocalDate): String {
    val days = Period.between(today, date).days
    return when (days) {
        0 -> "Today"
        1 -> "Tomorrow"
        else -> "In $days days"
    }
}

private fun MemberEntity.birthdayThisYear(today: LocalDate = LocalDate.now()): LocalDate =
    LocalDate.of(today.year, birthDate.month, birthDate.dayOfMonth)
