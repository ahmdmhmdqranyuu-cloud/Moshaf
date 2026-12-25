package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.TajweedAiEngine
import com.example.audio.AudioChunkRecorder
import com.example.audio.AudioPlaybackState
import com.example.audio.QariAudioPlayer
import com.example.audio.RecitationAlertFeedback
import com.example.data.QuranRepository
import com.example.data.local.AppDatabase
import com.example.data.model.AppTab
import com.example.data.model.AyahInfo
import com.example.data.model.DimensionEvaluation
import com.example.data.model.FindingSeverity
import com.example.data.model.QariOption
import com.example.data.model.RecitationFinding
import com.example.data.model.RecitationReport
import com.example.data.model.SurahInfo
import com.example.data.model.TajweedRuleCategory
import com.example.data.model.TutorSessionState
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.data.remote.AlQuranApiService
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val selectedTab: AppTab = AppTab.RECITE,
    val surahs: List<SurahInfo> = emptyList(),
    val currentSurah: SurahInfo? = null,
    val ayahs: List<AyahInfo> = emptyList(),
    val isLoadingSurah: Boolean = false,
    val surahError: String? = null,
    val currentAyahIndex: Int = 0,
    val currentWordIndex: Int = 0,
    val wordErrorPositions: Set<Pair<Int, Int>> = emptySet(),
    val wordUncertainPositions: Set<Pair<Int, Int>> = emptySet(),
    val wordCorrectPositions: Set<Pair<Int, Int>> = emptySet(),
    val sessionState: TutorSessionState = TutorSessionState.IDLE,
    val autoDetectEnabled: Boolean = true,
    val activeFinding: RecitationFinding? = null,
    val retryTargetWord: String? = null,
    val lastStatusMessage: String = "جاهز للاستماع إلى تلاوتك",
    val aiErrorMessage: String? = null,
    val sessionCorrectWords: List<String> = emptyList(),
    val sessionFindings: List<RecitationFinding> = emptyList(),
    val sessionStartAyah: Int = 1,
    val latestReport: RecitationReport? = null,
    val savedReports: List<RecitationReport> = emptyList(),
    val userPreferences: UserPreferences = UserPreferences(),
    val amplitude: Float = 0f,
    val audioState: AudioPlaybackState = AudioPlaybackState(),
    val toastMessage: String? = null
) {
    val currentAyah: AyahInfo? get() = ayahs.getOrNull(currentAyahIndex)
    val nextAyah: AyahInfo? get() = ayahs.getOrNull(currentAyahIndex + 1)
}

class SmartSheikhViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = QuranRepository(
        quranDao = database.quranDao(),
        reportDao = database.reportDao(),
        apiService = AlQuranApiService.create(),
        appContext = application
    )
    private val preferencesRepo = PreferencesRepository(application)
    private val aiEngine = TajweedAiEngine()
    private val recorder = AudioChunkRecorder()
    private val audioPlayer = QariAudioPlayer()
    private val alertFeedback = RecitationAlertFeedback(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var recordingJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            selectSurah(1, startAyah = 1, switchToRecite = false)
            repository.refreshSurahListFromRemote()
        }
        viewModelScope.launch {
            repository.allSurahs.collect { list ->
                _uiState.update { state ->
                    val current = state.currentSurah ?: list.firstOrNull()
                    state.copy(surahs = list, currentSurah = current)
                }
            }
        }
        viewModelScope.launch {
            repository.savedReports.collect { reports ->
                _uiState.update { it.copy(savedReports = reports) }
            }
        }
        viewModelScope.launch {
            preferencesRepo.userPreferences.collect { prefs ->
                _uiState.update { it.copy(userPreferences = prefs) }
            }
        }
        viewModelScope.launch {
            recorder.amplitude.collect { amp ->
                _uiState.update { it.copy(amplitude = amp) }
            }
        }
        viewModelScope.launch {
            audioPlayer.state.collect { playback ->
                _uiState.update { it.copy(audioState = playback) }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectSurah(surahNumber: Int, startAyah: Int = 1, switchToRecite: Boolean = true) {
        viewModelScope.launch {
            audioPlayer.stop()
            _uiState.update {
                it.copy(
                    isLoadingSurah = true,
                    surahError = null,
                    selectedTab = if (switchToRecite) AppTab.RECITE else it.selectedTab
                )
            }
            val surahInfo = repository.getSurahInfo(surahNumber)
            val ayahsResult = repository.getAyahsForSurah(surahNumber)
            ayahsResult.fold(
                onSuccess = { list ->
                    val targetIdx = (startAyah - 1).coerceIn(0, (list.size - 1).coerceAtLeast(0))
                    _uiState.update {
                        it.copy(
                            currentSurah = surahInfo ?: it.currentSurah,
                            ayahs = list,
                            currentAyahIndex = targetIdx,
                            currentWordIndex = 0,
                            sessionStartAyah = targetIdx + 1,
                            isLoadingSurah = false,
                            surahError = null,
                            activeFinding = null,
                            retryTargetWord = null,
                            wordErrorPositions = emptySet(),
                            wordUncertainPositions = emptySet(),
                            wordCorrectPositions = emptySet()
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingSurah = false,
                            surahError = "تعذر تحميل النص العثماني للسورة. يرجى التأكد من الاتصال بالإنترنت والمحاولة مرة أخرى. (${err.localizedMessage ?: ""})"
                        )
                    }
                }
            )
        }
    }

    fun navigateToPreviousAyah() {
        _uiState.update { state ->
            if (state.currentAyahIndex > 0) {
                state.copy(
                    currentAyahIndex = state.currentAyahIndex - 1,
                    currentWordIndex = 0,
                    activeFinding = null,
                    retryTargetWord = null
                )
            } else state
        }
    }

    fun navigateToNextAyah() {
        _uiState.update { state ->
            if (state.currentAyahIndex < state.ayahs.lastIndex) {
                state.copy(
                    currentAyahIndex = state.currentAyahIndex + 1,
                    currentWordIndex = 0,
                    activeFinding = null,
                    retryTargetWord = null
                )
            } else state
        }
    }

    fun toggleAutoDetect(enabled: Boolean) {
        _uiState.update { it.copy(autoDetectEnabled = enabled) }
    }

    fun startRecitation() {
        val state = _uiState.value
        if (state.sessionState == TutorSessionState.LISTENING) return
        if (state.sessionState == TutorSessionState.PAUSED) {
            resumeRecitation()
            return
        }

        audioPlayer.stop()
        _uiState.update {
            it.copy(
                sessionState = TutorSessionState.LISTENING,
                aiErrorMessage = null,
                activeFinding = null,
                retryTargetWord = null,
                sessionStartAyah = it.currentAyah?.numberInSurah ?: 1,
                sessionCorrectWords = emptyList(),
                sessionFindings = emptyList(),
                wordErrorPositions = emptySet(),
                wordUncertainPositions = emptySet(),
                wordCorrectPositions = emptySet(),
                lastStatusMessage = "جاري الاستماع إلى التلاوة…"
            )
        }
        launchRecordingLoop()
    }

    fun pauseRecitation() {
        recorder.setPaused(true)
        _uiState.update {
            it.copy(
                sessionState = TutorSessionState.PAUSED,
                lastStatusMessage = "تم الإيقاف المؤقت"
            )
        }
    }

    fun resumeRecitation() {
        audioPlayer.stop()
        recorder.setPaused(false)
        _uiState.update {
            it.copy(
                sessionState = TutorSessionState.LISTENING,
                activeFinding = null,
                lastStatusMessage = "جاري الاستماع إلى التلاوة…"
            )
        }
        if (recordingJob?.isActive != true) {
            launchRecordingLoop()
        }
    }

    fun triggerManualChunkFlush() {
        if (_uiState.value.sessionState == TutorSessionState.LISTENING) {
            recorder.requestFlush()
        }
    }

    fun retrySpecificWord(wordUthmani: String) {
        audioPlayer.stop()
        _uiState.update {
            it.copy(
                activeFinding = null,
                retryTargetWord = wordUthmani,
                aiErrorMessage = null,
                lastStatusMessage = "أعد قراءة كلمة: $wordUthmani"
            )
        }
        if (recordingJob?.isActive == true) {
            recorder.setPaused(false)
            _uiState.update { it.copy(sessionState = TutorSessionState.LISTENING) }
        } else {
            _uiState.update { it.copy(sessionState = TutorSessionState.LISTENING) }
            launchRecordingLoop()
        }
    }

    fun dismissActiveAlert() {
        _uiState.update {
            it.copy(
                activeFinding = null,
                retryTargetWord = null,
                lastStatusMessage = if (it.sessionState == TutorSessionState.LISTENING) {
                    "جاري الاستماع إلى التلاوة…"
                } else "جاهز للاستماع إلى تلاوتك"
            )
        }
    }

    fun stopSessionAndGenerateReport() {
        recorder.requestStop()
        recordingJob?.cancel()
        recordingJob = null
        audioPlayer.stop()

        val state = _uiState.value
        val surah = state.currentSurah
        val report = if (surah != null) {
            buildRecitationReport(
                surah = surah,
                startAyah = state.sessionStartAyah,
                endAyah = state.currentAyah?.numberInSurah ?: state.sessionStartAyah,
                correctWords = state.sessionCorrectWords,
                findings = state.sessionFindings
            )
        } else null

        _uiState.update {
            it.copy(
                sessionState = TutorSessionState.IDLE,
                activeFinding = null,
                retryTargetWord = null,
                latestReport = report,
                selectedTab = if (report != null) AppTab.REPORT else AppTab.RECITE,
                lastStatusMessage = "جاهز للاستماع إلى تلاوتك"
            )
        }

        if (report != null && state.userPreferences.consentSaveReportsLocally &&
            (report.correctWords.isNotEmpty() || report.findings.isNotEmpty())
        ) {
            viewModelScope.launch {
                repository.saveReport(report)
                showToast("تم حفظ التقرير في سجل جهازك")
            }
        }
    }

    private fun launchRecordingLoop() {
        recordingJob?.cancel()
        recordingJob = viewModelScope.launch {
            recorder.recordLoop(
                onChunkReady = { wavBytes ->
                    analyzeAudioChunk(wavBytes)
                },
                onError = { message ->
                    _uiState.update {
                        it.copy(
                            sessionState = TutorSessionState.IDLE,
                            aiErrorMessage = message,
                            lastStatusMessage = message
                        )
                    }
                }
            )
        }
    }

    private suspend fun analyzeAudioChunk(wavBytes: ByteArray) {
        val snapshot = _uiState.value
        val surah = snapshot.currentSurah ?: return
        val wasListening = snapshot.sessionState == TutorSessionState.LISTENING
        if (!wasListening) return

        _uiState.update {
            it.copy(
                sessionState = TutorSessionState.ANALYZING,
                lastStatusMessage = "جاري تدقيق مخارج الحروف وأحكام التجويد…"
            )
        }

        val result = aiEngine.analyzeRecitationChunk(
            wavBytes = wavBytes,
            surahNumber = surah.number,
            surahNameArabic = surah.nameArabic,
            currentAyahIndex = snapshot.currentAyahIndex,
            contextAyahs = snapshot.ayahs,
            autoDetectPosition = snapshot.autoDetectEnabled && snapshot.retryTargetWord == null,
            retryTargetWord = snapshot.retryTargetWord
        )

        result.fold(
            onSuccess = { analysis ->
                handleAnalysisSuccess(analysis, snapshot.retryTargetWord != null)
            },
            onFailure = { err ->
                _uiState.update {
                    it.copy(
                        sessionState = if (recordingJob?.isActive == true) TutorSessionState.PAUSED else TutorSessionState.IDLE,
                        aiErrorMessage = err.localizedMessage ?: "تعذر تحليل المقطع الصوتي.",
                        lastStatusMessage = "تعذر إكمال التحليل"
                    )
                }
                recorder.setPaused(true)
            }
        )
    }

    private suspend fun handleAnalysisSuccess(
        analysis: com.example.ai.ChunkAnalysisResult,
        wasRetryMode: Boolean
    ) {
        val currentState = _uiState.value
        val currentSurahNum = currentState.currentSurah?.number ?: 1

        // If auto-detect recognized a different Surah (1..114), fetch its authentic Uthmani text!
        if (!wasRetryMode && analysis.speechHeard &&
            currentState.autoDetectEnabled &&
            analysis.detectedSurahNumber != currentSurahNum
        ) {
            val loaded = repository.getAyahsForSurah(analysis.detectedSurahNumber).getOrNull()
            val newSurahInfo = repository.getSurahInfo(analysis.detectedSurahNumber)
            if (!loaded.isNullOrEmpty() && newSurahInfo != null) {
                val targetIdx = (analysis.detectedAyahNumber - 1).coerceIn(0, loaded.lastIndex)
                _uiState.update {
                    it.copy(
                        currentSurah = newSurahInfo,
                        ayahs = loaded,
                        currentAyahIndex = targetIdx,
                        currentWordIndex = analysis.currentWordIndex.coerceIn(
                            0,
                            (loaded[targetIdx].words.lastIndex).coerceAtLeast(0)
                        ),
                        sessionStartAyah = targetIdx + 1
                    )
                }
            }
        }

        _uiState.update { state ->
            val ayahCount = state.ayahs.size
            val nextAyahIndex = when {
                wasRetryMode -> state.currentAyahIndex
                analysis.confirmedAdvanceToNextAyah && state.currentAyahIndex < ayahCount - 1 ->
                    state.currentAyahIndex + 1
                analysis.speechHeard && state.autoDetectEnabled &&
                    analysis.detectedAyahNumber in 1..ayahCount ->
                    analysis.detectedAyahNumber - 1
                else -> state.currentAyahIndex
            }

            val targetAyah = state.ayahs.getOrNull(nextAyahIndex)
            val maxWordIdx = (targetAyah?.words?.lastIndex ?: 0).coerceAtLeast(0)
            val nextWordIdx = if (wasRetryMode) {
                state.currentWordIndex
            } else {
                analysis.currentWordIndex.coerceIn(0, maxWordIdx)
            }

            val newErrors = state.wordErrorPositions.toMutableSet()
            val newUncertain = state.wordUncertainPositions.toMutableSet()
            val newCorrect = state.wordCorrectPositions.toMutableSet()

            analysis.findings.forEach { f ->
                val pos = f.ayahNumber to f.wordIndex
                if (f.severity == FindingSeverity.CONFIRMED_ERROR) {
                    newErrors.add(pos)
                } else {
                    newUncertain.add(pos)
                }
            }

            if (analysis.findings.isEmpty() && analysis.speechHeard && targetAyah != null) {
                if (wasRetryMode) {
                    newErrors.remove(targetAyah.numberInSurah to state.currentWordIndex)
                    newUncertain.remove(targetAyah.numberInSurah to state.currentWordIndex)
                }
                newCorrect.add(targetAyah.numberInSurah to nextWordIdx)
            }

            val topFinding = analysis.findings.firstOrNull()
            val updatedStatus = when {
                !analysis.speechHeard -> "لم يُسمع صوت واضح، جاري الاستماع…"
                topFinding != null && topFinding.severity == FindingSeverity.CONFIRMED_ERROR ->
                    "تم رصد موضع يحتاج تصحيحاً"
                topFinding != null && topFinding.severity == FindingSeverity.NEEDS_SHEIKH ->
                    "هذا الموضع يحتاج إلى مراجعة شيخ متخصص"
                wasRetryMode -> "أحسنت! نطق صحيح، تابع التلاوة"
                analysis.overallNoteArabic.isNotBlank() -> analysis.overallNoteArabic
                else -> "تلاوة متقنة، أحسنت"
            }

            if (topFinding != null) {
                recorder.setPaused(true)
            }

            state.copy(
                sessionState = if (topFinding != null) TutorSessionState.PAUSED else TutorSessionState.LISTENING,
                currentAyahIndex = nextAyahIndex,
                currentWordIndex = nextWordIdx,
                activeFinding = topFinding,
                retryTargetWord = if (topFinding == null) null else state.retryTargetWord,
                wordErrorPositions = newErrors,
                wordUncertainPositions = newUncertain,
                wordCorrectPositions = newCorrect,
                sessionCorrectWords = (state.sessionCorrectWords + analysis.correctWords).distinct(),
                sessionFindings = if (wasRetryMode && topFinding == null) {
                    state.sessionFindings
                } else {
                    state.sessionFindings + analysis.findings
                },
                aiErrorMessage = null,
                lastStatusMessage = updatedStatus
            )
        }

        if (analysis.findings.isNotEmpty()) {
            val prefs = _uiState.value.userPreferences
            alertFeedback.triggerGentleAlert(
                soundEnabled = prefs.soundAlertEnabled,
                vibrationEnabled = prefs.vibrationAlertEnabled
            )
        }
    }

    fun playQariAyah(globalAyahNumber: Int) {
        val currentPlayback = _uiState.value.audioState
        if (currentPlayback.isPlaying && currentPlayback.playingGlobalAyah == globalAyahNumber) {
            audioPlayer.stop()
        } else {
            // Pause mic while playing Qari audio so microphone doesn't record the speaker
            if (_uiState.value.sessionState == TutorSessionState.LISTENING) {
                pauseRecitation()
            }
            audioPlayer.playAyah(
                reciterId = _uiState.value.userPreferences.selectedQari.id,
                globalAyahNumber = globalAyahNumber
            )
        }
    }

    fun stopQariAudio() {
        audioPlayer.stop()
    }

    fun clearAiError() {
        _uiState.update { it.copy(aiErrorMessage = null) }
    }

    fun clearAudioError() {
        audioPlayer.clearError()
    }

    fun saveLatestReportLocally() {
        val report = _uiState.value.latestReport ?: return
        viewModelScope.launch {
            repository.saveReport(report)
            showToast("تم حفظ التقرير في سجل جهازك")
        }
    }

    fun openSavedReport(report: RecitationReport) {
        _uiState.update {
            it.copy(
                latestReport = report,
                selectedTab = AppTab.REPORT
            )
        }
    }

    fun deleteSavedReport(id: Long) {
        viewModelScope.launch {
            repository.deleteReport(id)
        }
    }

    fun clearSavedHistory() {
        viewModelScope.launch {
            repository.clearAllReports()
            showToast("تم مسح السجل المحلي")
        }
    }

    fun setSelectedQari(qari: QariOption) {
        viewModelScope.launch { preferencesRepo.setSelectedQari(qari) }
    }

    fun setSoundAlert(enabled: Boolean) {
        viewModelScope.launch { preferencesRepo.setSoundAlertEnabled(enabled) }
    }

    fun setVibrationAlert(enabled: Boolean) {
        viewModelScope.launch { preferencesRepo.setVibrationAlertEnabled(enabled) }
    }

    fun setConsentSaveReports(enabled: Boolean) {
        viewModelScope.launch { preferencesRepo.setConsentSaveReports(enabled) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun buildRecitationReport(
        surah: SurahInfo,
        startAyah: Int,
        endAyah: Int,
        correctWords: List<String>,
        findings: List<RecitationFinding>
    ): RecitationReport {
        val trackedCategories = listOf(
            TajweedRuleCategory.HARAKAT,
            TajweedRuleCategory.QALQALAH,
            TajweedRuleCategory.GHUNNAH,
            TajweedRuleCategory.MADD,
            TajweedRuleCategory.NOON_MEEM,
            TajweedRuleCategory.TAFKHIM_TARQIQ,
            TajweedRuleCategory.MAKHARIJ
        )

        val dimensions = trackedCategories.map { category ->
            val catFindings = findings.filter { it.ruleCategory == category }
            val confirmed = catFindings.count { it.severity == FindingSeverity.CONFIRMED_ERROR }
            val uncertain = catFindings.count { it.severity == FindingSeverity.NEEDS_SHEIKH }
            val (statusLabel, notes) = when {
                confirmed > 0 -> "يحتاج تدريباً وتركيزاً" to
                    "تم رصد $confirmed ملاحظة مؤكدة في ${category.arabicTitle}. يُنصح بإعادة سماع القارئ المتقن وتكرار الموضع."
                uncertain > 0 -> "يحتاج مراجعة شيخ" to
                    "هذا الموضع يحتاج إلى مراجعة شيخ متخصص للتثبت الدقيق من الأداء الصوتي."
                correctWords.isNotEmpty() -> "لم تُرصد ملاحظات" to
                    "لم يرصد النظام أخطاءً واضحة في هذا الجانب خلال المقاطع المحللة."
                else -> "لم تُفحص مقاطع كافية" to
                    "ابدأ التلاوة بصوت واضح لتفعيل التدقيق في ${category.arabicTitle}."
            }
            DimensionEvaluation(
                category = category,
                statusLabel = statusLabel,
                notesArabic = notes,
                confirmedIssuesCount = confirmed,
                uncertainIssuesCount = uncertain
            )
        }

        val confirmedTotal = findings.count { it.severity == FindingSeverity.CONFIRMED_ERROR }
        val uncertainTotal = findings.count { it.severity == FindingSeverity.NEEDS_SHEIKH }
        val feedback = when {
            correctWords.isEmpty() && findings.isEmpty() ->
                "لم تُحلل مقاطع صوتية كافية في هذه الجلسة. اضغط بدء التلاوة واقرأ بصوت واضح لمراجعة أحكام التجويد."
            confirmedTotal == 0 && uncertainTotal == 0 ->
                "بارك الله فيك، لم يرصد النظام أخطاءً مؤكدة في المقاطع التي تمت قراءتها. واصل المراجعة مع شيخ متقن للإجازة والتثبيت."
            confirmedTotal == 0 && uncertainTotal > 0 ->
                "تلاوة طيبة، وتوجد مواضع يسيرة غير محسومة صوتياً؛ كل موضع منها يحتاج إلى مراجعة شيخ متخصص."
            else ->
                "تلاوة مباركة ومجهود طيب. يُنصح بمراجعة الكلمات المظللة أدناه وسماع النطق الصحيح من القارئ المرجعي ثم إعادة المحاولة."
        }

        return RecitationReport(
            surahNumber = surah.number,
            surahNameArabic = surah.nameArabic,
            startAyah = minOf(startAyah, endAyah),
            endAyah = maxOf(startAyah, endAyah),
            correctWords = correctWords,
            findings = findings,
            dimensions = dimensions,
            generalFeedbackArabic = feedback
        )
    }

    override fun onCleared() {
        super.onCleared()
        recorder.requestStop()
        recordingJob?.cancel()
        audioPlayer.stop()
    }
}
