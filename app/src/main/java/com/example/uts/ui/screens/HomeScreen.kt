package com.example.uts.ui.screens

import android.app.Application
import android.net.Uri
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.uts.ServiceLocator
import com.example.uts.data.local.entity.MemberEntity
import com.example.uts.ui.theme.AppColors
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HomeScreen(
    onMemberClick: (String) -> Unit,
    onStatisticsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onCommunityClick: () -> Unit,
    onCommunityEditClick: () -> Unit, // NEW
) {
    val app = LocalContext.current.applicationContext as Application
    val vm: HomeViewModel = viewModel(factory = HomeVMFactory(app))
    val state by vm.ui.collectAsState()

    // --- Session & user dari DB ---
    val session = remember { ServiceLocator.provideSession(app) }
    val auth = remember { ServiceLocator.provideAuthRepository(app) }

    // === FLAG ADMIN (hanya admin yg lihat tombol Edit Community) ===
    val isAdmin by session.isAdminFlow.collectAsState(initial = false)

    // nama dari session (flow String?) -> jadikan non-null dengan default "User"
    val nameFromSession by session.userNameFlow.collectAsState(initial = "User")
    val nameFromSessionNonNull = nameFromSession ?: "User"

    // ambil userId sekali (hindari race)
    val userId by produceState<Long?>(initialValue = null) { value = session.getUserId() }

    // flow user dari DB, kalau userId ada
    val userFlow = remember(userId) { userId?.let { auth.observeUser(it) } }
    // state user (nullable). Jika flow null, pakai state dummy null.
    val user by (userFlow?.collectAsState(initial = null) ?: remember { mutableStateOf(null) })

    // DISPLAY NAME non-null (utamakan nama dari DB jika ada & tidak blank)
    val displayName: String =
        user?.name?.let { if (it.isNotBlank()) it else null } ?: nameFromSessionNonNull

    // PHOTO URI (kalau ada)
    val photoUri = user?.photoUri?.let(Uri::parse)

    // Huruf avatar aman
    val avatarLetter = displayName.trim().ifEmpty { "U" }.first().toString()

    Scaffold(containerColor = AppColors.Background) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ===== Komunitas =====
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCommunityClick() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = CircleShape,
                            color = AppColors.LightBlue
                        ) { Box(contentAlignment = Alignment.Center) { Text("TI") } }

                        Spacer(Modifier.width(12.dp))

                        Column(Modifier.weight(1f)) {
                            Text("Tech Innovators", fontWeight = FontWeight.SemiBold)
                            Text("Tap to view community info", color = AppColors.TextSecondary)
                        }

                        // === Tombol khusus ADMIN ===
                        if (isAdmin) {
                            TextButton(onClick = onCommunityEditClick) { // <-- pakai handler edit
                                Text("Edit")
                            }
                        }
                    }
                }
            }

            // ===== Hi, user (klik → Edit Profile) =====
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onProfileClick() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                        ) {
                            if (photoUri != null) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(photoUri)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Profile photo",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else {
                                Surface(
                                    color = AppColors.LightBlue,
                                    shape = CircleShape,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = avatarLetter,
                                            color = AppColors.PrimaryBlue,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(Modifier.weight(1f)) {
                            Text(text = "Welcome back,", color = AppColors.TextSecondary)
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // tombol kecil ke Edit Profile
                        TextButton(onClick = onProfileClick) { Text("Edit") }
                    }
                }
            }

            // ===== 3 widget mini: Total / This Month / This Week =====
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SmallStat("Total Members", state.totalMembers.toString(), Icons.Default.People, Modifier.weight(1f))
                    SmallStat("This Month", state.thisMonth.toString(), Icons.Default.CalendarMonth, Modifier.weight(1f))
                    SmallStat("This Week", state.thisWeek.toString(), Icons.Default.CalendarMonth, Modifier.weight(1f))
                }
            }

            // ===== Today’s Birthdays (selalu tampil; ada/tdk ada data) =====
            item { SectionTitle("Today’s Birthdays") }
            if (state.today.isEmpty()) {
                item { EmptyTodayCard() }
            } else {
                items(state.today) { m ->
                    BirthdayRow(m, isToday = true) { onMemberClick(m.id.toString()) }
                }
            }

            // ===== Upcoming Birthdays + Kalender (kalender SELALU tampil) =====
            item { SectionTitle("Upcoming Birthdays") }
            item {
                BirthdayCalendar(
                    month = YearMonth.now(),
                    markers = state.calendarMap,
                    onDayClick = { /* optional: filter list hari itu */ }
                )
            }
            // daftar minggu depan (jika ada)
            items(state.weekUpcoming) { m ->
                BirthdayRow(m, isToday = false) { onMemberClick(m.id.toString()) }
            }

            // ===== Statistics =====
            item { SectionTitle("Statistics") }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                        ) {
                            Text("Total Members", color = AppColors.TextSecondary)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                state.totalMembers.toString(),
                                style = MaterialTheme.typography.headlineLarge,
                                color = AppColors.PrimaryBlue,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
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
                            Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.BarChart, contentDescription = null, tint = AppColors.PrimaryBlue)
                                Spacer(Modifier.width(8.dp))
                                Text("Statistics", fontWeight = FontWeight.Bold, color = AppColors.PrimaryBlue)
                            }
                            Text("View community insights", color = AppColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

/* ======= UI helpers ======= */

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
}

@Composable
private fun SmallStat(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier
) {
    Card(
        modifier = modifier.height(96.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = AppColors.PrimaryBlue)
            Text(title, color = AppColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
            Text(value, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyTodayCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
                color = AppColors.LightBlue
            ) { Box(contentAlignment = Alignment.Center) { Text(":)") } }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("No birthdays today", fontWeight = FontWeight.SemiBold)
                Text("We’ll remind you when someone’s day arrives", color = AppColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun BirthdayRow(m: MemberEntity, isToday: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (isToday) AppColors.LightBlue else AppColors.CardWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                color = AppColors.LightBlue
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(m.name.first().toString(), color = AppColors.PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(m.name, fontWeight = FontWeight.SemiBold)
                val d = LocalDate.of(LocalDate.now().year, m.birthDate.month, m.birthDate.dayOfMonth)
                Text(d.toString(), color = AppColors.TextSecondary)
            }
        }
    }
}

/** Kalender sederhana dg marker dari DB – SELALU tampil */
@Composable
private fun BirthdayCalendar(
    month: YearMonth,
    markers: Map<LocalDate, List<MemberEntity>>,
    onDayClick: (LocalDate) -> Unit
) {
    val firstOfMonth = month.atDay(1)
    val firstDayIdx = (firstOfMonth.dayOfWeek.value % 7) // Senin=1..Minggu=7 → 0..6
    val days = month.lengthOfMonth()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.CardWhite)
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach {
                Text(it, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary)
            }
        }
        Spacer(Modifier.height(8.dp))

        var day = 1
        repeat(6) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                repeat(7) { col ->
                    val date: LocalDate? =
                        when {
                            it == 0 && col < (if (firstDayIdx == 0) 6 else firstDayIdx - 1) -> null
                            day > days -> null
                            else -> month.atDay(day++)
                        }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = date != null) { onDayClick(date!!) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (date == null) {
                            Spacer(Modifier.size(40.dp))
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(date.dayOfMonth.toString())
                                val list = markers[date].orEmpty()
                                if (list.isNotEmpty()) {
                                    Surface(
                                        modifier = Modifier.size(14.dp),
                                        shape = CircleShape,
                                        color = AppColors.LightBlue
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                list.first().name.first().toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AppColors.PrimaryBlue
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.height(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
