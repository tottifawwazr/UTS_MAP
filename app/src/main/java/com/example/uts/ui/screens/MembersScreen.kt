package com.example.uts.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.uts.ui.components.MemberCard
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors

data class MemberUi(
    val id: String,
    val name: String,
    val dateText: String
)

@Composable
fun MembersScreen(
    onMemberClick: (id: String) -> Unit = {},
    onAddClick: () -> Unit = {}
) {
    var search by remember { mutableStateOf("") }

    val members = remember {
        listOf(
            MemberUi("1", "Sophia Carter", "Jan 15"),
            MemberUi("2", "Ethan Bennett", "Feb 22"),
            MemberUi("3", "Olivia Hayes", "Mar 10"),
            MemberUi("4", "Noah Parker", "Apr 5"),
            MemberUi("5", "Ava Thompson", "May 18"),
            MemberUi("6", "Liam Foster", "Jun 29"),
            MemberUi("7", "Isabella Reed", "Jul 7"),
            MemberUi("8", "Jackson Cole", "Aug 12"),
            MemberUi("9", "Mia Hughes", "Sep 20"),
            MemberUi("10","Aiden Brooks", "Oct 3")
        )
    }

    val filtered = remember(search, members) {
        if (search.isBlank()) members
        else members.filter { it.name.contains(search, ignoreCase = true) }
    }

    Scaffold(
        topBar = { TopBar(title = "Members") },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = AppColors.PrimaryBlue,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) { Icon(Icons.Default.Add, contentDescription = "Add Member") }
        },
        containerColor = AppColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
        ) {
            // Search
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search members") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = AppColors.CardWhite,
                    unfocusedContainerColor = AppColors.CardWhite
                )
            )

            // List
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { m ->
                    MemberCard(
                        name = m.name,
                        dateText = m.dateText,
                        onClick = { onMemberClick(m.id) }
                    )
                }
                if (filtered.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No members found", color = AppColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
