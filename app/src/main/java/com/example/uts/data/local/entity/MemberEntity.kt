package com.example.uts.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "members",
    indices = [Index(value = ["email"], unique = true)] // email wajib unik
)
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,          // ← dibuat non-null biar konsisten dengan seeder
    val phone: String? = null,
    val birthDate: LocalDate
)
