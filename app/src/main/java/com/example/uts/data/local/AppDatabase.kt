package com.example.uts.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.uts.data.local.dao.*
import com.example.uts.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

@Database(
    entities = [
        MemberEntity::class,
        CommunityEntity::class,
        AnnouncementEntity::class,
        NotificationSettingEntity::class,
        UserEntity::class
    ],
    version = 7,                 // ⬅️ NAIKKAN 1 ANGKA dari versi kamu sebelumnya
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun memberDao(): MemberDao
    abstract fun userDao(): UserDao
    abstract fun communityDao(): CommunityDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun notificationSettingDao(): NotificationSettingDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "birthday.db"
                )
                    // Karena pakai fallbackToDestructiveMigration, schema baru langsung terpakai
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = get(context)

                                // Seed 1 community default (lokasi next event belum diset)
                                database.communityDao().upsert(
                                    CommunityEntity(
                                        name = "Komunitas",
                                        description = "Pengingat HUT Anggota Komunitas"
                                    )
                                )

                                // Notification setting default
                                database.notificationSettingDao().upsert(
                                    NotificationSettingEntity(
                                        remindDayBefore = true,
                                        remindThreeDaysBefore = true,
                                        remindOnDay = true
                                    )
                                )

                                // ======= SEED MEMBERS (contoh) =======
                                val today = LocalDate.now()
                                val samples = listOf(
                                    MemberEntity(name = "Aiden Brooks",    birthDate = today,                        email = "aiden.brooks@example.com"),
                                    MemberEntity(name = "Sophia Carter",    birthDate = today.plusDays(2),            email = "sophia.carter@example.com"),
                                    MemberEntity(name = "Liam Foster",      birthDate = today.plusDays(4),            email = "liam.foster@example.com"),
                                    MemberEntity(name = "Olivia Hayes",     birthDate = today.plusDays(8),            email = "olivia.hayes@example.com"),
                                    MemberEntity(name = "Noah Thompson",    birthDate = today.plusDays(10),           email = "noah.thompson@example.com"),
                                    MemberEntity(name = "Ava Thompson",     birthDate = LocalDate.of(1995, 5, 18),    email = "ava.thompson@example.com"),
                                    MemberEntity(name = "Isabella Reed",    birthDate = LocalDate.of(1997, 7, 7),     email = "isabella.reed@example.com"),
                                    MemberEntity(name = "Jackson Cole",     birthDate = LocalDate.of(1990, 8, 12),    email = "jackson.cole@example.com"),
                                    MemberEntity(name = "Mia Hughes",       birthDate = LocalDate.of(1993, 9, 20),    email = "mia.hughes@example.com"),
                                    MemberEntity(name = "Ethan Bennett",    birthDate = today.plusDays(5),            email = "ethan.bennett@example.com"),
                                    MemberEntity(name = "Harper Lewis",     birthDate = LocalDate.of(1992, 12, 1),    email = "harper.lewis@example.com"),
                                    MemberEntity(name = "Benjamin Ward",    birthDate = LocalDate.of(1991, 1, 14),    email = "benjamin.ward@example.com"),
                                    MemberEntity(name = "Ella Martinez",    birthDate = LocalDate.of(1998, 2, 22),    email = "ella.martinez@example.com"),
                                    MemberEntity(name = "Lucas Rivera",     birthDate = LocalDate.of(1990, 3, 30),    email = "lucas.rivera@example.com"),
                                    MemberEntity(name = "Amelia Young",     birthDate = LocalDate.of(1996, 4, 5),     email = "amelia.young@example.com"),
                                    MemberEntity(name = "Michael Scott",    birthDate = LocalDate.of(1987, 6, 10),    email = "michael.scott@example.com"),
                                    MemberEntity(name = "Emily Johnson",    birthDate = LocalDate.of(1994, 11, 25),   email = "emily.johnson@example.com"),
                                    MemberEntity(name = "Oliver Brown",     birthDate = LocalDate.of(1993, 10, 3),    email = "oliver.brown@example.com"),
                                    MemberEntity(name = "Chloe Davis",      birthDate = today.minusDays(1),           email = "chloe.davis@example.com"),
                                    MemberEntity(name = "James Wilson",     birthDate = today.plusDays(1),            email = "james.wilson@example.com")
                                )
                                samples.forEach { database.memberDao().insert(it)
                                }
                                // ======= END SEED =======
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
