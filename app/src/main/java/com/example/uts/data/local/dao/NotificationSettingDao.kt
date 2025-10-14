package com.example.uts.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.uts.data.local.entity.NotificationSettingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationSettingDao {

    /** Observasi satu-satunya baris setting (ambil baris pertama jika ada). */
    @Query("SELECT * FROM notification_settings LIMIT 1")
    fun observe(): Flow<NotificationSettingEntity?>

    /** Ambil sekali (non-Flow) – dipakai scheduler/Settings saat menyimpan. */
    @Query("SELECT * FROM notification_settings LIMIT 1")
    suspend fun getOnce(): NotificationSettingEntity?

    /** Simpan (insert/update). Jika Room < 2.6, ganti @Upsert dengan @Insert(onConflict = REPLACE). */
    @Upsert
    suspend fun upsert(entity: NotificationSettingEntity)

    /** Opsional: bersihkan tabel (jarang diperlukan). */
    @Query("DELETE FROM notification_settings")
    suspend fun clear()
}
