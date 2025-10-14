package com.example.uts.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "community")
data class CommunityEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Community",
    val description: String = "",
    val logoUrl: String? = null,
    val nextEventName: String? = null,
    val nextEventLat: Double? = null,
    val nextEventLng: Double? = null
)
