// data/model/Community.kt
package com.example.uts.data.model

data class Community(
    val name: String = "Komunitas",
    val description: String = "Pengingat HUT Anggota Komunitas",
    val logoUrl: String? = null,
    val nextEventName: String? = null,
    val nextEventLat: Double? = null,
    val nextEventLng: Double? = null
)
