package com.example.uts.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.uts.data.local.entity.CommunityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunityDao {

    /** Stream satu-satunya baris komunitas (bisa null kalau belum ada). */
    @Query("SELECT * FROM community WHERE id = 1")
    fun observe(): Flow<CommunityEntity?>

    /** Ambil sekali (untuk seed/setting). Bisa null bila belum ada. */
    @Query("SELECT * FROM community WHERE id = 1")
    suspend fun getOnce(): CommunityEntity?

    /** Insert/Update tunggal (id = 1). */
    @Upsert
    suspend fun upsert(entity: CommunityEntity)
}
