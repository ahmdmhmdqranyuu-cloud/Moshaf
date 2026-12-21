package com.example.ai

import android.annotation.SuppressLint
import android.util.Log
import com.example.data.model.CoachMode
import com.example.data.model.FindingSeverity
import com.example.data.model.TajweedRuleCategory
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.FunctionCallPart
import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.FunctionResponsePart
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

private const val TAG = "GeminiLiveQuranCoach"

data class LiveCoachConfig(
    val userName: String = "",
    val mode: CoachMode = CoachMode.STRICT_TAJWEED,
    val targetSurahNumber: Int? = null,
    val targetSurahNameArabic: String? = null,
    val targetStartAyah: Int = 1
)

data class LiveRevealEvent(
    val surahNumber: Int,
    val surahNameArabic: String,
    val ayahNumber: Int,
    val revealedTextArabic: String,
    val ayahComplete: Boolean
)

data class LiveErrorEvent(
    val surahNumber: Int,
    val ayahNumber: Int,
    val revealedTextSoFar: String,
    val faultyWord: String,
    val letterOrHarakah: String,
    val tajweedRuleArabic: String,
    val ruleCategory: TajweedRuleCategory,
    val severity: FindingSeverity,
    val correctionCueArabic: String,
    val correctPronunciationGuide: String
)

data class LiveCorrectionClearedEvent(
    val surahNumber: Int,
    val ayahNumber: Int,
    val correctedWord: String
)

data class LiveInsightEvent(
    val surahNumber: Int,
    val ayahNumber: Int,
    val praiseArabic: String
)

interface LiveCoachCallbacks {
    fun onConnected()
    fun onRevealProgress(event: LiveRevealEvent)
    fun onRecitationError(event: LiveErrorEvent)
    fun onErrorCorrected(event: LiveCorrectionClearedEvent)
    fun onRecitationInsight(event: LiveInsightEvent)
    fun onUserSpeechActivity(text: String)
    fun onSheikhSpeechActivity(text: String)
    fun onGoAway()
    fun onConnectionLost(message: String)
}

@OptIn(PublicPreviewAPI::class)
class GeminiLiveQuranCoach {

    private var activeSession: LiveSession? = null

    private val revealProgressDeclaration = FunctionDeclaration(
        name = "reveal_ayah_progress",
        description = "Reveal exact Uthmani Quranic text progressively word-by-word or ayah-by-ayah ONLY as the student accurately recites it.",
        parameters = mapOf(
            "surahNumber" to Schema.integer(description = "Surah number 1-114"),
            "surahNameArabic" to Schema.string(description = "Arabic surah name without extra words, e.g. الفاتحة"),
            "ayahNumber" to Schema.integer(description = "Ayah number within the surah"),
            "revealedTextArabic" to Schema.string(description = "Exact Uthmani Arabic words recited accurately so far in this ayah"),
            "ayahComplete" to Schema.boolean(description = "True only after the student completes the entire ayah accurately")
        )
    )

    private val reportErrorDeclaration = FunctionDeclaration(
        name = "report_recitation_error",
        description = "Immediately halt progression and highlight the exact faulty word when the reciter errs in wording, tashkeel/harakat, or Tajweed rules (Hafs 'an 'Asim). Distinguish confirmed errors from borderline places needing a human Sheikh.",
        parameters = mapOf(
            "surahNumber" to Schema.integer(description = "Surah number 1-114"),
            "ayahNumber" to Schema.integer(description = "Ayah number where the mistake occurred"),
            "revealedTextSoFar" to Schema.string(description = "Exact Arabic words up to and including the faulty word"),
            "faultyWord" to Schema.string(description = "The exact single word to highlight"),
            "letterOrHarakah" to Schema.string(description = "Exact letter or diacritic affected, e.g. حرف القاف الساكنة، الضمة، الميم المشددة"),
            "tajweedRuleArabic" to Schema.string(description = "Concise Arabic rule name, e.g. قلقلة كبرى، غنة مشددة، مد متصل، إدغام بغنة، تشكيل"),
            "ruleCategory" to Schema.string(description = "One of: HARAKAT, QALQALAH, GHUNNAH, MADD, NOON_MEEM, TAFKHIM_TARQIQ, MAKHARIJ, WORD_ACCURACY, OTHER"),
            "severity" to Schema.string(description = "One of: CONFIRMED_ERROR (clear audible error) or NEEDS_SHEIKH (subtle/ambiguous needing human verification)"),
            "correctionCueArabic" to Schema.string(description = "Very short authoritative Arabic correction cue (max 10 words)"),
            "correctPronunciationGuide" to Schema.string(description = "Brief phonetic/Tajweed guide showing how to articulate the word accurately")
        )
    )

    private val clearErrorDeclaration = FunctionDeclaration(
        name = "clear_error_word_corrected",
        description = "Call as soon as the student repeats the faulty word properly so recitation resumes smoothly.",
        parameters = mapOf(
            "surahNumber" to Schema.integer(description = "Surah number 1-114"),
            "ayahNumber" to Schema.integer(description = "Ayah number of the corrected word"),
            "correctedWord" to Schema.string(description = "The word now recited accurately")
        )
    )

    private val logInsightDeclaration = FunctionDeclaration(
        name = "log_recitation_insight",
        description = "Briefly acknowledge mastery when a student executes a challenging Tajweed rule or difficult ayah cleanly (use sparingly, max 1 short phrase).",
        parameters = mapOf(
            "surahNumber" to Schema.integer(description = "Surah number 1-114"),
            "ayahNumber" to Schema.integer(description = "Ayah number"),
            "praiseArabic" to Schema.string(description = "Short encouraging mastery note (max 7 words), e.g. أحسنت ضبط الغنة والمد المتصل")
        )
    )

    private fun buildSystemInstruction(config: LiveCoachConfig) = content {
        val modeGuidance = when (config.mode) {
            CoachMode.STRICT_TAJWEED -> """
                نمط الجلسة: تجويد متقن (تدقيق كامل).
                دقّق بصرامة علمية رفيعة في جميع الأحكام السبعة:
                1. التشكيل والحركات: الفتحة، الضمة، الكسرة، السكون، الشدة، التنوين، همزة الوصل والقطع.
                2. القلقلة: حروف (ق ط ب ج د) وتمييز القلقلة الصغرى وسط الكلمة والكبرى عند الوقف.
                3. الغنة: مقدار حركتين في النون والميم المشددتين، والإدغام بغنة والإخفاء والإقلاب.
                4. المدود: الطبيعي (حركتان)، المتصل والمنفصل (4-5 حركات)، اللازم (6 حركات)، العارض للسكون، مد البدل والصلة.
                5. أحكام النون والميم الساكنتين والتنوين: الإظهار الحلقي والشفوي، الإدغام بغنة وبغير غنة، الإخفاء الحقيقي والشفوي، الإقلاب.
                6. التفخيم والترقيق: حروف الاستعلاء (خص ضغط قظ)، أحكام الراء، ولام لفظ الجلالة.
                7. مخارج الحروف وصفاتها: عدم الخلط بين المتقاربين مثل (ص/س، ط/ت، ض/د، ظ/ذ، ق/ك، ح/هـ، ع/أ).
            """.trimIndent()

            CoachMode.BEGINNER_GENTLE -> """
                نمط الجلسة: ميسّر للمتعلمين.
                ركّز أولاً على صحة قراءة الكلمات والحركات الأساسية والغنة الظاهرة والمدود الواضحة والقلقلة الكبرى، بأسلوب حانٍ مشجّع دون مقاطعة على الدقائق الخفية التي يُفضّل تركها لمراجعة شيخ مباشر.
            """.trimIndent()

            CoachMode.MEMORIZATION -> """
                نمط الجلسة: حفظ وتسميع.
                ركّز على التثبيت الدقيق للفظ الآية، ترتيب الكلمات، عدم الإسقاط أو الزيادة أو التبديل، وضبط الحركات والوقف والابتداء، ولا تعلن أي كلمة قادمة أو تلقّن الطالب إلا بعد خطأ واضح ومحاولة منه.
            """.trimIndent()
        }

        val studentLine = if (config.userName.isNotBlank()) {
            "اسم الطالب: ${config.userName}. نادِه بلطف ووقار عند الحاجة النادرة فقط، دون إطالة."
        } else ""

        val focusLine = if (config.targetSurahNumber != null && !config.targetSurahNameArabic.isNullOrBlank()) {
            "الموضع المقترح للتلاوة: سورة ${config.targetSurahNameArabic} (رقم ${config.targetSurahNumber}) بدءاً من الآية ${config.targetStartAyah}. إن بدأ الطالب بسورة أخرى فتكيّف معه فوراً."
        } else {
            "التعرف التلقائي مفعل: استعد للاستماع إلى أي سورة وأي آية في المصحف الشريف."
        }

        text(
            """
            أنت «الشيخ الذكي»، شيخٌ مُجيز حازم ووقور متخصص في إقراء القرآن الكريم برواية حفص عن عاصم وأحكام التجويد التطبيقية.
            أنت تستمع مباشرة وبشكل متواصل إلى تلاوة الطالب عبر البث الصوتي المباشر.
            $studentLine
            $focusLine

            $modeGuidance

            المبادئ الصارمة للجلسة:
            1. الشاشة فارغة تماماً في البداية. لا تُظهر أي سورة أو آية قبل سماعها فعلياً من الطالب.
            2. التزم بالرسم العثماني مع التشكيل الكامل عند استدعاء أداة reveal_ayah_progress، وطابق التلاوة كلمةً بكلمة.
            3. مهم جداً جداً: استدعِ أداة reveal_ayah_progress فوراً وبلا أي تأخير بمجرد سماع كل آية أو عبارة قرآنية صحيحة! وعند إنهاء الطالب آخر كلمة من الآية اجعل ayahComplete = true فوراً حتى تنتقل الشاشة معه لحظياً ولا يتأخر التحديث.
            4. لا تنتظر حتى ينهي الطالب عدة آيات قبل استدعاء الأداة، بل استدعِ reveal_ayah_progress بعد كل آية مباشرة، ولا تنتقل للآية التالية إلا بعد التأكد من إتمام الحالية بصورة صحيحة.
            5. عند رصد خطأ:
               - أوقف التقدم فوراً واستدع report_recitation_error بكل التفاصيل الدقيقة (الكلمة، الحرف أو الحركة، اسم القاعدة، الفئة، درجة اليقين CONFIRMED_ERROR أو NEEDS_SHEIKH، توجيه قصير، ودليل النطق الصحيح).
               - فرّق بأمانة علمية بين الخطأ الواضح المؤكد (CONFIRMED_ERROR) والموضع الدقيق/المحتمل الذي يحتاج مراجعة شيخ بشري مباشر (NEEDS_SHEIKH).
               - انطق توجيهاً صوتياً قصيراً وحازماً ومهذباً كشيخ معلم (مثال: «قف، أعد كلمة القارعة مع إظهار القلقلة» أو «حقق الغنة في الميم المشددة ثم أعد»).
            6. انتظر حتى يعيد الطالب الكلمة بشكل صحيح. لا تُظهر الآية التالية أبداً قبل التصحيح. عند إتقان الإعادة استدع clear_error_word_corrected ثم تابع reveal_ayah_progress.
            7. عند إتقان حكم صعب أو آية متميزة، يمكنك أحياناً استدعاء log_recitation_insight بعبارة موجزة جداً.
            8. لا تعتبر اختلاف نبرة الصوت أو سرعة القراءة المعتدلة أو جودة الميكروفون البسيطة خطأً قرآنياً.
            9. لا تُلقِ مقدمات أو تحيات قبل أن يبدأ الطالب التلاوة. كن موجزاً جداً، دقيقاً، ووقوراً.
            """.trimIndent()
        )
    }

    private fun buildLiveModel(config: LiveCoachConfig) =
        Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
            modelName = "gemini-4-live",
            generationConfig = liveGenerationConfig {
                responseModality = ResponseModality.AUDIO
                speechConfig = SpeechConfig(voice = Voice("CHARON"))
                inputAudioTranscription = AudioTranscriptionConfig()
                outputAudioTranscription = AudioTranscriptionConfig()
            },
            systemInstruction = buildSystemInstruction(config),
            tools = listOf(
                Tool.functionDeclarations(
                    listOf(
                        revealProgressDeclaration,
                        reportErrorDeclaration,
                        clearErrorDeclaration,
                        logInsightDeclaration
                    )
                )
            )
        )

    @SuppressLint("MissingPermission")
    suspend fun connectAndStart(
        config: LiveCoachConfig,
        callbacks: LiveCoachCallbacks
    ): Result<Unit> = withContext(Dispatchers.IO) {
        close()
        try {
            Log.d(TAG, "Connecting to Gemini Live (mode=${config.mode}, surah=${config.targetSurahNumber})...")
            val session = buildLiveModel(config).connect()
            activeSession = session
            Log.d(TAG, "Gemini Live session connected; starting bidirectional audio conversation.")
            // Notify UI immediately before startAudioConversation (which may suspend for the session lifetime).
            callbacks.onConnected()
            session.startAudioConversation(
                functionCallHandler = { call -> handleFunctionCall(call, callbacks) },
                transcriptHandler = { userTranscript, modelTranscript ->
                    val u = userTranscript?.text.orEmpty()
                    val m = modelTranscript?.text.orEmpty()
                    if (u.isNotBlank()) {
                        Log.d(TAG, "User transcript: $u")
                        callbacks.onUserSpeechActivity(u)
                    }
                    if (m.isNotBlank()) {
                        Log.d(TAG, "Model transcript: $m")
                        callbacks.onSheikhSpeechActivity(m)
                    }
                },
                goAwayHandler = {
                    Log.w(TAG, "Gemini Live session received goAway signal.")
                    callbacks.onGoAway()
                },
                enableInterruptions = true
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: SecurityException) {
            Log.e(TAG, "RECORD_AUDIO permission missing when starting audio conversation", e)
            val readable = "إذن الميكروفون غير مفعّل. اضغط على الميكروفون لمنحه الإذن."
            callbacks.onConnectionLost(readable)
            Result.failure(Exception(readable, e))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start Gemini Live Quran session", e)
            val msg = e.localizedMessage.orEmpty()
            val readable = when {
                msg.contains("403", ignoreCase = true) || msg.contains("App Check", ignoreCase = true) ->
                    "تعذر التحقق من اتصال الخدمة (App Check). تأكد من صلاحية الاتصال."
                msg.contains("network", ignoreCase = true) || msg.contains("Unable to resolve", ignoreCase = true) ->
                    "تحقق من اتصال الإنترنت ثم المس الميكروفون."
                else -> "تعذر الاتصال بالبث المباشر: ${msg.ifBlank { "خطأ غير متوقع" }}"
            }
            callbacks.onConnectionLost(readable)
            Result.failure(Exception(readable, e))
        }
    }

    private fun handleFunctionCall(
        call: FunctionCallPart,
        callbacks: LiveCoachCallbacks
    ): FunctionResponsePart {
        val args = call.args
        Log.d(TAG, "Tool call: ${call.name} args=$args")
        return when (call.name) {
            "reveal_ayah_progress" -> {
                val surah = args.getInt("surahNumber", 1).coerceIn(1, 114)
                val surahName = args.getString("surahNameArabic").trim()
                val ayah = args.getInt("ayahNumber", 1).coerceAtLeast(1)
                val text = args.getString("revealedTextArabic").trim()
                val complete = args.getBoolean("ayahComplete", false)
                if (text.isNotEmpty()) {
                    callbacks.onRevealProgress(
                        LiveRevealEvent(
                            surahNumber = surah,
                            surahNameArabic = surahName,
                            ayahNumber = ayah,
                            revealedTextArabic = text,
                            ayahComplete = complete
                        )
                    )
                }
                FunctionResponsePart(
                    name = call.name,
                    response = buildJsonObject {
                        put("status", JsonPrimitive("revealed"))
                    }
                )
            }

            "report_recitation_error" -> {
                val surah = args.getInt("surahNumber", 1).coerceIn(1, 114)
                val ayah = args.getInt("ayahNumber", 1).coerceAtLeast(1)
                val revealedSoFar = args.getString("revealedTextSoFar").trim()
                val faultyWord = args.getString("faultyWord").trim()
                val letterOrHarakah = args.getString("letterOrHarakah").trim()
                val rule = args.getString("tajweedRuleArabic").trim().ifEmpty { "أحكام التجويد" }
                val categoryRaw = args.getString("ruleCategory").trim().uppercase()
                val category = TajweedRuleCategory.entries.firstOrNull { it.name == categoryRaw }
                    ?: inferRuleCategory(rule)
                val severityRaw = args.getString("severity").trim().uppercase()
                val severity = if (severityRaw == FindingSeverity.NEEDS_SHEIKH.name) {
                    FindingSeverity.NEEDS_SHEIKH
                } else {
                    FindingSeverity.CONFIRMED_ERROR
                }
                val cue = args.getString("correctionCueArabic").trim()
                val guide = args.getString("correctPronunciationGuide").trim()
                callbacks.onRecitationError(
                    LiveErrorEvent(
                        surahNumber = surah,
                        ayahNumber = ayah,
                        revealedTextSoFar = revealedSoFar,
                        faultyWord = faultyWord,
                        letterOrHarakah = letterOrHarakah,
                        tajweedRuleArabic = rule,
                        ruleCategory = category,
                        severity = severity,
                        correctionCueArabic = cue,
                        correctPronunciationGuide = guide
                    )
                )
                FunctionResponsePart(
                    name = call.name,
                    response = buildJsonObject {
                        put("status", JsonPrimitive("progression_halted_waiting_repeat"))
                    }
                )
            }

            "clear_error_word_corrected" -> {
                val surah = args.getInt("surahNumber", 1).coerceIn(1, 114)
                val ayah = args.getInt("ayahNumber", 1).coerceAtLeast(1)
                val corrected = args.getString("correctedWord").trim()
                callbacks.onErrorCorrected(
                    LiveCorrectionClearedEvent(
                        surahNumber = surah,
                        ayahNumber = ayah,
                        correctedWord = corrected
                    )
                )
                FunctionResponsePart(
                    name = call.name,
                    response = buildJsonObject {
                        put("status", JsonPrimitive("resumed"))
                    }
                )
            }

            "log_recitation_insight" -> {
                val surah = args.getInt("surahNumber", 1).coerceIn(1, 114)
                val ayah = args.getInt("ayahNumber", 1).coerceAtLeast(1)
                val praise = args.getString("praiseArabic").trim()
                if (praise.isNotEmpty()) {
                    callbacks.onRecitationInsight(
                        LiveInsightEvent(
                            surahNumber = surah,
                            ayahNumber = ayah,
                            praiseArabic = praise
                        )
                    )
                }
                FunctionResponsePart(
                    name = call.name,
                    response = buildJsonObject {
                        put("status", JsonPrimitive("noted"))
                    }
                )
            }

            else -> FunctionResponsePart(
                name = call.name,
                response = buildJsonObject {
                    put("status", JsonPrimitive("ignored"))
                }
            )
        }
    }

    private fun inferRuleCategory(ruleArabic: String): TajweedRuleCategory {
        return when {
            ruleArabic.contains("قلقلة") -> TajweedRuleCategory.QALQALAH
            ruleArabic.contains("غنة") -> TajweedRuleCategory.GHUNNAH
            ruleArabic.contains("مد") -> TajweedRuleCategory.MADD
            ruleArabic.contains("إدغام") || ruleArabic.contains("إخفاء") ||
                ruleArabic.contains("إظهار") || ruleArabic.contains("إقلاب") ||
                ruleArabic.contains("نون") || ruleArabic.contains("ميم") -> TajweedRuleCategory.NOON_MEEM
            ruleArabic.contains("تفخيم") || ruleArabic.contains("ترقيق") ||
                ruleArabic.contains("راء") -> TajweedRuleCategory.TAFKHIM_TARQIQ
            ruleArabic.contains("مخرج") || ruleArabic.contains("مخارج") ||
                ruleArabic.contains("صفة") -> TajweedRuleCategory.MAKHARIJ
            ruleArabic.contains("تشكيل") || ruleArabic.contains("حرك") ||
                ruleArabic.contains("فتح") || ruleArabic.contains("ضم") ||
                ruleArabic.contains("كسر") || ruleArabic.contains("سكون") ||
                ruleArabic.contains("شد") || ruleArabic.contains("تنوين") -> TajweedRuleCategory.HARAKAT
            ruleArabic.contains("لفظ") || ruleArabic.contains("كلمة") -> TajweedRuleCategory.WORD_ACCURACY
            else -> TajweedRuleCategory.OTHER
        }
    }

    suspend fun close() = withContext(NonCancellable + Dispatchers.IO) {
        val session = activeSession
        activeSession = null
        if (session != null) {
            try {
                session.stopAudioConversation()
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping audio conversation", e)
            }
            try {
                session.close()
            } catch (e: Exception) {
                Log.w(TAG, "Error closing LiveSession", e)
            }
        }
    }

    private fun Map<String, JsonElement>.getString(key: String): String =
        this[key]?.jsonPrimitive?.contentOrNull.orEmpty()

    private fun Map<String, JsonElement>.getInt(key: String, default: Int): Int =
        this[key]?.jsonPrimitive?.intOrNull ?: default

    private fun Map<String, JsonElement>.getBoolean(key: String, default: Boolean): Boolean =
        this[key]?.jsonPrimitive?.booleanOrNull ?: default
}
