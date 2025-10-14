package com.example.uts.data.cloud

import android.content.Context
import com.example.uts.data.local.AppDatabase
import com.example.uts.data.local.entity.MemberEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.Normalizer
import java.time.LocalDate
import kotlin.random.Random

suspend fun seedCloudIfEmpty(context: Context) = withContext(Dispatchers.IO) {
    val fs = FirebaseFirestore.getInstance()
    val coll = fs.collection("members")
    if (!coll.limit(1).get().await().isEmpty) return@withContext

    val names = listOf(
        "Amelia Clark","Benjamin Ward","Charlotte Nguyen","Daniel Romero","Evelyn Brooks",
        "Felix Schneider","Grace Patel","Henry Collins","Isla Nakamura","Jack Foster",
        "Keira Hughes","Leo Park","Maya Rossi","Noah Bennett","Olivia Hayes",
        "Parker Diaz","Quinn Morales","Riley Sato","Sofia Carter","Theo Wagner"
    )

    fun slug(n:String)= Normalizer.normalize(n, Normalizer.Form.NFD)
        .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(),"")
        .replace("[^A-Za-z0-9 ]".toRegex(),"")
        .trim().lowercase().replace(" +".toRegex(),".")

    val today = LocalDate.now()
    val items = names.mapIndexed { idx, n ->
        MemberEntity(
            id = (idx + 1).toLong(),
            name = n,
            email = "${slug(n)}@example.com",
            phone = "+1 555 ${100200 + idx}",
            birthDate = today.plusDays((idx + 1L) * 2L).withYear(Random.nextInt(1989, 2004))
        )
    }

    val batch = fs.batch()
    items.forEach { m ->
        val doc = coll.document(m.id.toString())
        batch.set(doc, mapOf(
            "id" to m.id,
            "name" to m.name,
            "email" to m.email,
            "phone" to m.phone,
            "birthDate" to m.birthDate.toString()
        ))
    }
    batch.commit().await()

    // Tarik ke Room juga supaya UI langsung penuh
    val db = AppDatabase.get(context)
    db.memberDao().deleteAll()
    db.memberDao().upsertAll(items)
}
