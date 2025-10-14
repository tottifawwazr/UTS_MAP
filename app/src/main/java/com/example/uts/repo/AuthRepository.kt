package com.example.uts.data.repo

import android.database.sqlite.SQLiteConstraintException
import com.example.uts.data.local.AppDatabase
import com.example.uts.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class AuthRepository(private val db: AppDatabase) {

    private fun normalize(email: String) = email.trim().lowercase()

    /** Register user baru + simpan birthDate. Mengembalikan entity yang tersimpan. */
    suspend fun register(
        name: String,
        email: String,
        password: String,
        birthDate: LocalDate
    ): UserEntity {
        val norm = normalize(email)
        if (db.userDao().getByEmail(norm) != null) {
            throw IllegalStateException("Email already used")
        }
        return try {
            val id = db.userDao().insert(
                UserEntity(
                    name = name.trim(),
                    email = norm,
                    password = password,      // DEMO: plain-text; produksi pakai hash
                    birthDate = birthDate
                )
            )
            db.userDao().getById(id)!!
        } catch (_: SQLiteConstraintException) {
            throw IllegalStateException("Email already used")
        }
    }

    /** Login sederhana. */
    suspend fun login(email: String, password: String): UserEntity? {
        val norm = normalize(email)
        val u = db.userDao().getByEmail(norm) ?: return null
        return if (u.password == password) u else null
    }

    /** Observe perubahan user by id (untuk Edit Profile & Greeting). */
    fun observeUser(id: Long): Flow<UserEntity?> =
        db.userDao().observeById(id)

    /** Update data user. */
    suspend fun updateUser(user: UserEntity) {
        db.userDao().update(user)
    }

    /** Ambil sekali (opsional). */
    suspend fun getUserById(id: Long): UserEntity? = db.userDao().getById(id)
}
