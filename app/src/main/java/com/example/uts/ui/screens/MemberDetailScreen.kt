package com.example.uts.ui.screens

import android.content.Intent
import android.net.Uri
import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Edit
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
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors
import kotlinx.coroutines.flow.collectLatest
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun MemberDetailScreen(
    memberId: String,
    onBack: () -> Unit = {},
    onEdit: (String) -> Unit = {}
) {
    val app = LocalContext.current.applicationContext as Application
    val repo = remember { ServiceLocator.provideRepository(app) }
    val session = remember { ServiceLocator.provideSession(app) }

    // ambil semua member lalu cari yang cocok id-nya
    val members by remember { repo.observeMembers() }.collectAsState(initial = emptyList())
    val member: MemberEntity? = remember(members, memberId) {
        members.firstOrNull { it.id.toString() == memberId }
    }

    // amati role admin
    val isAdmin by session.isAdminFlow.collectAsState(initial = false)

    val today = remember { LocalDate.now() }
    val isBirthdayToday = remember(member, today) {
        member?.birthDate?.let { it.month == today.month && it.dayOfMonth == today.dayOfMonth } == true
    }

    var showGreeting by remember { mutableStateOf(false) }
    val ctx = LocalContext.current

    Scaffold(
        topBar = {
            TopBar(
                title = "Member Details",
                onBack = onBack,
                actions = {
                    if (isAdmin && member != null) {
                        IconButton(onClick = { onEdit(member.id.toString()) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    }
                }
            )
        },
        containerColor = AppColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            // Avatar + nama + tanggal (diposisikan tengah, tidak terlalu atas)
            Surface(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape),
                color = AppColors.PrimaryBlue
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = member?.name?.firstOrNull()?.uppercase() ?: "-",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                member?.name ?: "Unknown",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Birthday: " + (member?.birthDate?.format(DateTimeFormatter.ofPattern("MMM d, yyyy")) ?: "-"),
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.TextSecondary
            )

            Spacer(Modifier.height(20.dp))

            // Contact card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row {
                        Text("Email", style = MaterialTheme.typography.labelMedium, color = AppColors.TextSecondary)
                    }
                    Text(member?.email ?: "-", style = MaterialTheme.typography.bodyLarge)

                    Spacer(Modifier.height(8.dp))

                    Row {
                        Text("Phone", style = MaterialTheme.typography.labelMedium, color = AppColors.TextSecondary)
                    }
                    Text(member?.phone ?: "-", style = MaterialTheme.typography.bodyLarge)
                }
            }

            Spacer(Modifier.height(20.dp))

            // Hanya muncul jika HARI INI adalah ulang tahunnya
            if (isBirthdayToday && member != null) {
                Button(
                    onClick = { showGreeting = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryBlue)
                ) {
                    Icon(Icons.Default.Cake, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Send Greeting", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // Dialog template ucapan (share intent)
    if (showGreeting && member != null) {
        AlertDialog(
            onDismissRequest = { showGreeting = false },
            confirmButton = {},
            title = { Text("Send Greeting") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val templates = listOf(
                        "Selamat ulang tahun, semoga sehat selalu!",
                        "Happy Birthday! Wish you all the best 🎉",
                        "Semoga panjang umur dan sukses selalu!"
                    )
                    templates.forEach { msg ->
                        OutlinedButton(
                            onClick = {
                                showGreeting = false
                                shareGreeting(ctx, "${member.name}, $msg")
                            }
                        ) { Text(msg) }
                    }
                }
            }
        )
    }
}

/* ---------- helpers ---------- */

private fun shareGreeting(ctx: android.content.Context, message: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    ctx.startActivity(Intent.createChooser(intent, "Send greeting"))
}
