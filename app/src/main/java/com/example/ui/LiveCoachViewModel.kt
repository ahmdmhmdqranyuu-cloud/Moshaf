package com.example.ui

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.GeminiLiveQuranCoach
import com.example.ai.LiveCoachCallbacks
import com.example.ai.LiveCoachConfig
import com.example.ai.LiveCorrectionClearedEvent
import com.example.ai.LiveErrorEvent
import com.example.ai.LiveInsightEvent
import com.example.ai.LiveRevealEvent
import com.example.audio.AudioPlaybackState
import com.example.audio.FastArabicSpeechRecognizer
import com.example.audio.QariAudioPlayer
import com.example.data.QuranRepository
import com.example.data.local.AppDatabase
import com.example.data.model.AyahInfo
import com.example.data.model.AyahRepeatMode
import com.example.data.model.CoachMode
import com.example.data.model.DimensionEvaluation
import com.example.data.model.FindingSeverity
import com.example.data.model.QariOption
import com.example.data.model.RecitationFinding
import com.example.data.model.RecitationReport
import com.example.data.model.SurahInfo
import com.example.data.model.TajweedRuleCategory
import com.example.data.preferences.PreferencesRepository
import com.example.data.remote.AlQuranApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "LiveCoachViewModel"

enum class LiveCoachStatus {
    PERMISSION_NEEDED,
    CONNECTING,
    LISTENING,
    SHEIKH_SPEAKING,
    ERROR_WAIT_REPEAT,
    CONNECTION_ERROR
}

enum class RecitationEngineMode(val arabicLabel: String) {
    LIVE_AI("معلم ذكي"),
    FAST_LOCAL("تسميع فوري")
}

data class RevealedAyah(
    val key: String, // "$surahNumber:$ayahNumber"
    val surahNumber: Int,
    val surahNameArabic: String = "",
    val ayahNumber: Int,
    val globalAyahNumber: Int = 0,
    val textArabic: String,
    val isComplete: Boolean = false,
    val faultyWord: String? = null,
    val justCorrected: Boolean = false
)

data class ActiveTajweedError(
    val ayahKey: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val globalAyahNumber: Int = 0,
    val correctAyahText: String = "",
    val faultyWord: String,
    val letterOrHarakah: String = "",
    val tajweedRuleArabic: String,
    val ruleCategory: TajweedRuleCategory = TajweedRuleCategory.OTHER,
    val severity: FindingSeverity = FindingSeverity.CONFIRMED_ERROR,
    val correctionCueArabic: String,
    val correctPronunciationGuide: String = ""
)

data class LiveCoachUiState(
    val status: LiveCoachStatus = LiveCoachStatus.CONNECTING,
    val engineMode: RecitationEngineMode = RecitationEngineMode.LIVE_AI,
    val revealedAyahs: List<RevealedAyah> = emptyList(), // Auto-detect mode list (blank on launch)
    val activeError: ActiveTajweedError? = null,
    val isSoundMuted: Boolean = false,
    val connectionErrorMessage: String? = null,
    val speechPulseCounter: Int = 0,
    val isUserSpeaking: Boolean = false,
    val isSheikhSpeaking: Boolean = false,
    val liveHeardText: String = "",
    val activeSurahNumber: Int? = null,
    val activeSurahNameArabic: String? = null,
    // Selected Surah Masked Page state
    val targetSurahNumber: Int? = null,
    val targetSurahNameArabic: String? = null,
    val targetStartAyah: Int = 1,
    val surahAyahs: List<AyahInfo> = emptyList(),
    val isLoadingSurahPage: Boolean = false,
    val surahLoadError: String? = null,
    val isPageHiddenMode: Boolean = true, // true = hidden/masked (reveal ayah-by-ayah), false = full visible listen mode
    val revealedAyahNumbers: Set<Int> = emptySet(),
    val hintedWordCounts: Map<Int, Int> = emptyMap(),
    val manuallyRevealedAyahs: Set<Int> = emptySet(),
    val isSurahCompleted: Boolean = false,
    // Preferences & Studio
    val selectedCoachMode: CoachMode = CoachMode.STRICT_TAJWEED,
    val selectedQari: QariOption = QariOption.HUSARY,
    val repeatMode: AyahRepeatMode = AyahRepeatMode.ONCE,
    val vibrationEnabled: Boolean = true,
    val quranFontSizeSp: Int = 30,
    val lastBookmarkSurah: Int = 0,
    val lastBookmarkAyah: Int = 1,
    val allSurahs: List<SurahInfo> = emptyList(),
    // Live Telemetry & Reports
    val findings: List<RecitationFinding> = emptyList(),
    val insights: List<LiveInsightEvent> = emptyList(),
    val latestInsightToast: String? = null,
    val cleanStreak: Int = 0,
    val bestStreak: Int = 0,
    val elapsedSeconds: Long = 0L,
    val audioPlayback: AudioPlaybackState = AudioPlaybackState(),
    val savedReports: List<RecitationReport> = emptyList(),
    val reportSavedRecently: Boolean = false,
    val userName: String = ""
) {
    val expectedNextAyahNumber: Int
        get() = surahAyahs.firstOrNull { it.numberInSurah !in revealedAyahNumbers }?.numberInSurah
            ?: surahAyahs.lastOrNull()?.numberInSurah
            ?: 1
}

class LiveCoachViewModel(
    private val appContext: Context,
    private val userName: String
) : ViewModel() {

    private val database = AppDatabase.getInstance(appContext)
    private val repository = QuranRepository(
        quranDao = database.quranDao(),
        reportDao = database.reportDao(),
        apiService = AlQuranApiService.create(),
        appContext = appContext
    )
    private val preferencesRepository = PreferencesRepository(appContext)
    private val qariAudioPlayer = QariAudioPlayer()
    private val liveCoach = GeminiLiveQuranCoach()
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val _uiState = MutableStateFlow(LiveCoachUiState(userName = userName))
    val uiState: StateFlow<LiveCoachUiState> = _uiState.asStateFlow()

    private var sessionJob: Job? = null
    private var timerJob: Job? = null
    private var userActivityJob: Job? = null
    private var heardCaptionClearJob: Job? = null
    private var sheikhActivityJob: Job? = null
    private var insightToastJob: Job? = null
    private var didMuteStream = false
    private val ayahKeysWithErrors = mutableSetOf<String>()
    private val transcriptLock = Any()
    private var rollingTranscriptBuffer: String = ""
    private val fastSpeechRecognizer = FastArabicSpeechRecognizer(
        context = appContext,
        onPartialOrFinalText = { text ->
            if (_uiState.value.engineMode == RecitationEngineMode.FAST_LOCAL) {
                callbacks.onUserSpeechActivity(text)
            }
        },
        onListeningStateChanged = { listening ->
            if (_uiState.value.engineMode == RecitationEngineMode.FAST_LOCAL && listening) {
                _uiState.update {
                    if (it.status == LiveCoachStatus.CONNECTING || it.status == LiveCoachStatus.CONNECTION_ERROR) {
                        it.copy(status = LiveCoachStatus.LISTENING, connectionErrorMessage = null)
                    } else it
                }
            }
        },
        onFatalUnavailable = { message ->
            if (_uiState.value.engineMode == RecitationEngineMode.FAST_LOCAL) {
                callbacks.onConnectionLost(message)
            }
        }
    )

    // Continuous playback tracking
    private var continuousQueueActive = false
    private var remainingRepeatsForCurrentAyah = 0

    companion object {
        fun factory(
            appContext: Context,
            userName: String
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                LiveCoachViewModel(
                    appContext = appContext.applicationContext,
                    userName = userName
                )
            }
        }
    }

    private val callbacks = object : LiveCoachCallbacks {
        override fun onConnected() {
            _uiState.update { current ->
                if (current.status == LiveCoachStatus.CONNECTING || current.status == LiveCoachStatus.CONNECTION_ERROR) {
                    current.copy(
                        status = if (current.activeError != null) LiveCoachStatus.ERROR_WAIT_REPEAT else LiveCoachStatus.LISTENING,
                        connectionErrorMessage = null
                    )
                } else current
            }
        }

        override fun onRevealProgress(event: LiveRevealEvent) {
            if (event.ayahComplete) {
                synchronized(transcriptLock) {
                    rollingTranscriptBuffer = ""
                }
            }
            val key = "${event.surahNumber}:${event.ayahNumber}"
            var shouldStartTimer = false
            var incrementCleanStreak = false

            _uiState.update { state ->
                val activeErr = state.activeError
                if (activeErr != null && activeErr.ayahKey != key) {
                    return@update state
                }

                if (state.revealedAyahs.isEmpty() && state.revealedAyahNumbers.isEmpty()) {
                    shouldStartTimer = true
                }

                val resolvedSurahName = event.surahNameArabic.ifBlank {
                    state.allSurahs.firstOrNull { it.number == event.surahNumber }?.nameArabic
                        ?.removePrefix("سُورَةُ ")?.removePrefix("سورة ")
                        .orEmpty()
                }

                val updated = state.revealedAyahs.toMutableList()
                val existingIndex = updated.indexOfFirst { it.key == key }
                val previous = updated.getOrNull(existingIndex)
                val wasAlreadyComplete = previous?.isComplete == true

                val verifiedFromPage = if (state.targetSurahNumber == event.surahNumber) {
                    state.surahAyahs.firstOrNull { it.numberInSurah == event.ayahNumber }
                } else null

                val newItem = RevealedAyah(
                    key = key,
                    surahNumber = event.surahNumber,
                    surahNameArabic = resolvedSurahName.ifBlank { previous?.surahNameArabic.orEmpty() },
                    ayahNumber = event.ayahNumber,
                    globalAyahNumber = verifiedFromPage?.globalNumber ?: previous?.globalAyahNumber ?: 0,
                    textArabic = if (event.ayahComplete && verifiedFromPage != null && activeErr == null) {
                        verifiedFromPage.textUthmani
                    } else event.revealedTextArabic,
                    isComplete = event.ayahComplete && activeErr == null,
                    faultyWord = if (activeErr?.ayahKey == key) activeErr.faultyWord else null,
                    justCorrected = previous?.justCorrected == true
                )
                if (existingIndex >= 0) {
                    updated[existingIndex] = newItem
                } else {
                    updated.add(newItem)
                }

                val updatedPageRevealed = if (state.targetSurahNumber == event.surahNumber && activeErr == null) {
                    state.revealedAyahNumbers + event.ayahNumber
                } else state.revealedAyahNumbers

                val nextStreak: Int
                val nextBest: Int
                if (event.ayahComplete && !wasAlreadyComplete && activeErr == null && !ayahKeysWithErrors.contains(key)) {
                    incrementCleanStreak = true
                    nextStreak = state.cleanStreak + 1
                    nextBest = maxOf(state.bestStreak, nextStreak)
                } else {
                    nextStreak = state.cleanStreak
                    nextBest = state.bestStreak
                }

                val surahDone = state.targetSurahNumber == event.surahNumber &&
                    state.surahAyahs.isNotEmpty() &&
                    updatedPageRevealed.size >= state.surahAyahs.size &&
                    activeErr == null

                state.copy(
                    revealedAyahs = updated,
                    revealedAyahNumbers = updatedPageRevealed,
                    isSurahCompleted = surahDone,
                    activeSurahNumber = event.surahNumber,
                    activeSurahNameArabic = resolvedSurahName.ifBlank { state.activeSurahNameArabic },
                    cleanStreak = nextStreak,
                    bestStreak = nextBest,
                    reportSavedRecently = false,
                    status = if (activeErr != null) LiveCoachStatus.ERROR_WAIT_REPEAT else LiveCoachStatus.LISTENING
                )
            }

            if (shouldStartTimer) startSessionTimer()
            if (event.ayahComplete) {
                viewModelScope.launch {
                    preferencesRepository.setLastBookmark(event.surahNumber, event.ayahNumber)
                }
            }
            if (event.ayahComplete || incrementCleanStreak) {
                verifyAyahWithUthmaniSource(event.surahNumber, event.ayahNumber)
            }
        }

        override fun onRecitationError(event: LiveErrorEvent) {
            val key = "${event.surahNumber}:${event.ayahNumber}"
            ayahKeysWithErrors.add(key)

            val finding = RecitationFinding(
                id = UUID.randomUUID().toString(),
                surahNumber = event.surahNumber,
                ayahNumber = event.ayahNumber,
                wordIndex = 0,
                wordUthmani = event.faultyWord,
                letterOrHarakah = event.letterOrHarakah,
                ruleCategory = event.ruleCategory,
                severity = event.severity,
                explanationArabic = event.correctionCueArabic,
                correctPronunciationGuide = event.correctPronunciationGuide,
                globalAyahNumber = 0
            )

            _uiState.update { state ->
                val verifiedFromPage = if (state.targetSurahNumber == event.surahNumber) {
                    state.surahAyahs.firstOrNull { it.numberInSurah == event.ayahNumber }
                } else null

                val updated = state.revealedAyahs.toMutableList()
                val existingIndex = updated.indexOfFirst { it.key == key }
                val previous = updated.getOrNull(existingIndex)
                val fullCorrectText = verifiedFromPage?.textUthmani
                    ?: if (event.revealedTextSoFar.isNotBlank()) event.revealedTextSoFar
                    else previous?.textArabic ?: event.faultyWord

                val item = RevealedAyah(
                    key = key,
                    surahNumber = event.surahNumber,
                    surahNameArabic = previous?.surahNameArabic.orEmpty(),
                    ayahNumber = event.ayahNumber,
                    globalAyahNumber = verifiedFromPage?.globalNumber ?: previous?.globalAyahNumber ?: 0,
                    textArabic = fullCorrectText,
                    isComplete = false,
                    faultyWord = event.faultyWord,
                    justCorrected = false
                )
                if (existingIndex >= 0) {
                    updated[existingIndex] = item
                } else {
                    updated.add(item)
                }

                // Reveal the faulty ayah on the masked page so the student sees the exact correct ayah
                val updatedPageRevealed = if (state.targetSurahNumber == event.surahNumber) {
                    state.revealedAyahNumbers + event.ayahNumber
                } else state.revealedAyahNumbers

                val isDuplicate = state.findings.any {
                    it.surahNumber == event.surahNumber &&
                        it.ayahNumber == event.ayahNumber &&
                        it.wordUthmani == event.faultyWord &&
                        it.ruleCategory == event.ruleCategory
                }

                state.copy(
                    status = LiveCoachStatus.ERROR_WAIT_REPEAT,
                    revealedAyahs = updated,
                    revealedAyahNumbers = updatedPageRevealed,
                    activeSurahNumber = event.surahNumber,
                    cleanStreak = if (event.severity == FindingSeverity.CONFIRMED_ERROR) 0 else state.cleanStreak,
                    findings = if (isDuplicate) state.findings else listOf(finding) + state.findings,
                    reportSavedRecently = false,
                    activeError = ActiveTajweedError(
                        ayahKey = key,
                        surahNumber = event.surahNumber,
                        ayahNumber = event.ayahNumber,
                        globalAyahNumber = verifiedFromPage?.globalNumber ?: previous?.globalAyahNumber ?: 0,
                        correctAyahText = verifiedFromPage?.textUthmani.orEmpty(),
                        faultyWord = event.faultyWord,
                        letterOrHarakah = event.letterOrHarakah,
                        tajweedRuleArabic = event.tajweedRuleArabic,
                        ruleCategory = event.ruleCategory,
                        severity = event.severity,
                        correctionCueArabic = event.correctionCueArabic,
                        correctPronunciationGuide = event.correctPronunciationGuide
                    )
                )
            }

            resolveGlobalAyahForErrorAndFinding(event.surahNumber, event.ayahNumber, finding.id)
            if (_uiState.value.vibrationEnabled) {
                vibrateGently()
            }
        }

        override fun onErrorCorrected(event: LiveCorrectionClearedEvent) {
            val key = "${event.surahNumber}:${event.ayahNumber}"
            _uiState.update { state ->
                val updated = state.revealedAyahs.map { item ->
                    if (item.key == key || item.faultyWord == event.correctedWord) {
                        item.copy(faultyWord = null, justCorrected = true)
                    } else item
                }
                val surahDone = state.targetSurahNumber == event.surahNumber &&
                    state.surahAyahs.isNotEmpty() &&
                    state.revealedAyahNumbers.size >= state.surahAyahs.size
                state.copy(
                    status = LiveCoachStatus.LISTENING,
                    revealedAyahs = updated,
                    isSurahCompleted = surahDone,
                    activeError = null
                )
            }
            showTransientInsight("أحسنت تصحيح «${event.correctedWord}»")
        }

        override fun onRecitationInsight(event: LiveInsightEvent) {
            _uiState.update { state ->
                state.copy(insights = listOf(event) + state.insights.take(19))
            }
            showTransientInsight(event.praiseArabic)
        }

        override fun onUserSpeechActivity(text: String) {
            val merged = synchronized(transcriptLock) {
                val updated = ArabicAyahMatcher.mergeTranscriptChunk(rollingTranscriptBuffer, text)
                rollingTranscriptBuffer = updated
                updated
            }
            val captionPreview = merged.trim().split(Regex("\\s+")).takeLast(7).joinToString(" ")

            _uiState.update {
                it.copy(
                    isUserSpeaking = true,
                    liveHeardText = captionPreview,
                    speechPulseCounter = it.speechPulseCounter + 1,
                    status = if (it.status == LiveCoachStatus.CONNECTING) LiveCoachStatus.LISTENING else it.status
                )
            }

            userActivityJob?.cancel()
            userActivityJob = viewModelScope.launch {
                delay(1_200L)
                _uiState.update { it.copy(isUserSpeaking = false) }
            }

            heardCaptionClearJob?.cancel()
            heardCaptionClearJob = viewModelScope.launch {
                delay(4_500L)
                synchronized(transcriptLock) {
                    rollingTranscriptBuffer = ""
                }
                _uiState.update { it.copy(liveHeardText = "") }
            }

            // Deterministic Arabic-normalized ayah matching alongside Gemini Live tool calls
            tryAdvanceFromTranscript(merged)
        }

        override fun onSheikhSpeechActivity(text: String) {
            _uiState.update {
                it.copy(
                    isSheikhSpeaking = true,
                    status = if (it.activeError != null) LiveCoachStatus.ERROR_WAIT_REPEAT else LiveCoachStatus.SHEIKH_SPEAKING,
                    speechPulseCounter = it.speechPulseCounter + 1
                )
            }
            sheikhActivityJob?.cancel()
            sheikhActivityJob = viewModelScope.launch {
                delay(1_600L)
                _uiState.update { state ->
                    state.copy(
                        isSheikhSpeaking = false,
                        status = when {
                            state.activeError != null -> LiveCoachStatus.ERROR_WAIT_REPEAT
                            state.status == LiveCoachStatus.SHEIKH_SPEAKING -> LiveCoachStatus.LISTENING
                            else -> state.status
                        }
                    )
                }
            }
        }

        override fun onGoAway() {
            reconnectKeepingCanvas()
        }

        override fun onConnectionLost(message: String) {
            _uiState.update {
                it.copy(
                    status = LiveCoachStatus.CONNECTION_ERROR,
                    connectionErrorMessage = message,
                    isUserSpeaking = false,
                    isSheikhSpeaking = false
                )
            }
        }
    }

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            repository.allSurahs.collect { surahs ->
                _uiState.update { it.copy(allSurahs = surahs) }
            }
        }
        viewModelScope.launch {
            repository.savedReports.collect { reports ->
                _uiState.update { it.copy(savedReports = reports) }
            }
        }
        viewModelScope.launch {
            preferencesRepository.userPreferences.collect { prefs ->
                _uiState.update {
                    it.copy(
                        selectedQari = prefs.selectedQari,
                        selectedCoachMode = prefs.selectedCoachMode,
                        vibrationEnabled = prefs.vibrationAlertEnabled,
                        quranFontSizeSp = prefs.quranFontSizeSp,
                        lastBookmarkSurah = prefs.lastBookmarkSurah,
                        lastBookmarkAyah = prefs.lastBookmarkAyah
                    )
                }
            }
        }
        viewModelScope.launch {
            qariAudioPlayer.state.collect { playback ->
                _uiState.update { it.copy(audioPlayback = playback) }
            }
        }
    }

    fun onPermissionMissing() {
        _uiState.update { it.copy(status = LiveCoachStatus.PERMISSION_NEEDED) }
    }

    fun startLiveSession() {
        if (sessionJob?.isActive == true &&
            (_uiState.value.status == LiveCoachStatus.LISTENING ||
                _uiState.value.status == LiveCoachStatus.CONNECTING ||
                _uiState.value.status == LiveCoachStatus.SHEIKH_SPEAKING ||
                _uiState.value.status == LiveCoachStatus.ERROR_WAIT_REPEAT)
        ) {
            return
        }
        connectSessionInternal()
    }

    fun selectEngineMode(mode: RecitationEngineMode) {
        if (_uiState.value.engineMode == mode) return
        sessionJob?.cancel()
        fastSpeechRecognizer.stop()
        synchronized(transcriptLock) { rollingTranscriptBuffer = "" }
        _uiState.update {
            it.copy(
                engineMode = mode,
                status = LiveCoachStatus.CONNECTING,
                connectionErrorMessage = null,
                liveHeardText = "",
                isUserSpeaking = false,
                isSheikhSpeaking = false
            )
        }
        sessionJob = viewModelScope.launch {
            liveCoach.close()
            openLiveSessionSuspend()
        }
    }

    fun retryConnection() {
        synchronized(transcriptLock) { rollingTranscriptBuffer = "" }
        reconnectKeepingCanvas()
    }

    fun resetSession() {
        sessionJob?.cancel()
        timerJob?.cancel()
        heardCaptionClearJob?.cancel()
        fastSpeechRecognizer.stop()
        synchronized(transcriptLock) { rollingTranscriptBuffer = "" }
        stopReferenceAudio()
        ayahKeysWithErrors.clear()
        _uiState.update {
            it.copy(
                status = LiveCoachStatus.CONNECTING,
                revealedAyahs = emptyList(),
                revealedAyahNumbers = emptySet(),
                hintedWordCounts = emptyMap(),
                manuallyRevealedAyahs = emptySet(),
                isSurahCompleted = false,
                activeError = null,
                connectionErrorMessage = null,
                isUserSpeaking = false,
                isSheikhSpeaking = false,
                liveHeardText = "",
                activeSurahNumber = if (it.targetSurahNumber != null) it.targetSurahNumber else null,
                activeSurahNameArabic = if (it.targetSurahNumber != null) it.targetSurahNameArabic else null,
                findings = emptyList(),
                insights = emptyList(),
                latestInsightToast = null,
                cleanStreak = 0,
                bestStreak = 0,
                elapsedSeconds = 0L,
                reportSavedRecently = false
            )
        }
        sessionJob = viewModelScope.launch {
            liveCoach.close()
            openLiveSessionSuspend()
        }
    }

    fun selectCoachMode(mode: CoachMode) {
        if (_uiState.value.selectedCoachMode == mode) return
        _uiState.update { it.copy(selectedCoachMode = mode) }
        viewModelScope.launch {
            preferencesRepository.setCoachMode(mode)
        }
        reconnectKeepingCanvas()
    }

    fun selectQari(qari: QariOption) {
        _uiState.update { it.copy(selectedQari = qari) }
        viewModelScope.launch {
            preferencesRepository.setSelectedQari(qari)
        }
    }

    fun cycleRepeatMode() {
        _uiState.update { it.copy(repeatMode = it.repeatMode.next()) }
    }

    fun adjustFontSize(deltaSp: Int) {
        val next = (_uiState.value.quranFontSizeSp + deltaSp).coerceIn(22, 42)
        _uiState.update { it.copy(quranFontSizeSp = next) }
        viewModelScope.launch {
            preferencesRepository.setQuranFontSizeSp(next)
        }
    }

    fun toggleVibration(enabled: Boolean) {
        _uiState.update { it.copy(vibrationEnabled = enabled) }
        viewModelScope.launch {
            preferencesRepository.setVibrationAlertEnabled(enabled)
        }
    }

    fun togglePageHiddenMode(hidden: Boolean) {
        _uiState.update { it.copy(isPageHiddenMode = hidden) }
        if (hidden) {
            stopReferenceAudio()
        }
    }

    fun selectTargetSurah(surah: SurahInfo?, startAyah: Int = 1) {
        stopReferenceAudio()
        ayahKeysWithErrors.clear()
        rollingTranscriptBuffer = ""

        if (surah == null) {
            _uiState.update {
                it.copy(
                    targetSurahNumber = null,
                    targetSurahNameArabic = null,
                    targetStartAyah = 1,
                    surahAyahs = emptyList(),
                    isLoadingSurahPage = false,
                    surahLoadError = null,
                    revealedAyahs = emptyList(),
                    revealedAyahNumbers = emptySet(),
                    hintedWordCounts = emptyMap(),
                    manuallyRevealedAyahs = emptySet(),
                    isSurahCompleted = false,
                    activeError = null,
                    liveHeardText = "",
                    activeSurahNumber = null,
                    activeSurahNameArabic = null
                )
            }
            reconnectKeepingCanvas()
            return
        }

        val cleanName = surah.nameArabic.removePrefix("سُورَةُ ").removePrefix("سورة ").trim()
        val preRevealed = if (startAyah > 1) (1 until startAyah).toSet() else emptySet()

        _uiState.update {
            it.copy(
                targetSurahNumber = surah.number,
                targetSurahNameArabic = cleanName,
                targetStartAyah = startAyah.coerceIn(1, surah.ayahCount),
                activeSurahNumber = surah.number,
                activeSurahNameArabic = cleanName,
                isLoadingSurahPage = true,
                surahLoadError = null,
                isPageHiddenMode = true, // Start hidden/masked as requested!
                revealedAyahs = emptyList(),
                revealedAyahNumbers = preRevealed,
                hintedWordCounts = emptyMap(),
                manuallyRevealedAyahs = emptySet(),
                isSurahCompleted = false,
                activeError = null,
                findings = emptyList(),
                cleanStreak = 0,
                bestStreak = 0,
                elapsedSeconds = 0L,
                reportSavedRecently = false
            )
        }

        viewModelScope.launch {
            preferencesRepository.setLastBookmark(surah.number, startAyah)
            repository.getAyahsForSurah(surah.number)
                .onSuccess { ayahs ->
                    _uiState.update { state ->
                        if (state.targetSurahNumber == surah.number) {
                            state.copy(
                                surahAyahs = ayahs,
                                isLoadingSurahPage = false,
                                surahLoadError = null
                            )
                        } else state
                    }
                }
                .onFailure {
                    _uiState.update { state ->
                        if (state.targetSurahNumber == surah.number) {
                            state.copy(
                                isLoadingSurahPage = false,
                                surahLoadError = "تعذر تحميل نص السورة. تأكد من الاتصال بالإنترنت."
                            )
                        } else state
                    }
                }
        }

        reconnectKeepingCanvas()
    }

    fun resumeLastBookmark() {
        val state = _uiState.value
        val surah = state.allSurahs.firstOrNull { it.number == state.lastBookmarkSurah } ?: return
        selectTargetSurah(surah, state.lastBookmarkAyah.coerceIn(1, surah.ayahCount))
    }

    fun goToNextSurah() {
        val state = _uiState.value
        val currentNum = state.targetSurahNumber ?: return
        val nextNum = if (currentNum >= 114) 1 else currentNum + 1
        val nextSurah = state.allSurahs.firstOrNull { it.number == nextNum } ?: return
        selectTargetSurah(nextSurah, 1)
    }

    /**
     * Talqeen Feature 1: Word-by-word soft hint on the next hidden ayah.
     */
    fun revealNextHintWord() {
        val state = _uiState.value
        val targetAyah = state.surahAyahs.firstOrNull { it.numberInSurah !in state.revealedAyahNumbers } ?: return
        val totalWords = targetAyah.words.size
        val currentCount = state.hintedWordCounts[targetAyah.numberInSurah] ?: 0
        if (currentCount + 1 >= totalWords) {
            revealCurrentAyahManually(targetAyah.numberInSurah)
        } else {
            val nextCount = currentCount + 1
            _uiState.update {
                it.copy(
                    hintedWordCounts = it.hintedWordCounts + (targetAyah.numberInSurah to nextCount)
                )
            }
            val hintedWord = targetAyah.words.getOrNull(currentCount).orEmpty()
            if (hintedWord.isNotBlank()) {
                showTransientInsight("تلميح: «$hintedWord»")
            }
        }
    }

    /**
     * Talqeen Feature 2: Reveal an individual hidden ayah manually (marked as assisted).
     */
    fun revealCurrentAyahManually(ayahNumber: Int = _uiState.value.expectedNextAyahNumber) {
        _uiState.update { state ->
            val updatedRevealed = state.revealedAyahNumbers + ayahNumber
            val done = state.surahAyahs.isNotEmpty() && updatedRevealed.size >= state.surahAyahs.size
            state.copy(
                revealedAyahNumbers = updatedRevealed,
                manuallyRevealedAyahs = state.manuallyRevealedAyahs + ayahNumber,
                isSurahCompleted = done
            )
        }
    }

    /**
     * Talqeen Feature 3: Play the Master Sheikh's audio for the next hidden ayah so the student can listen & repeat.
     */
    fun talqeenListenNextAyah() {
        val state = _uiState.value
        val nextAyah = state.surahAyahs.firstOrNull { it.numberInSurah !in state.revealedAyahNumbers }
            ?: state.surahAyahs.firstOrNull()
            ?: return
        playAyahWithRepeat(nextAyah.surahNumber, nextAyah.numberInSurah, nextAyah.globalNumber)
    }

    fun toggleContinuousSurahPlayback() {
        val state = _uiState.value
        if (state.audioPlayback.isContinuousMode && (state.audioPlayback.isPlaying || state.audioPlayback.isPreparing)) {
            stopReferenceAudio()
            return
        }
        val ayahs = state.surahAyahs
        if (ayahs.isEmpty()) return

        continuousQueueActive = true
        val startIndex = ayahs.indexOfFirst {
            it.globalNumber == state.audioPlayback.playingGlobalAyah
        }.takeIf { it >= 0 } ?: 0
        playContinuousAtIndex(startIndex)
    }

    private fun playContinuousAtIndex(index: Int) {
        if (!continuousQueueActive) return
        val state = _uiState.value
        val ayah = state.surahAyahs.getOrNull(index) ?: run {
            continuousQueueActive = false
            return
        }
        val repeats = state.repeatMode
        remainingRepeatsForCurrentAyah = if (repeats == AyahRepeatMode.INFINITE) Int.MAX_VALUE else repeats.count - 1
        playAyahInternal(
            globalAyahNumber = ayah.globalNumber,
            isContinuous = true,
            surahIndex = index
        )
    }

    fun playReferenceAyah(surahNumber: Int, ayahNumber: Int, knownGlobalNumber: Int = 0) {
        continuousQueueActive = false
        viewModelScope.launch {
            val globalNumber = if (knownGlobalNumber > 0) {
                knownGlobalNumber
            } else {
                repository.getAyahsForSurah(surahNumber).getOrNull()
                    ?.firstOrNull { it.numberInSurah == ayahNumber }
                    ?.globalNumber ?: 0
            }
            if (globalNumber <= 0) return@launch

            val currentPlayback = _uiState.value.audioPlayback
            if ((currentPlayback.isPlaying || currentPlayback.isPreparing) &&
                currentPlayback.playingGlobalAyah == globalNumber
            ) {
                stopReferenceAudio()
            } else {
                playAyahWithRepeat(surahNumber, ayahNumber, globalNumber)
            }
        }
    }

    private fun playAyahWithRepeat(surahNumber: Int, ayahNumber: Int, globalNumber: Int) {
        continuousQueueActive = false
        val repeats = _uiState.value.repeatMode
        remainingRepeatsForCurrentAyah = if (repeats == AyahRepeatMode.INFINITE) Int.MAX_VALUE else repeats.count - 1
        playAyahInternal(
            globalAyahNumber = globalNumber,
            isContinuous = false,
            surahIndex = -1
        )
    }

    private fun playAyahInternal(globalAyahNumber: Int, isContinuous: Boolean, surahIndex: Int) {
        val reciterId = _uiState.value.selectedQari.id
        qariAudioPlayer.playAyah(
            reciterId = reciterId,
            globalAyahNumber = globalAyahNumber,
            isContinuous = isContinuous,
            onCompleted = {
                if (remainingRepeatsForCurrentAyah > 0) {
                    if (remainingRepeatsForCurrentAyah != Int.MAX_VALUE) {
                        remainingRepeatsForCurrentAyah -= 1
                    }
                    playAyahInternal(globalAyahNumber, isContinuous, surahIndex)
                } else if (continuousQueueActive && surahIndex >= 0) {
                    playContinuousAtIndex(surahIndex + 1)
                }
            }
        )
    }

    fun stopReferenceAudio() {
        continuousQueueActive = false
        remainingRepeatsForCurrentAyah = 0
        qariAudioPlayer.stop()
    }

    fun toggleSoundMute() {
        val nextMuted = !_uiState.value.isSoundMuted
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    if (nextMuted) AudioManager.ADJUST_MUTE else AudioManager.ADJUST_UNMUTE,
                    0
                )
                didMuteStream = nextMuted
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to toggle audio stream mute", e)
        }
        if (nextMuted) stopReferenceAudio()
        _uiState.update { it.copy(isSoundMuted = nextMuted) }
    }

    fun buildCurrentQualitativeReport(): RecitationReport {
        val state = _uiState.value
        val firstAyah = state.revealedAyahs.firstOrNull()
        val lastAyah = state.revealedAyahs.lastOrNull()
        val surahNumber = state.targetSurahNumber ?: lastAyah?.surahNumber ?: state.activeSurahNumber ?: 1
        val surahName = state.activeSurahNameArabic
            ?: state.targetSurahNameArabic
            ?: state.allSurahs.firstOrNull { it.number == surahNumber }?.nameArabic
            ?: "الفاتحة"

        val trackedCategories = listOf(
            TajweedRuleCategory.HARAKAT,
            TajweedRuleCategory.QALQALAH,
            TajweedRuleCategory.GHUNNAH,
            TajweedRuleCategory.MADD,
            TajweedRuleCategory.NOON_MEEM,
            TajweedRuleCategory.TAFKHIM_TARQIQ,
            TajweedRuleCategory.MAKHARIJ
        )

        val revealedCount = maxOf(state.revealedAyahs.size, state.revealedAyahNumbers.size)
        val dimensions = trackedCategories.map { category ->
            val matching = state.findings.filter { it.ruleCategory == category }
            val confirmed = matching.count { it.severity == FindingSeverity.CONFIRMED_ERROR }
            val uncertain = matching.count { it.severity == FindingSeverity.NEEDS_SHEIKH }
            val statusLabel = when {
                confirmed > 0 -> "يحتاج تركيزاً"
                uncertain > 0 -> "يحتاج مراجعة شيخ"
                revealedCount > 0 -> "متقن"
                else -> "لم يُرصد موضع"
            }
            val notes = when {
                confirmed > 0 -> "رُصد $confirmed موضع يحتاج إعادة وضبط."
                uncertain > 0 -> "رُصد $uncertain موضع لطيف يُنصح بعرضه على شيخ."
                revealedCount > 0 -> "لم تُرصد ملاحظات في الآيات المتلوة."
                else -> "ابدأ التلاوة لتقييم هذا الحكم."
            }
            DimensionEvaluation(
                category = category,
                statusLabel = statusLabel,
                notesArabic = notes,
                confirmedIssuesCount = confirmed,
                uncertainIssuesCount = uncertain
            )
        }

        val allWords = state.revealedAyahs.flatMap {
            it.textArabic.trim().split(Regex("\\s+")).filter { w -> w.isNotBlank() }
        }
        val confirmedTotal = state.findings.count { it.severity == FindingSeverity.CONFIRMED_ERROR }
        val uncertainTotal = state.findings.count { it.severity == FindingSeverity.NEEDS_SHEIKH }
        val summary = when {
            revealedCount == 0 -> "لم تبدأ التلاوة بعد."
            confirmedTotal == 0 && uncertainTotal == 0 ->
                "تلاوة متزنة ومتقنة بإذن الله في $revealedCount آية دون ملاحظات تجويدية مؤكدة."
            confirmedTotal == 0 ->
                "أداء جيد مع $uncertainTotal مواضع دقيقة يُستحسن مراجعتها مع شيخ متخصص."
            else ->
                "تم رصد $confirmedTotal ملاحظات مؤكدة و$uncertainTotal للمراجعة. واصل التلقين والاستماع للمشايخ."
        }

        return RecitationReport(
            timestampMillis = System.currentTimeMillis(),
            surahNumber = surahNumber,
            surahNameArabic = surahName,
            startAyah = firstAyah?.ayahNumber ?: state.revealedAyahNumbers.minOrNull() ?: 1,
            endAyah = lastAyah?.ayahNumber ?: state.revealedAyahNumbers.maxOrNull() ?: 1,
            correctWords = allWords,
            findings = state.findings,
            dimensions = dimensions,
            generalFeedbackArabic = summary
        )
    }

    fun saveCurrentReport() {
        val state = _uiState.value
        if (state.revealedAyahs.isEmpty() && state.revealedAyahNumbers.isEmpty() && state.findings.isEmpty()) return
        val report = buildCurrentQualitativeReport()
        viewModelScope.launch {
            repository.saveReport(report)
            _uiState.update { it.copy(reportSavedRecently = true) }
        }
    }

    fun deleteSavedReport(reportId: Long) {
        viewModelScope.launch {
            repository.deleteReport(reportId)
        }
    }

    private fun startSessionTimer() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
            }
        }
    }

    private fun showTransientInsight(message: String) {
        _uiState.update { it.copy(latestInsightToast = message) }
        insightToastJob?.cancel()
        insightToastJob = viewModelScope.launch {
            delay(3_200L)
            _uiState.update {
                if (it.latestInsightToast == message) it.copy(latestInsightToast = null) else it
            }
        }
    }

    private fun reconnectKeepingCanvas() {
        sessionJob?.cancel()
        sessionJob = viewModelScope.launch {
            liveCoach.close()
            openLiveSessionSuspend()
        }
    }

    private fun connectSessionInternal() {
        sessionJob?.cancel()
        sessionJob = viewModelScope.launch {
            openLiveSessionSuspend()
        }
    }

    private fun tryAdvanceFromTranscript(bufferText: String) {
        val state = _uiState.value
        if (state.activeError != null) return

        // Mode A: User selected a specific Surah page (masked or listen)
        val targetSurah = state.targetSurahNumber
        if (targetSurah != null && state.surahAyahs.isNotEmpty() && !state.isSurahCompleted) {
            val expectedAyah = state.surahAyahs.firstOrNull { it.numberInSurah !in state.revealedAyahNumbers }
                ?: return
            val match = ArabicAyahMatcher.matchAyah(bufferText, expectedAyah) ?: return
            val leftover = ArabicAyahMatcher.dropLeadingWords(bufferText, match.consumedWords)
            callbacks.onRevealProgress(
                LiveRevealEvent(
                    surahNumber = expectedAyah.surahNumber,
                    surahNameArabic = state.targetSurahNameArabic.orEmpty(),
                    ayahNumber = expectedAyah.numberInSurah,
                    revealedTextArabic = expectedAyah.textUthmani,
                    ayahComplete = true
                )
            )
            synchronized(transcriptLock) {
                rollingTranscriptBuffer = leftover
            }
            return
        }

        // Mode B: Free auto-detect mode (bundled Surahs 1, 112, 113, 114)
        if (targetSurah == null) {
            val lastInActive = state.revealedAyahs
                .filter { it.surahNumber == state.activeSurahNumber && it.isComplete }
                .maxOfOrNull { it.ayahNumber }
            val hit = ArabicAyahMatcher.matchBundledForAutoDetect(
                spokenRaw = bufferText,
                activeSurahNumber = state.activeSurahNumber,
                lastRevealedAyahInActive = lastInActive
            ) ?: return
            val (surahName, match) = hit
            val leftover = ArabicAyahMatcher.dropLeadingWords(bufferText, match.consumedWords)
            callbacks.onRevealProgress(
                LiveRevealEvent(
                    surahNumber = match.ayah.surahNumber,
                    surahNameArabic = surahName,
                    ayahNumber = match.ayah.numberInSurah,
                    revealedTextArabic = match.ayah.textUthmani,
                    ayahComplete = true
                )
            )
            synchronized(transcriptLock) {
                rollingTranscriptBuffer = leftover
            }
        }
    }

    private suspend fun openLiveSessionSuspend() {
        _uiState.update {
            it.copy(
                status = LiveCoachStatus.CONNECTING,
                connectionErrorMessage = null
            )
        }
        val state = _uiState.value
        if (state.engineMode == RecitationEngineMode.FAST_LOCAL) {
            liveCoach.close()
            fastSpeechRecognizer.start()
            return
        }
        fastSpeechRecognizer.stop()
        val config = LiveCoachConfig(
            userName = state.userName,
            mode = state.selectedCoachMode,
            targetSurahNumber = state.targetSurahNumber,
            targetSurahNameArabic = state.targetSurahNameArabic,
            targetStartAyah = state.targetStartAyah
        )
        val result = liveCoach.connectAndStart(config, callbacks)
        result.onSuccess {
            _uiState.update { current ->
                if (current.status == LiveCoachStatus.CONNECTING) {
                    current.copy(status = LiveCoachStatus.LISTENING)
                } else current
            }
        }
    }

    private fun verifyAyahWithUthmaniSource(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            val ayahs = repository.getAyahsForSurah(surahNumber).getOrNull() ?: return@launch
            val verified = ayahs.firstOrNull { it.numberInSurah == ayahNumber } ?: return@launch
            val key = "$surahNumber:$ayahNumber"
            _uiState.update { state ->
                val updated = state.revealedAyahs.map { item ->
                    if (item.key == key) {
                        if (item.isComplete && item.faultyWord == null) {
                            item.copy(
                                textArabic = verified.textUthmani,
                                globalAyahNumber = verified.globalNumber
                            )
                        } else {
                            item.copy(globalAyahNumber = verified.globalNumber)
                        }
                    } else item
                }
                state.copy(revealedAyahs = updated)
            }
        }
    }

    private fun resolveGlobalAyahForErrorAndFinding(
        surahNumber: Int,
        ayahNumber: Int,
        findingId: String
    ) {
        viewModelScope.launch {
            val ayahs = repository.getAyahsForSurah(surahNumber).getOrNull() ?: return@launch
            val verified = ayahs.firstOrNull { it.numberInSurah == ayahNumber } ?: return@launch
            val key = "$surahNumber:$ayahNumber"
            _uiState.update { state ->
                val updatedError = state.activeError?.let { err ->
                    if (err.ayahKey == key) {
                        err.copy(
                            globalAyahNumber = verified.globalNumber,
                            correctAyahText = verified.textUthmani
                        )
                    } else err
                }
                val updatedFindings = state.findings.map { f ->
                    if (f.id == findingId) f.copy(globalAyahNumber = verified.globalNumber) else f
                }
                val updatedRevealed = state.revealedAyahs.map { item ->
                    if (item.key == key) {
                        item.copy(
                            globalAyahNumber = verified.globalNumber,
                            textArabic = verified.textUthmani
                        )
                    } else item
                }
                state.copy(
                    activeError = updatedError,
                    findings = updatedFindings,
                    revealedAyahs = updatedRevealed
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrateGently() {
        if (_uiState.value.isSoundMuted) return
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(VibrationEffect.createOneShot(90L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    it.vibrate(90L)
                }
            }
        } catch (_: Exception) {
        }
    }

    override fun onCleared() {
        super.onCleared()
        sessionJob?.cancel()
        timerJob?.cancel()
        userActivityJob?.cancel()
        heardCaptionClearJob?.cancel()
        sheikhActivityJob?.cancel()
        insightToastJob?.cancel()
        fastSpeechRecognizer.stop()
        stopReferenceAudio()
        CoroutineScope(Dispatchers.IO).launch {
            liveCoach.close()
        }
        if (didMuteStream && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0)
            } catch (_: Exception) {
            }
        }
    }
}
