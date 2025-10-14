package com.example.uts.repo

import android.net.Uri
import com.example.uts.data.local.entity.CommunityEntity
import com.example.uts.data.local.entity.MemberEntity
import kotlinx.coroutines.flow.Flow

/**
 * Kontrak cloud (1-satunya yang dipakai seluruh app).
 * NOTE: semua operasi tulis -> Unit (tidak mengembalikan Long).
 */
interface CloudRepository {
    // Members
    fun observeMembers(): Flow<List<MemberEntity>>
    fun searchMembers(query: String): Flow<List<MemberEntity>>
    suspend fun upsertMember(entity: MemberEntity)
    suspend fun deleteMember(id: Long)

    // Community
    fun observeCommunity(): Flow<CommunityEntity?>
    suspend fun updateCommunity(entity: CommunityEntity)

    // Announcement (admin)
    suspend fun publishAnnouncement(message: String)

    // Sinkronisasi awal (cloud -> local cache jika dibutuhkan)
    suspend fun syncFromCloud()

    // Storage
    suspend fun uploadProfilePhoto(userId: Long, localUri: Uri): String
}
