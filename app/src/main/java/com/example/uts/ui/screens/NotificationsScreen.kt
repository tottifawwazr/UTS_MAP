package com.example.uts.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors

private data class NotifItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val isUnread: Boolean = false, // dot biru
    val avatarInitial: String
)

@Composable
fun NotificationsScreen() {
    val today = remember {
        listOf(
            NotifItem("1", "Sophia's birthday", "Tomorrow", isUnread = true, avatarInitial = "S"),
            NotifItem("2", "Send a birthday greeting to Liam", "Tomorrow", isUnread = true, avatarInitial = "L"),
        )
    }
    val earlier = remember {
        listOf(
            NotifItem("3", "Send a birthday greeting to Ethan", "Yesterday", avatarInitial = "E"),
            NotifItem("4", "Send a birthday greeting to Olivia", "Yesterday", avatarInitial = "O"),
        )
    }

    Scaffold(
        topBar = { TopBar(title = "Notifications") },
        containerColor = AppColors.Background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Today
            item { NotifSectionTitle("Today") }
            items(today, key = { it.id }) { n ->
                NotifRow(item = n)
            }

            // Earlier
            item { NotifSectionTitle("Earlier") }
            items(earlier, key = { it.id }) { n ->
                NotifRow(item = n)
            }
        }
    }
}

@Composable
private fun NotifSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = AppColors.TextPrimary
    )
}

@Composable
private fun NotifRow(item: NotifItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Surface(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
                color = AppColors.LightBlue
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        item.avatarInitial,
                        color = AppColors.PrimaryBlue,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.title, fontWeight = FontWeight.SemiBold)
                Text(item.subtitle, color = AppColors.TextSecondary)
            }
            if (item.isUnread) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(AppColors.PrimaryBlue)
                )
            }
        }
    }
}
