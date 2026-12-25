package com.example

import com.example.data.tajweed.BundledTajweedData
import com.example.data.tajweed.QuranJuzHelper
import com.example.data.tajweed.TajweedMarkupParser
import com.example.data.tajweed.TajweedRuleType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranJuzAndTajweedTest {

    @Test
    fun tajweedRuleCodes_coverAllExpectedCodes() {
        val codes = listOf('a', 'b', 'c', 'd', 'f', 'g', 'h', 'i', 'l', 'm', 'n', 'o', 'p', 'q', 's', 'u', 'w')
        for (code in codes) {
            assertNotNull("Expected rule mapping for code '$code'", TajweedRuleType.fromCode(code))
        }
        assertEquals(TajweedRuleType.IDGHAM_MUTAJANISAYN, TajweedRuleType.fromCode('b'))
        assertEquals(TajweedRuleType.IDGHAM_MUTAJANISAYN, TajweedRuleType.fromCode('d'))
        assertEquals(TajweedRuleType.QALQALAH, TajweedRuleType.fromCode('q'))
        assertEquals(TajweedRuleType.IKHFA, TajweedRuleType.fromCode('f'))
        assertEquals(TajweedRuleType.IQLAB, TajweedRuleType.fromCode('i'))
        assertEquals(TajweedRuleType.GHUNNAH, TajweedRuleType.fromCode('g'))
    }

    @Test
    fun parser_stripsMarkupWithoutAlteringQuranText() {
        val markup = "وَم[f[ِن شَ]رِّ حَاسِدٍ إِذَا حَسَ[q[د]َ"
        val parsed = TajweedMarkupParser.parse(
            surahNumber = 113,
            numberInSurah = 5,
            globalNumber = 6230,
            markup = markup
        )
        assertEquals("وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", parsed.plainText)
        assertFalse(parsed.plainText.contains("["))
        assertFalse(parsed.plainText.contains("]"))
        assertEquals(2, parsed.spans.size)
        assertEquals(TajweedRuleType.IKHFA, parsed.spans[0].rule)
        assertEquals(TajweedRuleType.QALQALAH, parsed.spans[1].rule)
        assertEquals("د", parsed.spans[1].fragment)
    }

    @Test
    fun bundledTajweedData_parsesAllSurahsCleanly() {
        for ((surahNum, ayahs) in BundledTajweedData.bundledMarkup) {
            assertTrue("Expected non-empty ayahs for surah $surahNum", ayahs.isNotEmpty())
            for ((numInSurah, globalNum, markup) in ayahs) {
                val parsed = TajweedMarkupParser.parse(surahNum, numInSurah, globalNum, markup)
                assertTrue("Plain text must not be empty for $surahNum:$numInSurah", parsed.plainText.isNotBlank())
                assertFalse("Stray '[' left in $surahNum:$numInSurah", parsed.plainText.contains("["))
                assertFalse("Stray ']' left in $surahNum:$numInSurah", parsed.plainText.contains("]"))
                for (span in parsed.spans) {
                    assertTrue(span.start in 0 until parsed.plainText.length)
                    assertTrue(span.end in (span.start + 1)..parsed.plainText.length)
                }
            }
        }
    }

    @Test
    fun quranJuzHelper_hasExact30StandardBoundaries() {
        assertEquals(30, QuranJuzHelper.starts.size)
        assertEquals(1, QuranJuzHelper.getJuzFor(1, 1))
        assertEquals(1, QuranJuzHelper.getJuzFor(2, 141))
        assertEquals(2, QuranJuzHelper.getJuzFor(2, 142))
        assertEquals(3, QuranJuzHelper.getJuzFor(2, 253))
        assertEquals(5, QuranJuzHelper.getJuzFor(4, 24))
        assertEquals(15, QuranJuzHelper.getJuzFor(17, 1))
        assertEquals(29, QuranJuzHelper.getJuzFor(67, 1))
        assertEquals(29, QuranJuzHelper.getJuzFor(77, 50))
        assertEquals(30, QuranJuzHelper.getJuzFor(78, 1))
        assertEquals(30, QuranJuzHelper.getJuzFor(114, 6))
        assertEquals("الأول", QuranJuzHelper.getArabicJuzName(1))
        assertEquals("الثلاثون", QuranJuzHelper.getArabicJuzName(30))
    }
}
