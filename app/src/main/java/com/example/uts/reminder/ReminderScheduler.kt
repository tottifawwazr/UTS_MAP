package com.example.uts.reminder

import android.content.Context
import androidx.work.*
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    fun scheduleDaily(context: Context, hour: Int = 7) {
        val now = LocalDateTime.now()
        var first = now.withHour(hour).withMinute(0).withSecond(0).withNano(0)
        if (first.isBefore(now)) first = first.plusDays(1)

        val initialDelay = Duration.between(now, first)

        val req = PeriodicWorkRequestBuilder<BirthdayReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelay)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(false)
                    .build()
            ).build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "birthday_reminder_daily",
                ExistingPeriodicWorkPolicy.UPDATE,
                req
            )
    }
}
