package com.example.uts

import android.app.Application
import com.example.uts.data.cloud.CloudRepository
import com.example.uts.data.local.AppDatabase
import com.example.uts.data.repo.AuthRepository
import com.example.uts.data.session.SessionManager

object ServiceLocator {

    // Session
    fun provideSession(app: Application): SessionManager = SessionManager(app)

    // Auth (login/register demo) memakai Room lokal
    fun provideAuthRepository(app: Application): AuthRepository =
        AuthRepository(AppDatabase.get(app))

    // Repo utama untuk UI → Firestore (cloud) + cache lokal (Room)
    fun provideRepository(app: Application): CloudRepository {
        val db = AppDatabase.get(app)
        return FirestoreRepository(db)
    }
}
