package com.example.uts.notify

import android.content.Context
import android.content.SharedPreferences
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Menarik "admin blast" dari Firestore lalu memunculkan notifikasi lokal.
 *
 * Struktur koleksi Firestore:
 *  - collection: "announcements"
 *  - fields   : message (String), createdAt (Timestamp)
 */
class AnnouncementSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    private val ff = FirebaseFirestore.getInstance()
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("ann_sync_prefs", Context.MODE_PRIVATE)

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // Pastikan channel notif ada
            AnnouncementNotifier.ensureChannel(applicationContext)

            val lastTs = prefs.getLong("last_ts", 0L)
            val last = if (lastTs > 0) Timestamp(lastTs / 1000, 0) else null

            var query = ff.collection("announcements")
                .orderBy("createdAt")

            if (last != null) {
                query = query.whereGreaterThan("createdAt", last)
            }

            val snap = query.get().await()

            var shown = 0
            var newest: Timestamp? = null

            snap.documents.forEachIndexed { idx, d ->
                val msg = d.getString("message") ?: return@forEachIndexed
                val created = d.getTimestamp("createdAt") ?: Timestamp.now()

                AnnouncementNotifier.showBlast(
                    context = applicationContext,
                    title = "Admin Blast",
                    message = msg,
                    // gunakan kombinasi waktu agar unik
                    notifyId = (created.seconds % Int.MAX_VALUE).toInt() + idx
                )
                shown++
                if (newest == null || created > newest) newest = created
            }

            // simpan watermark waktu terbaru supaya tidak dobel
            newest?.let {
                prefs.edit().putLong("last_ts", it.seconds * 1000).apply()
            }

            Result.success()
        } catch (t: Throwable) {
            Result.retry()
        }
    }
}
