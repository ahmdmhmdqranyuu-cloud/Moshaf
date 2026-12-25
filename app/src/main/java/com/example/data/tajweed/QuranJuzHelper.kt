package com.example.data.tajweed

/**
 * Standard 30-Juz start coordinates (surahNumber, ayahNumber) matching the Madinah Mushaf
 * (Hafs 'an 'Asim). Used to show the accurate Juz label on every Mushaf page offline.
 */
object QuranJuzHelper {

    data class JuzStart(val juz: Int, val surah: Int, val ayah: Int)

    val starts: List<JuzStart> = listOf(
        JuzStart(1, 1, 1),
        JuzStart(2, 2, 142),
        JuzStart(3, 2, 253),
        JuzStart(4, 3, 93),
        JuzStart(5, 4, 24),
        JuzStart(6, 4, 148),
        JuzStart(7, 5, 82),
        JuzStart(8, 6, 111),
        JuzStart(9, 7, 88),
        JuzStart(10, 8, 41),
        JuzStart(11, 9, 93),
        JuzStart(12, 11, 6),
        JuzStart(13, 12, 53),
        JuzStart(14, 15, 1),
        JuzStart(15, 17, 1),
        JuzStart(16, 18, 75),
        JuzStart(17, 21, 1),
        JuzStart(18, 23, 1),
        JuzStart(19, 25, 21),
        JuzStart(20, 27, 56),
        JuzStart(21, 29, 46),
        JuzStart(22, 33, 31),
        JuzStart(23, 36, 28),
        JuzStart(24, 39, 32),
        JuzStart(25, 41, 47),
        JuzStart(26, 46, 1),
        JuzStart(27, 51, 31),
        JuzStart(28, 58, 1),
        JuzStart(29, 67, 1),
        JuzStart(30, 78, 1)
    )

    fun getJuzFor(surahNumber: Int, ayahNumber: Int): Int {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val safeAyah = ayahNumber.coerceAtLeast(1)
        var current = 1
        for (entry in starts) {
            if (safeSurah > entry.surah || (safeSurah == entry.surah && safeAyah >= entry.ayah)) {
                current = entry.juz
            } else {
                break
            }
        }
        return current
    }

    fun getArabicJuzName(juz: Int): String = when (juz) {
        1 -> "الأول"
        2 -> "الثاني"
        3 -> "الثالث"
        4 -> "الرابع"
        5 -> "الخامس"
        6 -> "السادس"
        7 -> "السابع"
        8 -> "الثامن"
        9 -> "التاسع"
        10 -> "العاشر"
        11 -> "الحادي عشر"
        12 -> "الثاني عشر"
        13 -> "الثالث عشر"
        14 -> "الرابع عشر"
        15 -> "الخامس عشر"
        16 -> "السادس عشر"
        17 -> "السابع عشر"
        18 -> "الثامن عشر"
        19 -> "التاسع عشر"
        20 -> "العشرون"
        21 -> "الحادي والعشرون"
        22 -> "الثاني والعشرون"
        23 -> "الثالث والعشرون"
        24 -> "الرابع والعشرون"
        25 -> "الخامس والعشرون"
        26 -> "السادس والعشرون"
        27 -> "السابع والعشرون"
        28 -> "الثامن والعشرون"
        29 -> "التاسع والعشرون"
        30 -> "الثلاثون"
        else -> juz.toString()
    }
}
