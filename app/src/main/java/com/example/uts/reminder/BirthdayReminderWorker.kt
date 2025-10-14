package com.example.uts.reminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.core.app.NotificationCompat
import com.example.uts.R
import com.example.uts.data.local.AppDatabase
import com.example.uts.data.local.entity.MemberEntity
import java.time.LocalDate

class BirthdayReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.get(applicationContext)
        val members = db.memberDao().getAllOnce()
        val today = LocalDate.now()

        val h0 = members.filter { m -> isH(m, 0, today) }
        val h1 = members.filter { m -> isH(m, 1, today) }
        val h3 = members.filter { m -> isH(m, 3, today) }

        createChannel()

        if (h0.isNotEmpty()) notify("Today’s Birthdays", joinNames(h0), 100)
        if (h1.isNotEmpty()) notify("Tomorrow’s Birthdays", joinNames(h1), 101)
        if (h3.isNotEmpty()) notify("In 3 Days", joinNames(h3), 103)

        return Result.success()
    }

    private fun notify(title: String, message: String, id: Int) {
        val notif: Notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_name)
            .setContentTitle(title)
            .setContentText(message.take(80))
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        // ⬇️ gunakan NotificationManager langsung (menghindari error di Compat)
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        nm.notify(id, notif)
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = applicationContext.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Birthday Reminders",
                NotificationManager.IMPORTANCE_HIGH
            )
            nm.createNotificationChannel(channel)
        }
    }

    companion object { private const val CHANNEL_ID = "birthday_reminders" }
}

/* ===== Helpers ===== */

private fun isH(member: MemberEntity, daysBefore: Int, today: LocalDate): Boolean {
    val thisYear = member.birthDate.withYear(today.year)
    val target = thisYear.minusDays(daysBefore.toLong())
    val nextYearTarget = thisYear.plusYears(1).minusDays(daysBefore.toLong())
    return when {
        target == today -> true
        daysBefore > 0 && thisYear.isBefore(today) && nextYearTarget == today -> true
        else -> false
    }
}

private fun joinNames(list: List<MemberEntity>): String =
    list.joinToString { it.name }
