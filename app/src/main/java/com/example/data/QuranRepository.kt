package com.example.data

import android.content.Context
import android.util.Log
import com.example.data.local.AyahEntity
import com.example.data.local.OfflineQuranAssets
import com.example.data.local.QuranDao
import com.example.data.local.QuranSeedData
import com.example.data.local.RecitationReportEntity
import com.example.data.local.ReportDao
import com.example.data.local.SurahEntity
import com.example.data.local.TajweedAyahEntity
import com.example.data.model.AyahInfo
import com.example.data.model.DimensionEvaluation
import com.example.data.model.FindingSeverity
import com.example.data.model.RecitationFinding
import com.example.data.model.RecitationReport
import com.example.data.model.SurahInfo
import com.example.data.model.TajweedRuleCategory
import com.example.data.remote.AlQuranApiService
import com.example.data.tajweed.BundledTajweedData
import com.example.data.tajweed.ParsedTajweedAyah
import com.example.data.tajweed.TajweedMarkupParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "QuranRepository"

class QuranRepository(
    private val quranDao: QuranDao,
    private val reportDao: ReportDao,
    private val apiService: AlQuranApiService,
    private val appContext: Context? = null
) {
    val allSurahs: Flow<List<SurahInfo>> = quranDao.observeAllSurahs().map { entities ->
        entities.map {
            SurahInfo(
                number = it.number,
                nameArabic = it.nameArabic,
                nameEnglish = it.nameEnglish,
                revelationType = it.revelationType,
                ayahCount = it.ayahCount
            )
        }
    }

    val savedReports: Flow<List<RecitationReport>> = reportDao.observeReports().map { entities ->
        entities.mapNotNull { entity ->
            runCatching { deserializeReport(entity) }.getOrNull()
        }
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (quranDao.getSurahCount() < 114) {
            quranDao.insertSurahs(QuranSeedData.allSurahs)
        }
        val fatiha = quranDao.getAyahsForSurah(1)
        if (fatiha.isEmpty()) {
            quranDao.insertAyahs(QuranSeedData.bundledAyahs)
        }
        val fatihaTajweed = quranDao.getTajweedAyahsForSurah(1)
        if (fatihaTajweed.isEmpty()) {
            val bundledEntities = BundledTajweedData.bundledMarkup.flatMap { (surahNum, rows) ->
                rows.map { (ayahNum, globalNum, markup) ->
                    TajweedAyahEntity(
                        surahNumber = surahNum,
                        numberInSurah = ayahNum,
                        globalNumber = globalNum,
                        textTajweedMarkup = markup
                    )
                }
            }
            quranDao.insertTajweedAyahs(bundledEntities)
        }
    }

    suspend fun refreshSurahListFromRemote() = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAllSurahs()
            if (response.data.size == 114) {
                quranDao.insertSurahs(
                    response.data.map { dto ->
                        SurahEntity(
                            number = dto.number,
                            nameArabic = dto.name,
                            nameEnglish = dto.englishName,
                            revelationType = dto.revelationType,
                            ayahCount = dto.numberOfAyahs
                        )
                    }
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not refresh Surah list from network; using seeded list.", e)
        }
    }

    suspend fun getSurahInfo(surahNumber: Int): SurahInfo? = withContext(Dispatchers.IO) {
        ensureSeeded()
        quranDao.getSurahByNumber(surahNumber)?.let {
            SurahInfo(it.number, it.nameArabic, it.nameEnglish, it.revelationType, it.ayahCount)
        }
    }

    suspend fun getAyahsForSurah(surahNumber: Int): Result<List<AyahInfo>> = withContext(Dispatchers.IO) {
        ensureSeeded()
        appContext?.let { ctx ->
            val offline = OfflineQuranAssets.getUthmaniSurah(ctx, surahNumber)
            if (offline.isNotEmpty()) {
                return@withContext Result.success(offline)
            }
        }
        val cached = quranDao.getAyahsForSurah(surahNumber)
        if (cached.isNotEmpty()) {
            return@withContext Result.success(
                cached.map { AyahInfo(it.surahNumber, it.numberInSurah, it.globalNumber, it.textUthmani) }
            )
        }

        return@withContext try {
            val response = apiService.getSurahUthmani(surahNumber)
            val entities = response.data.ayahs.map { dto ->
                AyahEntity(
                    surahNumber = surahNumber,
                    numberInSurah = dto.numberInSurah,
                    globalNumber = dto.number,
                    textUthmani = dto.text.trim()
                )
            }
            quranDao.insertAyahs(entities)
            Result.success(
                entities.map { AyahInfo(it.surahNumber, it.numberInSurah, it.globalNumber, it.textUthmani) }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch Uthmani Surah $surahNumber", e)
            Result.failure(e)
        }
    }

    suspend fun getTajweedAyahsForSurah(surahNumber: Int): Result<List<ParsedTajweedAyah>> =
        withContext(Dispatchers.IO) {
            ensureSeeded()
            appContext?.let { ctx ->
                val offline = OfflineQuranAssets.getTajweedSurah(ctx, surahNumber)
                if (offline.isNotEmpty()) {
                    return@withContext Result.success(offline)
                }
            }
            val cached = quranDao.getTajweedAyahsForSurah(surahNumber)
            if (cached.isNotEmpty()) {
                return@withContext Result.success(
                    cached.map {
                        TajweedMarkupParser.parse(
                            surahNumber = it.surahNumber,
                            numberInSurah = it.numberInSurah,
                            globalNumber = it.globalNumber,
                            markup = it.textTajweedMarkup
                        )
                    }
                )
            }

            try {
                val response = apiService.getSurahTajweed(surahNumber)
                val entities = response.data.ayahs.map { dto ->
                    TajweedAyahEntity(
                        surahNumber = surahNumber,
                        numberInSurah = dto.numberInSurah,
                        globalNumber = dto.number,
                        textTajweedMarkup = dto.text.trim()
                    )
                }
                quranDao.insertTajweedAyahs(entities)
                Result.success(
                    entities.map {
                        TajweedMarkupParser.parse(
                            surahNumber = it.surahNumber,
                            numberInSurah = it.numberInSurah,
                            globalNumber = it.globalNumber,
                            markup = it.textTajweedMarkup
                        )
                    }
                )
            } catch (e: Exception) {
                Log.w(TAG, "Failed to fetch quran-tajweed for Surah $surahNumber; checking local Uthmani fallback.", e)
                val localUthmani = quranDao.getAyahsForSurah(surahNumber)
                if (localUthmani.isNotEmpty()) {
                    Result.success(
                        localUthmani.map {
                            TajweedMarkupParser.analyzeUthmaniFallback(
                                surahNumber = it.surahNumber,
                                numberInSurah = it.numberInSurah,
                                globalNumber = it.globalNumber,
                                uthmaniText = it.textUthmani
                            )
                        }
                    )
                } else {
                    Result.failure(e)
                }
            }
        }

    private val tafsirCache = mutableMapOf<Int, Map<Int, String>>()

    suspend fun getTafsirMuyassarForSurah(surahNumber: Int): Map<Int, String> =
        withContext(Dispatchers.IO) {
            tafsirCache[surahNumber]?.let { return@withContext it }
            appContext?.let { ctx ->
                val offline = OfflineQuranAssets.getTafsirMuyassarSurah(ctx, surahNumber)
                if (offline.isNotEmpty()) {
                    tafsirCache[surahNumber] = offline
                    return@withContext offline
                }
            }
            try {
                val response = apiService.getSurahMuyassar(surahNumber)
                val map = response.data.ayahs.associate { it.numberInSurah to it.text.trim() }
                if (map.isNotEmpty()) {
                    tafsirCache[surahNumber] = map
                }
                map
            } catch (e: Exception) {
                Log.w(TAG, "Could not fetch ar.muyassar tafsir for Surah $surahNumber", e)
                emptyMap()
            }
        }

    suspend fun saveReport(report: RecitationReport): Long = withContext(Dispatchers.IO) {
        val confirmedCount = report.findings.count { it.severity == FindingSeverity.CONFIRMED_ERROR }
        val uncertainCount = report.findings.count { it.severity == FindingSeverity.NEEDS_SHEIKH }
        val entity = RecitationReportEntity(
            timestampMillis = report.timestampMillis,
            surahNumber = report.surahNumber,
            surahNameArabic = report.surahNameArabic,
            startAyah = report.startAyah,
            endAyah = report.endAyah,
            correctWordsCount = report.correctWords.size,
            confirmedErrorsCount = confirmedCount,
            needsSheikhCount = uncertainCount,
            reportJson = serializeReport(report)
        )
        reportDao.insertReport(entity)
    }

    suspend fun deleteReport(id: Long) = withContext(Dispatchers.IO) {
        reportDao.deleteReport(id)
    }

    suspend fun clearAllReports() = withContext(Dispatchers.IO) {
        reportDao.clearAllReports()
    }

    private fun serializeReport(report: RecitationReport): String {
        val root = JSONObject()
        root.put("generalFeedbackArabic", report.generalFeedbackArabic)
        val correctArr = JSONArray()
        report.correctWords.forEach { correctArr.put(it) }
        root.put("correctWords", correctArr)

        val findingsArr = JSONArray()
        report.findings.forEach { f ->
            val obj = JSONObject()
            obj.put("id", f.id)
            obj.put("surahNumber", f.surahNumber)
            obj.put("ayahNumber", f.ayahNumber)
            obj.put("wordIndex", f.wordIndex)
            obj.put("wordUthmani", f.wordUthmani)
            obj.put("letterOrHarakah", f.letterOrHarakah)
            obj.put("ruleCategory", f.ruleCategory.name)
            obj.put("severity", f.severity.name)
            obj.put("explanationArabic", f.explanationArabic)
            obj.put("correctPronunciationGuide", f.correctPronunciationGuide)
            obj.put("globalAyahNumber", f.globalAyahNumber)
            findingsArr.put(obj)
        }
        root.put("findings", findingsArr)

        val dimsArr = JSONArray()
        report.dimensions.forEach { d ->
            val obj = JSONObject()
            obj.put("category", d.category.name)
            obj.put("statusLabel", d.statusLabel)
            obj.put("notesArabic", d.notesArabic)
            obj.put("confirmedIssuesCount", d.confirmedIssuesCount)
            obj.put("uncertainIssuesCount", d.uncertainIssuesCount)
            dimsArr.put(obj)
        }
        root.put("dimensions", dimsArr)
        return root.toString()
    }

    private fun deserializeReport(entity: RecitationReportEntity): RecitationReport {
        val root = JSONObject(entity.reportJson)
        val correctWords = mutableListOf<String>()
        val correctArr = root.optJSONArray("correctWords") ?: JSONArray()
        for (i in 0 until correctArr.length()) {
            correctWords.add(correctArr.getString(i))
        }

        val findings = mutableListOf<RecitationFinding>()
        val findingsArr = root.optJSONArray("findings") ?: JSONArray()
        for (i in 0 until findingsArr.length()) {
            val o = findingsArr.getJSONObject(i)
            findings.add(
                RecitationFinding(
                    id = o.optString("id"),
                    surahNumber = o.optInt("surahNumber", entity.surahNumber),
                    ayahNumber = o.optInt("ayahNumber", entity.startAyah),
                    wordIndex = o.optInt("wordIndex", 0),
                    wordUthmani = o.optString("wordUthmani"),
                    letterOrHarakah = o.optString("letterOrHarakah"),
                    ruleCategory = runCatching { TajweedRuleCategory.valueOf(o.optString("ruleCategory")) }
                        .getOrDefault(TajweedRuleCategory.OTHER),
                    severity = runCatching { FindingSeverity.valueOf(o.optString("severity")) }
                        .getOrDefault(FindingSeverity.NEEDS_SHEIKH),
                    explanationArabic = o.optString("explanationArabic"),
                    correctPronunciationGuide = o.optString("correctPronunciationGuide"),
                    globalAyahNumber = o.optInt("globalAyahNumber", 1)
                )
            )
        }

        val dimensions = mutableListOf<DimensionEvaluation>()
        val dimsArr = root.optJSONArray("dimensions") ?: JSONArray()
        for (i in 0 until dimsArr.length()) {
            val o = dimsArr.getJSONObject(i)
            dimensions.add(
                DimensionEvaluation(
                    category = runCatching { TajweedRuleCategory.valueOf(o.optString("category")) }
                        .getOrDefault(TajweedRuleCategory.OTHER),
                    statusLabel = o.optString("statusLabel"),
                    notesArabic = o.optString("notesArabic"),
                    confirmedIssuesCount = o.optInt("confirmedIssuesCount", 0),
                    uncertainIssuesCount = o.optInt("uncertainIssuesCount", 0)
                )
            )
        }

        return RecitationReport(
            id = entity.id,
            timestampMillis = entity.timestampMillis,
            surahNumber = entity.surahNumber,
            surahNameArabic = entity.surahNameArabic,
            startAyah = entity.startAyah,
            endAyah = entity.endAyah,
            correctWords = correctWords,
            findings = findings,
            dimensions = dimensions,
            generalFeedbackArabic = root.optString("generalFeedbackArabic")
        )
    }
}
