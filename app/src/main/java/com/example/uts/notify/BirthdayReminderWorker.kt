package com.example.uts.notify

import android.app.Application
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.uts.ServiceLocator
import com.example.uts.data.local.AppDatabase
import com.example.uts.data.local.entity.MemberEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Runs daily and posts local notifications based on settings:
 * - H0 (today)
 * - H-1 (tomorrow)
 * - H-3 (in 3 days)
 */
class BirthdayReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        // 1) Ambil setting dari DB lokal (tetap)
        val db = AppDatabase.get(applicationContext)
        val settings = db.notificationSettingDao().getOnce()
            ?: return@withContext Result.success()

        // 2) Ambil data members 1x dari CLOUD (Firestore) via CloudRepository
        val app = applicationContext.applicationContext as Application
        val repo = ServiceLocator.provideRepository(app)
        val allMembers: List<MemberEntity> = try {
            repo.observeMembers().first()   // <-- snapshot 1x dari cloud
        } catch (_: Throwable) {
            emptyList()
        }

        val today = LocalDate.now()
        val fmtMd = DateTimeFormatter.ofPattern("MM-dd")

        fun label(prefix: String) = prefix

        suspend fun send(list: List<MemberEntity>, label: String, baseId: Int) {
            if (list.isEmpty()) return
            list.forEachIndexed { idx, m ->
                NotificationHelper.showBirthdayReminder(
                    context = applicationContext,
                    id = baseId + idx,
                    title = m.name,
                    message = label
                )
            }
        }

        // Helper: cek apakah tanggal lahir (tanpa tahun) == target (tahun berjalan)
        fun MemberEntity.matchesDate(target: LocalDate): Boolean {
            val bd = this.birthDate ?: return false
            return bd.withYear(today.year) == target
        }

        // --- H0: today ---
        if (settings.remindOnDay) {
            val todayList = allMembers.filter { it.matchesDate(today) }
            send(todayList, label("Today"), baseId = 1000)
        }

        // --- H-1: tomorrow ---
        if (settings.remindDayBefore) {
            val target = today.plusDays(1)
            val list = allMembers.filter { it.matchesDate(target) }
            send(list, label("Tomorrow"), baseId = 2000)
        }

        // --- H-3: in 3 days ---
        if (settings.remindThreeDaysBefore) {
            val target = today.plusDays(3)
            val list = allMembers.filter { it.matchesDate(target) }
            send(list, label("In 3 days"), baseId = 3000)
        }

        Result.success()
    }
}
