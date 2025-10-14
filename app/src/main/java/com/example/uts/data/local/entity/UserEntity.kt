package com.example.uts.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val email: String,                  // simpan versi trim + lowercase
    val password: String,               // DEMO: plaintext; produksi pakai hash
    val birthDate: LocalDate? = null,

    // Lokal: URI gambar di device (content:// atau file://)
    val photoUri: String? = null,

    // Cloud: URL publik dari Firebase Storage (jika sudah diupload)
    val photoUrl: String? = null,

    // Role (opsional) untuk selaras dengan cloud
    val isAdmin: Boolean? = false
)
