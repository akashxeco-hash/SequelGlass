package com.sequelglass.app.data.local

import androidx.room.TypeConverter
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.model.TrackingStatus
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromMediaType(value: MediaType): String = value.name

    @TypeConverter
    fun toMediaType(value: String): MediaType = MediaType.valueOf(value)

    @TypeConverter
    fun fromTrackingStatus(value: TrackingStatus): String = value.name

    @TypeConverter
    fun toTrackingStatus(value: String): TrackingStatus = TrackingStatus.valueOf(value)

    @TypeConverter
    fun fromLocalDate(value: LocalDate): Long = value.toEpochDay()

    @TypeConverter
    fun toLocalDate(value: Long): LocalDate = LocalDate.ofEpochDay(value)

    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(separator = "||")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split("||")
}
