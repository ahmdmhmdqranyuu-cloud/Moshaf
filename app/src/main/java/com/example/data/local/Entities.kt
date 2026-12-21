package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val revelationType: String,
    val ayahCount: Int
)

@Entity(
    tableName = "ayahs",
    primaryKeys = ["surahNumber", "numberInSurah"],
    indices = [Index(value = ["surahNumber"])]
)
data class AyahEntity(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val textUthmani: String
)

@Entity(
    tableName = "tajweed_ayahs",
    primaryKeys = ["surahNumber", "numberInSurah"],
    indices = [Index(value = ["surahNumber"])]
)
data class TajweedAyahEntity(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val textTajweedMarkup: String
)

@Entity(tableName = "recitation_reports")
data class RecitationReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestampMillis: Long,
    val surahNumber: Int,
    val surahNameArabic: String,
    val startAyah: Int,
    val endAyah: Int,
    val correctWordsCount: Int,
    val confirmedErrorsCount: Int,
    val needsSheikhCount: Int,
    val reportJson: String
)
