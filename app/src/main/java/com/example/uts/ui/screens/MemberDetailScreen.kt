package com.example.uts.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class MemberDetailUi(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val birthDate: LocalDate
)

@Composable
fun MemberDetailScreen(
    memberId: String = "1",
    onBack: () -> Unit = {},
    onEdit: (String) -> Unit = {},
    onSendGreeting: (MemberDetailUi) -> Unit = {}
) {
    // Dummy mapping sesuai memberId
    val member = remember(memberId) {
        when (memberId) {
            "10" -> MemberDetailUi(
                id = "10",
                name = "Aiden Brooks",
                email = "aiden.b@email.com",
                phone = "+1 (555) 123-4567",
                birthDate = LocalDate.of(1997, 10, 3)
            )
            else -> MemberDetailUi(
                id = "1",
                name = "Sophia Carter",
                email = "sophia.carter@email.com",
                phone = "+1 (555) 123-4567",
                birthDate = LocalDate.of(1992, 7, 15)
            )
        }
    }

    Scaffold(
        topBar = {
            TopBar(
                title = "Member Details",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { onEdit(member.id) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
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

            // Avatar
            Surface(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape),
                color = AppColors.PrimaryBlue
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = member.name.first().toString(),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(member.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Birthday: ${member.birthDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))}",
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.TextSecondary
            )

            Spacer(Modifier.height(24.dp))

            // Contact card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                elevation = CardDefaults.cardElevation(4.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Email, contentDescription = null, tint = AppColors.PrimaryBlue)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Email", style = MaterialTheme.typography.labelMedium, color = AppColors.TextSecondary)
                            Text(member.email, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = AppColors.PrimaryBlue)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Phone", style = MaterialTheme.typography.labelMedium, color = AppColors.TextSecondary)
                            Text(member.phone, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Send Greeting
            Button(
                onClick = { onSendGreeting(member) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryBlue)
            ) {
                Icon(Icons.Default.Cake, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Send Greeting", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
