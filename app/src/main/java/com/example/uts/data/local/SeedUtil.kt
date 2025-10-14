package com.example.uts.data.local

import android.content.Context
import com.example.uts.data.local.entity.MemberEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Normalizer
import java.time.LocalDate
import kotlin.random.Random

suspend fun seed60UniqueMembers(context: Context, resetBefore: Boolean = true) =
    withContext(Dispatchers.IO) {
        val db = AppDatabase.get(context)
        val dao = db.memberDao()

        if (resetBefore) dao.deleteAll()

        val existing = dao.getAllOnce()
        if (existing.size >= 60 && !resetBefore) return@withContext

        val names = listOf(
            "Amelia Clark","Benjamin Ward","Charlotte Nguyen","Daniel Romero","Evelyn Brooks",
            "Felix Schneider","Grace Patel","Henry Collins","Isla Nakamura","Jack Foster",
            "Keira Hughes","Leo Park","Maya Rossi","Noah Bennett","Olivia Hayes",
            "Parker Diaz","Quinn Morales","Riley Sato","Sofia Carter","Theo Wagner",
            "Uma Jensen","Victor Costa","Willow Novak","Xavier Lopez","Yuna Kim",
            "Zara Petrov","Aiden Brooks","Bianca Ferreira","Caleb Ortiz","Daphne Müller",
            "Ethan Bennett","Freya Lindgren","Gavin Turner","Hannah Cho","Ivan Petrov",
            "Jasmine Ali","Kai Nakamura","Liam Foster","Mila Duarte","Nora Schmidt",
            "Oscar Rivera","Penelope Silva","Quentin Roy","Ruby Carter","Samuel Cohen",
            "Tessa Marino","Uriel Weiss","Vera Popov","Wyatt Brown","Ximena Flores",
            "Yosef Levi","Zoey McCarthy","Aria Conti","Blake Fischer","Celine Dubois",
            "Dylan Russo","Elena Popescu","Finn Gallagher","Gianna Romano","Hudson Blake"
        ).distinct().take(60)

        val usedDates = existing.map { it.birthDate }.toMutableSet()

        fun uniqueBirthDate(index: Int): LocalDate {
            val daySeed = LocalDate.now().plusDays((index + 1L) * 3L)
            while (true) {
                val year = Random.nextInt(1988, 2005)
                val md = daySeed.withYear(year)
                val candidate =
                    if (md.monthValue == 2 && md.dayOfMonth == 29 && !md.isLeapYear) md.withDayOfMonth(28)
                    else md
                if (candidate !in usedDates) {
                    usedDates += candidate
                    return candidate
                }
            }
        }

        fun slugify(n: String) = Normalizer.normalize(n, Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .replace("[^A-Za-z0-9 ]".toRegex(), "")
            .trim().lowercase().replace(" +".toRegex(), ".")

        val toInsert = names.mapIndexed { idx, n ->
            MemberEntity(
                id = 0,
                name = n,
                email = "${slugify(n)}@example.com", // unik, non-null
                phone = "+1 555 ${100000 + idx}",
                birthDate = uniqueBirthDate(idx)
            )
        }

        dao.upsertAll(toInsert)
    }
