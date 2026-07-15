package com.envelope.core.database

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

class DatabaseConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromInstant(instant: Instant?): String? = instant?.toString()

    @TypeConverter
    fun toInstant(value: String?): Instant? = value?.let { Instant.parse(it) }

    @TypeConverter
    fun fromLocalDate(localDate: LocalDate?): String? = localDate?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun fromYearMonth(yearMonth: YearMonth?): String? = yearMonth?.toString()

    @TypeConverter
    fun toYearMonth(value: String?): YearMonth? = value?.let { YearMonth.parse(it) }

    @TypeConverter
    fun fromJsonObject(jsonObject: JsonObject?): String? = jsonObject?.let { json.encodeToString(JsonObject.serializer(), it) }

    @TypeConverter
    fun toJsonObject(value: String?): JsonObject? = value?.let { json.decodeFromString(JsonObject.serializer(), it) }
}
