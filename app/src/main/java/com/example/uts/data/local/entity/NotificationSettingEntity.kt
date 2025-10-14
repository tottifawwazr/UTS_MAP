package com.example.uts.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Disimpan satu baris saja (id = 1).
 * Dipakai untuk menjadwalkan notifikasi lokal H-3, H-1, dan H0 (hari-H).
 */
@Entity(tableName = "notification_settings")
data class NotificationSettingEntity(
    @PrimaryKey val id: Int = 1,

    /** Kirim pengingat 3 hari sebelum ulang tahun. */
    val remindThreeDaysBefore: Boolean = true,

    /** Kirim pengingat 1 hari sebelum ulang tahun. */
    val remindDayBefore: Boolean = true,

    /** Kirim pengingat tepat di hari ulang tahun (H0). */
    val remindOnDay: Boolean = true
)
