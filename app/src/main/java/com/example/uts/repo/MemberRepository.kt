package com.example.uts.data.repo

import com.example.uts.data.local.dao.MemberDao
import com.example.uts.data.local.entity.MemberEntity
import kotlinx.coroutines.flow.Flow

class MemberRepository(private val dao: MemberDao) {

    fun searchMembers(query: String): Flow<List<MemberEntity>> =
        dao.searchByName("%$query%")

    /** Upsert single → gunakan DAO upsertReturningId */
    suspend fun upsert(entity: MemberEntity): Long = dao.upsertReturningId(entity)

    /** Upsert batch */
    suspend fun upsertAll(members: List<MemberEntity>) = dao.upsertAll(members)

    /** Delete */
    suspend fun deleteById(id: Long) = dao.deleteById(id)
    suspend fun deleteAll() = dao.deleteAll()

    /** Util sekali ambil */
    suspend fun getAllOnce(): List<MemberEntity> = dao.getAllOnce()
    suspend fun getById(id: Long): MemberEntity? = dao.getById(id)

    /** Stats passthrough kalau kamu butuh */
    fun observeTotalCount() = dao.observeTotalCount()
    fun observeThisMonthCount(mm: String) = dao.observeThisMonthCount(mm)
}
