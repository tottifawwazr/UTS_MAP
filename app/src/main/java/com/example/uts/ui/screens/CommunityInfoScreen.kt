package com.example.uts.ui.screens

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.uts.ServiceLocator
import com.example.uts.ui.components.TopBar
import com.example.uts.ui.theme.AppColors
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun CommunityInfoScreen(onBack: () -> Unit = {}) {
    val app = LocalContext.current.applicationContext as Application
    val repo = remember { ServiceLocator.provideRepository(app) }

    // LANGSUNG collect flow community dari repo (tanpa remember membungkus flownya)
    val community by repo.observeCommunity().collectAsState(initial = null)

    val name        = community?.name ?: "Community"
    val description = community?.description.orEmpty()
    val lat         = community?.nextEventLat
    val lng         = community?.nextEventLng
    val eventName   = community?.nextEventName ?: "Next Event"

    Scaffold(
        topBar = { TopBar(title = "Community Info", onBack = onBack) },
        containerColor = AppColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (description.isNotBlank()) {
                Text(text = description, color = AppColors.TextSecondary)
            }

            if (lat != null && lng != null) {
                val target = LatLng(lat, lng)
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(target, 16f)
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    GoogleMap(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        cameraPositionState = cameraPositionState
                    ) {
                        Marker(
                            state = MarkerState(position = target),
                            title = eventName,
                            snippet = "Tap for details"
                        )
                    }
                }
            } else {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Next event location is not set yet.", color = AppColors.TextSecondary)
                        Text("Ask admin to set a map location.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
