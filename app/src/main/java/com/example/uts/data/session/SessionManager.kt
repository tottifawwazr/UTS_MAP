package com.example.uts.data.session

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Single source of truth untuk DataStore di Context
private val Context.sessionDataStore by preferencesDataStore("session_prefs")

class SessionManager(private val context: Context) {

    private object Keys {
        val USER_ID   = longPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val IS_ADMIN  = booleanPreferencesKey("is_admin")
    }

    /** Nama user aktif (null jika belum login) */
    val userNameFlow: Flow<String?> =
        context.sessionDataStore.data.map { it[Keys.USER_NAME] }

    /** ID user aktif (null jika belum login) */
    val userIdFlow: Flow<Long?> =
        context.sessionDataStore.data.map { it[Keys.USER_ID] }

    /** Status login berdasarkan USER_ID */
    val isLoggedInFlow: Flow<Boolean> =
        context.sessionDataStore.data.map { (it[Keys.USER_ID] ?: 0L) > 0L }

    /** Status admin */
    val isAdminFlow: Flow<Boolean> =
        context.sessionDataStore.data.map { it[Keys.IS_ADMIN] ?: false }

    /** Ambil userId sekali-sekali (helper, opsional) */
    suspend fun getUserId(): Long? =
        context.sessionDataStore.data.first()[Keys.USER_ID]

    /** Cek admin sekali-sekali */
    suspend fun isAdminNow(): Boolean =
        context.sessionDataStore.data.first()[Keys.IS_ADMIN] ?: false

    /** Simpan sesi user setelah login/registrasi */
    suspend fun setUser(id: Long, name: String, isAdmin: Boolean = false) {
        context.sessionDataStore.edit { pref ->
            pref[Keys.USER_ID] = id
            pref[Keys.USER_NAME] = name   // ← perbaikan di sini
            pref[Keys.IS_ADMIN] = isAdmin
        }
    }

    /** Setter admin terpisah (agar kompatibel dengan pemanggilan lama setAdmin) */
    suspend fun setAdmin(value: Boolean) {
        context.sessionDataStore.edit { pref ->
            pref[Keys.IS_ADMIN] = value
        }
    }

    /** Update hanya nama di session (mis. setelah edit profile) */
    suspend fun updateName(name: String) {
        context.sessionDataStore.edit { pref ->
            pref[Keys.USER_NAME] = name
        }
    }

    /** Hapus sesi (logout) */
    suspend fun clear() {
        context.sessionDataStore.edit { pref ->
            pref.remove(Keys.USER_ID)
            pref.remove(Keys.USER_NAME)
            pref.remove(Keys.IS_ADMIN)
        }
    }
}
