package com.example.uts.data.repo

import com.example.uts.data.local.AppDatabase
import com.example.uts.data.local.entity.CommunityEntity
import com.example.uts.data.local.entity.MemberEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class Repository(private val db: AppDatabase) {

    // ---- Community (local) ----
    fun observeCommunity(): Flow<CommunityEntity?> = db.communityDao().observe()
    suspend fun saveCommunity(entity: CommunityEntity) = db.communityDao().upsert(entity)

    // ---- Members (local) ----
    fun observeMember(id: Long) = db.memberDao().observeById(id)
    fun observeMembers(): Flow<List<MemberEntity>> = db.memberDao().observeAll()
    fun searchMembers(q: String): Flow<List<MemberEntity>> =
        db.memberDao().searchByName("%$q%")

    suspend fun addOrUpdateMember(m: MemberEntity): Long =
        db.memberDao().upsertReturningId(m)

    suspend fun deleteMember(id: Long) = db.memberDao().deleteById(id)

    // ---- Stats ----
    fun observeTotalCount(): Flow<Int> = db.memberDao().observeTotalCount()

    fun observeThisMonthCount(today: LocalDate): Flow<Int> {
        val mm = today.format(DateTimeFormatter.ofPattern("MM"))
        return db.memberDao().observeThisMonthCount(mm)
    }

    fun observeUpcoming(nextDays: Int, today: LocalDate): Flow<List<MemberEntity>> {
        val next = today.plusDays(nextDays.toLong())
        val mNow = today.format(DateTimeFormatter.ofPattern("MM"))
        val dNow = today.dayOfMonth
        val mNext = next.format(DateTimeFormatter.ofPattern("MM"))
        val dNext = next.dayOfMonth
        return db.memberDao().observeUpcomingWindow(mNow, dNow, mNext, dNext)
    }
}
