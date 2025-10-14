package com.example.uts.notify

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AnnouncementWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    private val ff = FirebaseFirestore.getInstance()

    override suspend fun doWork(): Result {
        try {
            val prefs = applicationContext.getSharedPreferences("announce_prefs", Context.MODE_PRIVATE)
            val lastSeen = prefs.getLong("last_seen", 0L)

            val snap = ff.collection("announcements")
                .whereGreaterThan("createdAt", lastSeen)
                .get()
                .await()

            var maxSeen = lastSeen
            snap.documents.forEachIndexed { i, d ->
                val title = d.getString("title") ?: "Announcement"
                val msg = d.getString("message") ?: ""
                val ts = d.getLong("createdAt") ?: 0L
                if (ts > 0L) {
                    AnnouncementNotifier.showBlast(applicationContext, title, msg, notifyId = (ts % Int.MAX_VALUE).toInt())
                    if (ts > maxSeen) maxSeen = ts
                }
            }

            if (maxSeen > lastSeen) {
                prefs.edit().putLong("last_seen", maxSeen).apply()
            }
            return Result.success()
        } catch (t: Throwable) {
            return Result.retry()
        }
    }
}
