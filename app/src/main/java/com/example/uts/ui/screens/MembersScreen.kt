package com.example.uts.ui.screens

import android.app.Application
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uts.ServiceLocator
import com.example.uts.data.local.AppDatabase
import com.example.uts.data.local.entity.MemberEntity
import com.example.uts.ui.components.MemberCard
import com.example.uts.ui.theme.AppColors
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(
    onMemberClick: (Long) -> Unit,
    onAddMember: () -> Unit = {}   // ⬅️ bikin opsional biar MainActivity mu nggak error
) {
    val vm: MembersViewModel = viewModel()
    val search by vm.search.collectAsState()
    val members by vm.members.collectAsState()

    val app = LocalContext.current.applicationContext as Application
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snack = remember { SnackbarHostState() }

    val session = remember { ServiceLocator.provideSession(app) }
    val isAdmin by session.isAdminFlow.collectAsState(initial = false)

    val repo = remember { ServiceLocator.provideRepository(app) }
    val db = remember { AppDatabase.get(context) }
    val memberDao = remember { db.memberDao() }

    var confirmId by remember { mutableStateOf<Long?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val all = memberDao.getAllOnce()
                val ok = com.example.uts.util.ExportUtil
                    .exportMembersToCsv(context, uri, all)
                snack.showSnackbar(if (ok) "Exported members.csv" else "Export failed")
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Members") },
                actions = {
                    if (isAdmin) {
                        TextButton(onClick = { exportLauncher.launch(null) }) { Text("Export CSV") }
                        TextButton(onClick = onAddMember) { Text("Add") }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snack) },
        containerColor = AppColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { vm.setQuery(it) },
                placeholder = { Text("Search members") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = AppColors.CardWhite,
                    unfocusedContainerColor = AppColors.CardWhite
                ),
                singleLine = true
            )

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = members, key = { it.id }) { m: MemberEntity ->
                    if (isAdmin) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                MemberCard(
                                    name = m.name,
                                    dateText = m.birthDate.formatShort(),
                                    onClick = { onMemberClick(m.id) }
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            FilledTonalIconButton(
                                onClick = { confirmId = m.id },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = AppColors.LightBlue
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = AppColors.PrimaryBlue
                                )
                            }
                        }
                    } else {
                        MemberCard(
                            name = m.name,
                            dateText = m.birthDate.formatShort(),
                            onClick = { onMemberClick(m.id) }
                        )
                    }
                }

                if (members.isEmpty()) {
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

        if (confirmId != null) {
            AlertDialog(
                onDismissRequest = { confirmId = null },
                title = { Text("Delete member?") },
                text = { Text("This action cannot be undone.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val id = confirmId ?: return@TextButton
                            scope.launch {
                                try { repo.deleteMember(id) } finally { confirmId = null }
                            }
                        }
                    ) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { confirmId = null }) { Text("Cancel") }
                }
            )
        }
    }
}

/* ---------- util ---------- */
private val uiDateFmt = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
private fun java.time.LocalDate.formatShort(): String = uiDateFmt.format(this)
