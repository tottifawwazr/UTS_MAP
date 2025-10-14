package com.example.uts.ui.screens

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.uts.ServiceLocator
import com.example.uts.data.local.entity.MemberEntity
import kotlinx.coroutines.flow.*
import java.time.*

data class HomeUiState(
    val totalMembers: Int = 0,
    val thisMonth: Int = 0,
    val thisWeek: Int = 0,
    val today: List<MemberEntity> = emptyList(),
    val weekUpcoming: List<MemberEntity> = emptyList(),              // H+1..H+7
    val calendarMap: Map<LocalDate, List<MemberEntity>> = emptyMap() // tgl bulan ini -> list member
)

class HomeViewModel(app: Application) : ViewModel() {
    private val repo = ServiceLocator.provideRepository(app)

    private val now: LocalDate get() = LocalDate.now()
    private val startOfWeek: LocalDate get() = now.with(DayOfWeek.MONDAY)
    private val endOfWeek: LocalDate get() = startOfWeek.plusDays(6)

    private fun MemberEntity.birthdayThisYear(): LocalDate =
        LocalDate.of(now.year, birthDate.month, birthDate.dayOfMonth)

    private fun MemberEntity.isToday(today: LocalDate) =
        birthDate.month == today.month && birthDate.dayOfMonth == today.dayOfMonth

    private fun MemberEntity.inRange(s: LocalDate, e: LocalDate): Boolean {
        val d = birthdayThisYear()
        return !d.isBefore(s) && !d.isAfter(e)
    }

    val ui: StateFlow<HomeUiState> =
        repo.observeMembers()
            .map { list ->
                val todayList = list.filter { it.isToday(now) }
                val monthCount = list.count { it.birthDate.month == now.month }

                // H+1..H+7 (minggu ke depan relatif dari hari ini)
                val weekRange = now.plusDays(1)..now.plusDays(7)
                val weekUpcoming = list
                    .filter {
                        val d = it.birthdayThisYear()
                        !d.isBefore(weekRange.start) && !d.isAfter(weekRange.endInclusive)
                    }
                    .sortedBy { it.birthdayThisYear() }

                // peta kalender untuk bulan aktif
                val firstOfMonth = now.withDayOfMonth(1)
                val lastOfMonth = now.withDayOfMonth(now.lengthOfMonth())
                val map = list
                    .filter { it.inRange(firstOfMonth, lastOfMonth) }
                    .groupBy { it.birthdayThisYear() }

                HomeUiState(
                    totalMembers = list.size,
                    thisMonth = monthCount,
                    thisWeek = list.count { it.inRange(startOfWeek, endOfWeek) },
                    today = todayList,
                    weekUpcoming = weekUpcoming,
                    calendarMap = map
                )
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, HomeUiState())
}

@Suppress("UNCHECKED_CAST")
class HomeVMFactory(private val app: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        HomeViewModel(app) as T
}
