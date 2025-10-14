package com.example.uts.ui.screens

import android.app.Application
import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.uts.ServiceLocator
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar

@Composable
fun EditProfileScreen(
    onBack: () -> Unit = {}
) {
    val app = LocalContext.current.applicationContext as Application
    val ctx = LocalContext.current
    val auth = remember { ServiceLocator.provideAuthRepository(app) }
    val session = remember { ServiceLocator.provideSession(app) }
    val scope = rememberCoroutineScope()
    val snack = remember { SnackbarHostState() }

    // userId sekali
    val userId by produceState<Long?>(initialValue = null) { value = session.getUserId() }

    // observe user
    val userFlow = remember(userId) { userId?.let { auth.observeUser(it) } }
    val user by userFlow?.collectAsState(initial = null) ?: remember { mutableStateOf(null) }

    // form state (seed dari DB)
    var name by remember(user) { mutableStateOf(user?.name ?: "") }
    var email by remember(user) { mutableStateOf(user?.email ?: "") }
    var birthDate by remember(user) { mutableStateOf(user?.birthDate) } // LocalDate?
    var photoUri by remember(user) { mutableStateOf(user?.photoUri?.let(Uri::parse)) } // Uri? untuk picker lokal

    val dateFmt = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

    fun pickBirthDate() {
        val cal = Calendar.getInstance()
        if (birthDate != null) {
            cal.set(birthDate!!.year, birthDate!!.monthValue - 1, birthDate!!.dayOfMonth)
        } else cal.add(Calendar.YEAR, -18)
        DatePickerDialog(
            ctx,
            { _, y, m, d -> birthDate = LocalDate.of(y, m + 1, d) },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).apply { datePicker.maxDate = System.currentTimeMillis() }.show()
    }

    // gallery picker
    val pickImage = rememberLauncherForActivityResult(GetContent()) { uri ->
        if (uri != null) photoUri = uri
    }

    Scaffold(
        topBar = { TopBar(title = "Edit Profile", onBack = onBack) },
        snackbarHost = { SnackbarHost(snack) },
        containerColor = AppColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Avatar (klik untuk ganti dari galeri)
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .clickable { pickImage.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (photoUri != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(ctx)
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
                        modifier = Modifier.fillMaxSize(),
                        shape = CircleShape,
                        color = AppColors.LightBlue
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                (name.ifBlank { "A" }).first().toString(),
                                color = AppColors.PrimaryBlue,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Text(
                if (name.isBlank()) "—" else name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Name") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = birthDate?.format(dateFmt).orEmpty(),
                    onValueChange = {},
                    label = { Text("Birth Date") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { pickBirthDate() },
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            // ================== SAVE BUTTON (dengan upload Storage) ==================
            Button(
                onClick = {
                    scope.launch {
                        val id = userId
                        val current = user
                        if (id == null || current == null) {
                            snack.showSnackbar("No active user session")
                            return@launch
                        }
                        if (name.isBlank() || email.isBlank()) {
                            snack.showSnackbar("Name and email are required")
                            return@launch
                        }
                        try {
                            val repo = ServiceLocator.provideRepository(app)

                            // Jika ada foto baru dari picker, upload dulu lalu pakai URL download
                            val finalPhotoUrl: String? = if (photoUri != null) {
                                try {
                                    repo.uploadProfilePhoto(id, photoUri!!)
                                } catch (_: Throwable) {
                                    null // gagal upload → lanjut tanpa ganti foto
                                }
                            } else {
                                current.photoUri // pakai yang lama
                            }

                            val updated = current.copy(
                                name = name.trim(),
                                email = email.trim(),
                                birthDate = birthDate ?: current.birthDate,
                                // Simpan URL hasil upload (atau tetap yang lama)
                                photoUri = finalPhotoUrl
                            )

                            auth.updateUser(updated)
                            session.updateName(updated.name)
                            snack.showSnackbar("Profile updated")
                            onBack()
                        } catch (_: Throwable) {
                            snack.showSnackbar("Failed to update profile")
                        }
                    }
                },
                enabled = user != null && name.isNotBlank() && email.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Changes")
            }
        }
    }
}
