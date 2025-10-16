package com.example.uts.repo

import android.net.Uri
import com.example.uts.data.local.AppDatabase
import com.example.uts.data.local.entity.CommunityEntity
import com.example.uts.data.local.entity.MemberEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirestoreRepository(
    private val db: AppDatabase,
    private val ff: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) : CloudRepository {

    private val membersCol get() = ff.collection("members")
    private val communityDoc get() = ff.collection("meta").document("community")
    private val announcementsCol get() = ff.collection("announcements")

    // ------------- Members -------------
    override fun observeMembers(): Flow<List<MemberEntity>> = callbackFlow {
        val reg = membersCol.orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, error ->
                if(error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { d ->
                    val id = d.getLong("id")?.toLong() ?: return@mapNotNull null
                    val name = d.getString("name") ?: return@mapNotNull null
                    val email = d.getString("email") ?: return@mapNotNull null
                    val phone = d.getString("phone")
                    val birth = d.getString("birthDate") ?: return@mapNotNull null
                    runCatching {
                        MemberEntity(
                            id = id,
                            name = name,
                            email = email,
                            phone = phone,
                            birthDate = java.time.LocalDate.parse(birth)
                        )
                    }.getOrNull()
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    override fun searchMembers(query: String): Flow<List<MemberEntity>> =
        observeMembers().map { list ->
            val q = query.trim().lowercase()
            if (q.isBlank()) list else list.filter { it.name.lowercase().contains(q) }
        }

    override suspend fun upsertMember(entity: MemberEntity) {
        val docId = if (entity.id > 0) entity.id.toString() else membersCol.document().id
        val payload = mapOf(
            "id" to (docId.toLongOrNull() ?: entity.id),
            "name" to entity.name,
            "email" to entity.email,
            "phone" to entity.phone,
            "birthDate" to entity.birthDate.toString()
        )
        membersCol.document(docId).set(payload).await()
        // optional: mirror ke Room jika mau
        withContext(Dispatchers.IO) { db.memberDao().deleteAll(); /* atau upsert batch hasil cloud */ }
    }

    override suspend fun deleteMember(id: Long) {
        membersCol.document(id.toString()).delete().await()
        withContext(Dispatchers.IO) { db.memberDao().deleteById(id) }
    }

    // ------------- Community -------------
    override fun observeCommunity(): Flow<CommunityEntity?> = callbackFlow {
        val reg = communityDoc.addSnapshotListener { snap, _ ->
            val c = if (snap != null && snap.exists()) {
                CommunityEntity(
                    id = 1,
                    name = snap.getString("name") ?: "Community",
                    description = snap.getString("description") ?: "",
                    logoUrl = snap.getString("logoUrl"),
                    nextEventName = snap.getString("nextEventName"),
                    nextEventLat = snap.getDouble("nextEventLat")?.toDouble(),
                    nextEventLng = snap.getDouble("nextEventLng")?.toDouble(),
                )
            } else null
            trySend(c)
        }
        awaitClose { reg.remove() }
    }

    override suspend fun updateCommunity(entity: CommunityEntity) {
        communityDoc.set(
            mapOf(
                "name" to entity.name,
                "description" to (entity.description ?: ""),
                "logoUrl" to entity.logoUrl,
                "nextEventName" to entity.nextEventName,
                "nextEventLat" to entity.nextEventLat,
                "nextEventLng" to entity.nextEventLng
            )
        ).await()
        withContext(Dispatchers.IO) { db.communityDao().upsert(entity) }
    }

    // ------------- Announcement -------------
    override suspend fun publishAnnouncement(message: String) {
        announcementsCol.add(
            mapOf(
                "message" to message,
                "createdAt" to System.currentTimeMillis()
            )
        ).await()
    }

    // ------------- Sync -------------
    override suspend fun syncFromCloud() {
        // contoh: tarik members satu kali -> cache Room
        val snap = membersCol.get().await()
        val list = snap.documents.mapNotNull { d ->
            val id = d.getLong("id")?.toLong() ?: return@mapNotNull null
            val name = d.getString("name") ?: return@mapNotNull null
            val email = d.getString("email") ?: return@mapNotNull null
            val phone = d.getString("phone")
            val birth = d.getString("birthDate") ?: return@mapNotNull null
            runCatching {
                MemberEntity(id, name, email, phone, java.time.LocalDate.parse(birth))
            }.getOrNull()
        }
        withContext(Dispatchers.IO) {
            db.memberDao().deleteAll()
            if (list.isNotEmpty()) db.memberDao().upsertAll(list)
        }

        // sinkron community (opsional)
        val c = communityDoc.get().await()
        if (c.exists()) {
            val ce = CommunityEntity(
                id = 1,
                name = c.getString("name") ?: "Community",
                description = c.getString("description") ?: "",
                logoUrl = c.getString("logoUrl"),
                nextEventName = c.getString("nextEventName"),
                nextEventLat = c.getDouble("nextEventLat")?.toDouble(),
                nextEventLng = c.getDouble("nextEventLng")?.toDouble()
            )
            withContext(Dispatchers.IO) { db.communityDao().upsert(ce) }
        }
    }

    // ------------- Storage -------------
    override suspend fun uploadProfilePhoto(userId: Long, localUri: Uri): String {
        val ref = storage.reference.child("profile_photos/$userId.jpg")
        ref.putFile(localUri).await()
        return ref.downloadUrl.await().toString()
    }
}
