package com.example.uts.data.local

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class Converters {

    // ===== LocalDate <-> epoch seconds (detik sejak 1970-01-01 00:00:00 UTC, diambil dari start-of-day zona lokal) =====
    @TypeConverter
    fun localDateToEpochSeconds(value: LocalDate?): Long? =
        value?.atStartOfDay(ZoneId.systemDefault())?.toEpochSecond()

    @TypeConverter
    fun epochSecondsToLocalDate(value: Long?): LocalDate? =
        value?.let { Instant.ofEpochSecond(it).atZone(ZoneId.systemDefault()).toLocalDate() }

    // ===== Instant <-> epoch millis =====
    @TypeConverter
    fun instantToEpochMillis(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun epochMillisToInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)
}
