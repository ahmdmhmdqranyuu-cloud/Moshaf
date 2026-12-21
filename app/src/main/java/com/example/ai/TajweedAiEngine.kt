package com.example.ai

import android.util.Log
import com.example.data.model.AyahInfo
import com.example.data.model.FindingSeverity
import com.example.data.model.RecitationFinding
import com.example.data.model.TajweedRuleCategory
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val TAG = "TajweedAiEngine"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class ChunkAnalysisResult(
    val detectedSurahNumber: Int,
    val detectedAyahNumber: Int,
    val currentWordIndex: Int,
    val confirmedAdvanceToNextAyah: Boolean,
    val speechHeard: Boolean,
    val correctWords: List<String>,
    val findings: List<RecitationFinding>,
    val overallNoteArabic: String
)

class TajweedAiEngine {

    private val analysisSchema = Schema.obj(
        properties = mapOf(
            "speechHeard" to Schema.boolean(description = "True if clear Quran recitation voice was heard in the audio clip"),
            "detectedSurahNumber" to Schema.integer(description = "Detected Surah number 1-114"),
            "detectedAyahNumber" to Schema.integer(description = "Exact Ayah number currently being recited"),
            "currentWordIndex" to Schema.integer(description = "0-based index of the last clearly recited word in that ayah"),
            "confirmedAdvanceToNextAyah" to Schema.boolean(description = "True only when the audio clearly proves the reciter entered the next ayah"),
            "correctWords" to Schema.array(
                items = Schema.string(),
                description = "Uthmani words recited correctly in this segment"
            ),
            "findings" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "ayahNumber" to Schema.integer(description = "Ayah number of the finding"),
                        "wordIndex" to Schema.integer(description = "0-based word index in the ayah"),
                        "wordUthmani" to Schema.string(description = "Exact word in Uthmani script"),
                        "letterOrHarakah" to Schema.string(description = "Specific letter, harakah, or elongation involved"),
                        "ruleCategory" to Schema.enumeration(
                            values = TajweedRuleCategory.entries.map { it.name },
                            description = "Exact Tajweed rule category"
                        ),
                        "severity" to Schema.enumeration(
                            values = FindingSeverity.entries.map { it.name },
                            description = "CONFIRMED_ERROR only when certain; NEEDS_SHEIKH if uncertain or audio unclear"
                        ),
                        "explanationArabic" to Schema.string(description = "Respectful teacher explanation in clear Arabic"),
                        "correctPronunciationGuide" to Schema.string(description = "How to articulate the word accurately")
                    )
                ),
                description = "Confirmed errors or spots requiring human Sheikh review. Leave empty if recitation is correct."
            ),
            "overallNoteArabic" to Schema.string(description = "Brief encouraging teacher note in Arabic")
        )
    )

    private val systemPrompt = content {
        text(
            """
            أنت «الشيخ الإلكتروني الذكي»، شيخٌ مُجيز متخصص في تعليم القرآن الكريم برواية حفص عن عاصم وأحكام التجويد الدقيقة.
            مهمتك تحليل المقطع الصوتي للتلاوة مباشرة سماعياً (وليس مجرد تحويل الصوت إلى نص)، ومطابقته حرفاً وحركةً وتجويداً مع النص القرآني العثماني المرجعي.

            قواعد صارمة لا يجوز مخالفتها:
            1. التزم تماماً بالرسم العثماني دون تغيير أو تحريف أي حرف من الآيات.
            2. افحص بدقة جميع جوانب التجويد:
               - HARAKAT: الفتحة والضمة والكسرة والسكون والتنوين والشدة.
               - QALQALAH: حروف القلقلة (ق، ط، ب، ج، د) خصوصاً عند السكون والوقف.
               - GHUNNAH: مقدار الغنة (حركتان) في النون والميم المشددتين وحالاتها.
               - MADD: التمييز بين المد الطبيعي والمدود الفرعية ومراقبة مقاديرها.
               - NOON_MEEM: الإدغام والإخفاء والإظهار والإقلاب وأحكام الميم الساكنة.
               - TAFKHIM_TARQIQ: التفخيم والترقيق خصوصاً الراء واللام ولفظ الجلالة.
               - MAKHARIJ: مخارج الحروف وصفاتها والخلط بين الحروف المتقاربة.
               - WORD_ACCURACY: إبدال كلمة أو إسقاطها أو زيادتها.
            3. لا تعتبر اختلاف نبرة الصوت أو طبيعة الصوت أو سرعة القراءة المعتدلة خطأً قرآنياً.
            4. لا تختلق أخطاءً أبداً ولا تصحح قراءة صحيحة. إذا كانت التلاوة صحيحة فاترك قائمة findings فارغة.
            5. لا تعين confirmedAdvanceToNextAyah = true إلا إذا تأكدت سماعياً أن القارئ بدأ بالفعل بقراءة الآية التالية.
            6. إذا لم تستطع التأكد سماعياً من صحة النطق أو كان الصوت غير واضح في موضع معين، فاجعل severity = "NEEDS_SHEIKH" واجعل شرح explanationArabic يتضمن حرفياً عبارة: «هذا الموضع يحتاج إلى مراجعة شيخ متخصص».
            7. لا تضع أي درجات أو نسب مئوية رقمية للدقة في أي حقل نصي.
            """.trimIndent()
        )
    }

    private fun buildModelConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = analysisSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (MINIMAL returns HTTP 400).
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildModelConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildModelConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzeRecitationChunk(
        wavBytes: ByteArray,
        surahNumber: Int,
        surahNameArabic: String,
        currentAyahIndex: Int,
        contextAyahs: List<AyahInfo>,
        autoDetectPosition: Boolean,
        retryTargetWord: String? = null
    ): Result<ChunkAnalysisResult> {
        if (wavBytes.size > 18 * 1024 * 1024) {
            return Result.failure(IllegalArgumentException("حجم المقطع الصوتي يتجاوز الحد المسموح."))
        }

        val currentAyah = contextAyahs.getOrNull(currentAyahIndex)
        val nextAyah = contextAyahs.getOrNull(currentAyahIndex + 1)

        val promptText = buildString {
            if (retryTargetWord != null && currentAyah != null) {
                appendLine("وضع إعادة المحاولة لكلمة محددة:")
                appendLine("السورة: $surahNameArabic (رقم $surahNumber) - الآية رقم ${currentAyah.numberInSurah}")
                appendLine("الكلمة المستهدفة بالرسم العثماني: $retryTargetWord")
                appendLine("الآية الكاملة للسياق: ${currentAyah.textUthmani}")
                appendLine("استمع لنطق القارئ لهذه الكلمة بدقة، وتحقق هل أتقن الحرف والحركة وحكم التجويد أم لا.")
            } else if (autoDetectPosition) {
                appendLine("وضع التعرف التلقائي على السورة والآية:")
                appendLine("تعرّف على السورة (1-114) والآية التي يتلوها القارئ من هذا المقطع الصوتي.")
                if (currentAyah != null) {
                    appendLine("للمرجعية، الموضع المفتوح حالياً هو $surahNameArabic آية ${currentAyah.numberInSurah}: ${currentAyah.textUthmani}")
                }
            } else if (currentAyah != null) {
                appendLine("السورة الحالية: $surahNameArabic (رقم $surahNumber)")
                appendLine("الآية الحالية (رقم ${currentAyah.numberInSurah}): ${currentAyah.textUthmani}")
                appendLine("كلمات الآية الحالية مفهرسة:")
                currentAyah.words.forEachIndexed { idx, w -> append("$idx:$w ") }
                appendLine()
                if (nextAyah != null) {
                    appendLine("الآية التالية للمقارنة فقط عند الانتقال المؤكد (رقم ${nextAyah.numberInSurah}): ${nextAyah.textUthmani}")
                }
                appendLine("حلّل صوت التلاوة المرفق بدقة وحدد الكلمة الحالية وأي خطأ مؤكد أو موضع يحتاج لمراجعة شيخ.")
            }
        }

        val requestContent = content {
            inlineData(wavBytes, "audio/wav")
            text(promptText)
        }

        return try {
            val rawJson = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(requestContent).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("لم يُرجع محرك الذكاء الاصطناعي استجابة. يرجى المحاولة مرة أخرى."))
            }

            val parsed = parseResult(
                rawJson = rawJson,
                fallbackSurah = surahNumber,
                fallbackAyah = currentAyah?.numberInSurah ?: 1,
                contextAyahs = contextAyahs
            )
            Result.success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Tajweed analysis timed out", e)
            Result.failure(Exception("انتهت مهلة تحليل المقطع الصوتي. يرجى المحاولة مرة أخرى."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Tajweed analysis failed", e)
            val msg = e.localizedMessage.orEmpty()
            val userFacing = when {
                msg.contains("403", ignoreCase = true) || msg.contains("App Check", ignoreCase = true) ->
                    "تعذر التحقق من خدمة Firebase AI Logic (App Check). تأكد من إتمام إعداد Firebase للمشروع."
                msg.contains("Default FirebaseApp is not initialized", ignoreCase = true) ->
                    "محرك Firebase AI Logic غير مُهيأ بعد. يلزم إتمام إعداد google-services.json وتفعيل Firebase."
                else -> "تعذر تحليل المقطع الصوتي: ${msg.ifBlank { "خطأ غير متوقع" }}"
            }
            Result.failure(Exception(userFacing, e))
        }
    }

    private fun parseResult(
        rawJson: String,
        fallbackSurah: Int,
        fallbackAyah: Int,
        contextAyahs: List<AyahInfo>
    ): ChunkAnalysisResult {
        val json = JSONObject(rawJson)
        val speechHeard = json.optBoolean("speechHeard", false)
        val detectedSurah = json.optInt("detectedSurahNumber", fallbackSurah).coerceIn(1, 114)
        val detectedAyah = json.optInt("detectedAyahNumber", fallbackAyah).coerceAtLeast(1)
        val currentWordIndex = json.optInt("currentWordIndex", 0).coerceAtLeast(0)
        val confirmedAdvance = json.optBoolean("confirmedAdvanceToNextAyah", false)
        val overallNote = json.optString("overallNoteArabic", "")

        val correctWords = mutableListOf<String>()
        val correctArr = json.optJSONArray("correctWords") ?: JSONArray()
        for (i in 0 until correctArr.length()) {
            val w = correctArr.optString(i).trim()
            if (w.isNotEmpty()) correctWords.add(w)
        }

        val findings = mutableListOf<RecitationFinding>()
        val findingsArr = json.optJSONArray("findings") ?: JSONArray()
        for (i in 0 until findingsArr.length()) {
            val o = findingsArr.optJSONObject(i) ?: continue
            val ayahNum = o.optInt("ayahNumber", detectedAyah)
            val globalAyah = contextAyahs.firstOrNull {
                it.surahNumber == detectedSurah && it.numberInSurah == ayahNum
            }?.globalNumber ?: contextAyahs.firstOrNull { it.numberInSurah == ayahNum }?.globalNumber ?: 1

            val category = runCatching {
                TajweedRuleCategory.valueOf(o.optString("ruleCategory"))
            }.getOrDefault(TajweedRuleCategory.OTHER)

            val severity = runCatching {
                FindingSeverity.valueOf(o.optString("severity"))
            }.getOrDefault(FindingSeverity.NEEDS_SHEIKH)

            val rawExplanation = o.optString("explanationArabic", "").trim()
            val explanation = if (severity == FindingSeverity.NEEDS_SHEIKH &&
                !rawExplanation.contains("شيخ متخصص")
            ) {
                "هذا الموضع يحتاج إلى مراجعة شيخ متخصص. $rawExplanation".trim()
            } else {
                rawExplanation
            }

            findings.add(
                RecitationFinding(
                    id = UUID.randomUUID().toString(),
                    surahNumber = detectedSurah,
                    ayahNumber = ayahNum,
                    wordIndex = o.optInt("wordIndex", 0).coerceAtLeast(0),
                    wordUthmani = o.optString("wordUthmani", ""),
                    letterOrHarakah = o.optString("letterOrHarakah", ""),
                    ruleCategory = category,
                    severity = severity,
                    explanationArabic = explanation,
                    correctPronunciationGuide = o.optString("correctPronunciationGuide", ""),
                    globalAyahNumber = globalAyah
                )
            )
        }

        return ChunkAnalysisResult(
            detectedSurahNumber = detectedSurah,
            detectedAyahNumber = detectedAyah,
            currentWordIndex = currentWordIndex,
            confirmedAdvanceToNextAyah = confirmedAdvance,
            speechHeard = speechHeard,
            correctWords = correctWords,
            findings = findings,
            overallNoteArabic = overallNote
        )
    }
}
