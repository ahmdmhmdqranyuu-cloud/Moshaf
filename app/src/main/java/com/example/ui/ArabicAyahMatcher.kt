package com.example.ui

import com.example.data.local.QuranSeedData
import com.example.data.model.AyahInfo
import kotlin.math.ceil

/**
 * Deterministic Arabic-normalized ayah matcher used alongside Gemini Live's tool calling
 * so ayah progression responds reliably the moment the reciter finishes an ayah.
 */
object ArabicAyahMatcher {

    data class AyahMatchResult(
        val ayah: AyahInfo,
        val consumedWords: Int
    )

    private val DIACRITICS_AND_TATWEEL = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val NON_ARABIC_KEEP_SPACE = Regex("[^\\u0621-\\u063A\\u0641-\\u064A\\u0671\\s]")
    private val WHITESPACE = Regex("\\s+")

    private val bundledBySurah: Map<Int, List<AyahInfo>> by lazy {
        QuranSeedData.bundledAyahs
            .map { AyahInfo(it.surahNumber, it.numberInSurah, it.globalNumber, it.textUthmani) }
            .groupBy { it.surahNumber }
    }

    private val surahArabicNames: Map<Int, String> = mapOf(
        1 to "الفاتحة",
        112 to "الإخلاص",
        113 to "الفلق",
        114 to "الناس"
    )

    fun normalizeWord(raw: String): String {
        return raw
            .replace(DIACRITICS_AND_TATWEEL, "")
            .replace(NON_ARABIC_KEEP_SPACE, "")
            .replace('ٱ', 'ا')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ء', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .trim()
    }

    fun tokenize(text: String): List<String> =
        text.trim().split(WHITESPACE).map(::normalizeWord).filter { it.isNotBlank() }

    /**
     * Merges a live streaming transcript chunk into the current rolling word buffer
     * without duplicating overlapping prefix/suffix words.
     */
    fun mergeTranscriptChunk(existingRaw: String, incomingChunk: String, maxWords: Int = 36): String {
        val existingWords = existingRaw.trim().split(WHITESPACE).filter { it.isNotBlank() }
        val incomingWords = incomingChunk.trim().split(WHITESPACE).filter { it.isNotBlank() }
        if (incomingWords.isEmpty()) return existingRaw
        if (existingWords.isEmpty()) return incomingWords.takeLast(maxWords).joinToString(" ")

        val existingNorm = existingWords.map(::normalizeWord)
        val incomingNorm = incomingWords.map(::normalizeWord)

        // If incoming completely extends/repeats existing suffix or whole buffer
        val maxOverlap = minOf(existingNorm.size, incomingNorm.size)
        for (overlap in maxOverlap downTo 1) {
            if (existingNorm.subList(existingNorm.size - overlap, existingNorm.size) ==
                incomingNorm.subList(0, overlap)
            ) {
                val merged = existingWords + incomingWords.subList(overlap, incomingWords.size)
                return merged.takeLast(maxWords).joinToString(" ")
            }
        }

        // Check if incoming is an updated full revision containing existing words
        if (incomingNorm.size >= existingNorm.size &&
            incomingNorm.take(existingNorm.size) == existingNorm
        ) {
            return incomingWords.takeLast(maxWords).joinToString(" ")
        }

        return (existingWords + incomingWords).takeLast(maxWords).joinToString(" ")
    }

    /**
     * Compares a spoken Arabic word against an Uthmani Quranic word, tolerating
     * internal alef differences caused by Uthmani orthography (e.g. العلمين vs العالمين).
     */
    fun wordsMatch(spokenNorm: String, targetNorm: String): Boolean {
        if (spokenNorm.isBlank() || targetNorm.isBlank()) return false
        if (spokenNorm == targetNorm) return true
        // Tolerate leading waw/fa attached or separated in ASR occasionally? Keep strict first.
        if (spokenNorm.length >= 3 && targetNorm.length >= 3 && spokenNorm.first() == targetNorm.first()) {
            val sSkel = dropInternalAlef(spokenNorm)
            val tSkel = dropInternalAlef(targetNorm)
            if (sSkel.length >= 2 && sSkel == tSkel) return true
        }
        return false
    }

    private fun dropInternalAlef(word: String): String {
        if (word.length <= 2) return word
        val prefix = if (word.startsWith("ال") && word.length > 3) "ال" else word.substring(0, 1)
        val body = word.substring(prefix.length).replace("ا", "")
        return prefix + body
    }

    /**
     * Returns the number of spoken words consumed if [spokenRaw] matches [ayah], or null otherwise.
     */
    fun matchAyah(spokenRaw: String, ayah: AyahInfo): AyahMatchResult? {
        val spokenWords = tokenize(spokenRaw)
        val targetWords = tokenize(ayah.textUthmani)
        if (spokenWords.isEmpty() || targetWords.isEmpty()) return null

        var searchFrom = 0
        var matchedCount = 0
        var lastMatchedSpokenIdx = -1
        var lastTargetMatched = false

        for (tIdx in targetWords.indices) {
            val tWord = targetWords[tIdx]
            var foundIdx = -1
            for (sIdx in searchFrom until spokenWords.size) {
                if (wordsMatch(spokenWords[sIdx], tWord)) {
                    foundIdx = sIdx
                    break
                }
            }
            if (foundIdx >= 0) {
                matchedCount++
                lastMatchedSpokenIdx = foundIdx
                searchFrom = foundIdx + 1
                if (tIdx == targetWords.lastIndex) {
                    lastTargetMatched = true
                }
            }
        }

        val total = targetWords.size
        val isMatch = when {
            total == 1 -> matchedCount == 1
            total == 2 -> matchedCount == 2
            total == 3 -> matchedCount == 3 || (matchedCount >= 2 && lastTargetMatched)
            else -> {
                val thresholdWithEnd = ceil(total * 0.65).toInt()
                val thresholdWithoutEnd = ceil(total * 0.78).toInt()
                (matchedCount >= thresholdWithEnd && lastTargetMatched) ||
                    matchedCount >= thresholdWithoutEnd
            }
        }

        return if (isMatch && lastMatchedSpokenIdx >= 0) {
            AyahMatchResult(ayah = ayah, consumedWords = lastMatchedSpokenIdx + 1)
        } else {
            null
        }
    }

    /**
     * Drops the first [consumedCount] whitespace-separated tokens from [rawText].
     */
    fun dropLeadingWords(rawText: String, consumedCount: Int): String {
        val tokens = rawText.trim().split(WHITESPACE).filter { it.isNotBlank() }
        return if (consumedCount >= tokens.size) "" else tokens.drop(consumedCount).joinToString(" ")
    }

    /**
     * Auto-detect backup matcher for bundled Surahs (1, 112, 113, 114) when no target Surah is selected.
     */
    fun matchBundledForAutoDetect(
        spokenRaw: String,
        activeSurahNumber: Int?,
        lastRevealedAyahInActive: Int?
    ): Pair<String, AyahMatchResult>? {
        // 1. Prefer the next expected ayah in the currently active bundled Surah
        if (activeSurahNumber != null && lastRevealedAyahInActive != null) {
            val activeList = bundledBySurah[activeSurahNumber]
            val next = activeList?.firstOrNull { it.numberInSurah == lastRevealedAyahInActive + 1 }
            if (next != null) {
                matchAyah(spokenRaw, next)?.let {
                    return (surahArabicNames[activeSurahNumber].orEmpty()) to it
                }
            }
        }

        // 2. Otherwise check Ayah 1 of all bundled Surahs (handles starting fresh or jumping to Ikhlas after Bismillah)
        val allowJumpFromBismillah = activeSurahNumber == null ||
            (activeSurahNumber == 1 && (lastRevealedAyahInActive ?: 0) <= 1)
        if (allowJumpFromBismillah) {
            for ((surahNum, ayahs) in bundledBySurah) {
                if (surahNum == activeSurahNumber && (lastRevealedAyahInActive ?: 0) >= 1) continue
                val first = ayahs.firstOrNull() ?: continue
                matchAyah(spokenRaw, first)?.let {
                    return (surahArabicNames[surahNum].orEmpty()) to it
                }
            }
        }

        return null
    }
}
