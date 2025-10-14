package com.example.uts.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.uts.data.local.entity.MemberEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {

    // ===== Stream utama untuk UI =====
    @Query("SELECT * FROM members ORDER BY name ASC")
    fun observeAll(): Flow<List<MemberEntity>>

    @Query("SELECT * FROM members WHERE name LIKE :query ORDER BY name ASC")
    fun searchByName(query: String): Flow<List<MemberEntity>>

    // ===== Operasi dasar =====
    /**
     * Insert mengembalikan rowId baru ketika id = 0 (autoGenerate).
     * Saat edit (id != 0), gunakan update() dan kembalikan id lama.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(member: MemberEntity): Long

    @Update
    suspend fun update(member: MemberEntity)

    /**
     * Upsert yang mengembalikan id final:
     * - Insert → return rowId hasil insert
     * - Update → return member.id lama
     */
    @Transaction
    suspend fun upsertReturningId(member: MemberEntity): Long {
        return if (member.id == 0L) {
            insert(member)
        } else {
            update(member)
            member.id
        }
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(members: List<MemberEntity>)

    @Delete
    suspend fun delete(member: MemberEntity)

    @Query("DELETE FROM members WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM members")
    suspend fun deleteAll()

    // ===== Util untuk worker/seeder/statistik =====
    @Query("SELECT * FROM members ORDER BY name ASC")
    suspend fun getAllOnce(): List<MemberEntity>

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): MemberEntity?

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<MemberEntity?>

    @Query("SELECT COUNT(*) FROM members")
    fun observeTotalCount(): Flow<Int>

    // Catatan: gunakan birthDate/1 agar diperlakukan numerik (unix epoch/epochDay sesuai type converter)
    @Query(
        """
        SELECT COUNT(*) FROM members
        WHERE strftime('%m', date(birthDate/1, 'unixepoch')) = :mm
        """
    )
    fun observeThisMonthCount(mm: String): Flow<Int>

    // Ulang tahun hari ini (bandingkan MM-dd)
    @Query(
        """
        SELECT * FROM members
        WHERE strftime('%m-%d', date(birthDate/1, 'unixepoch')) = :mmdd
        ORDER BY name ASC
        """
    )
    fun observeToday(mmdd: String): Flow<List<MemberEntity>>

    // Window upcoming (lintas bulan): dari (mNow,dNow) sampai (mNext,dNext)
    @Query(
        """
        SELECT * FROM members
        WHERE (
            (strftime('%m', date(birthDate/1, 'unixepoch')) = :mNow AND CAST(strftime('%d', date(birthDate/1, 'unixepoch')) AS INT) > :dNow)
            OR
            (strftime('%m', date(birthDate/1, 'unixepoch')) = :mNext AND CAST(strftime('%d', date(birthDate/1, 'unixepoch')) AS INT) <= :dNext)
        )
        ORDER BY strftime('%m-%d', date(birthDate/1, 'unixepoch')) ASC, name ASC
        """
    )
    fun observeUpcomingWindow(
        mNow: String,
        dNow: Int,
        mNext: String,
        dNext: Int
    ): Flow<List<MemberEntity>>
}
