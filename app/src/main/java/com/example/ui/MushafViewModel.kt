package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.AudioPlaybackState
import com.example.audio.QariAudioPlayer
import com.example.data.QuranRepository
import com.example.data.local.AppDatabase
import com.example.data.model.AyahInfo
import com.example.data.model.AyahRepeatMode
import com.example.data.model.QariOption
import com.example.data.model.SurahInfo
import com.example.data.preferences.PreferencesRepository
import com.example.data.remote.AlQuranApiService
import com.example.data.tajweed.ParsedTajweedAyah
import com.example.data.tajweed.TajweedFilterGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MushafEdition(val arabicTitle: String) {
    TAJWEED("مصحف التجويد"),
    UTHMANI("المصحف العثماني")
}

data class MushafUiState(
    val edition: MushafEdition = MushafEdition.TAJWEED,
    val allSurahs: List<SurahInfo> = emptyList(),
    val selectedSurahNumber: Int = 1,
    val selectedSurahNameArabic: String = "الفاتحة",
    val selectedSurahRevelation: String = "Meccan",
    val selectedSurahAyahCount: Int = 7,
    val tajweedAyahs: List<ParsedTajweedAyah> = emptyList(),
    val uthmaniAyahs: List<AyahInfo> = emptyList(),
    val tafsirMuyassar: Map<Int, String> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isOfflineFallback: Boolean = false,
    val selectedFilter: TajweedFilterGroup = TajweedFilterGroup.ALL,
    val showInlineLabels: Boolean = true,
    val isCreamPaper: Boolean = false,
    val fontSizeSp: Int = 28,
    val selectedQari: QariOption = QariOption.HUSARY,
    val repeatMode: AyahRepeatMode = AyahRepeatMode.ONCE,
    val audioPlayback: AudioPlaybackState = AudioPlaybackState(),
    val lastMushafSurah: Int = 1,
    val lastMushafAyah: Int = 1,
    val jumpToAyahEvent: Int? = null,
    val jumpToLastPageEvent: Boolean = false,
    val selectedAyahForSheet: ParsedTajweedAyah? = null
)

class MushafViewModel(appContext: Context) : ViewModel() {

    private val database = AppDatabase.getInstance(appContext)
    private val repository = QuranRepository(
        quranDao = database.quranDao(),
        reportDao = database.reportDao(),
        apiService = AlQuranApiService.create(),
        appContext = appContext
    )
    private val preferencesRepository = PreferencesRepository(appContext)
    private val qariAudioPlayer = QariAudioPlayer()

    private val _uiState = MutableStateFlow(MushafUiState())
    val uiState: StateFlow<MushafUiState> = _uiState.asStateFlow()

    private var didLoadInitialBookmark = false
    private var continuousQueueActive = false
    private var remainingRepeatsForCurrentAyah = 0

    companion object {
        fun factory(appContext: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer { MushafViewModel(appContext.applicationContext) }
        }
    }

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            repository.allSurahs.collect { surahs ->
                _uiState.update { state ->
                    val current = surahs.firstOrNull { it.number == state.selectedSurahNumber }
                    state.copy(
                        allSurahs = surahs,
                        selectedSurahNameArabic = current?.nameArabic
                            ?.removePrefix("سُورَةُ ")?.removePrefix("سورة ")?.trim()
                            ?: state.selectedSurahNameArabic,
                        selectedSurahRevelation = current?.revelationType ?: state.selectedSurahRevelation,
                        selectedSurahAyahCount = current?.ayahCount ?: state.selectedSurahAyahCount
                    )
                }
            }
        }
        viewModelScope.launch {
            preferencesRepository.userPreferences.collect { prefs ->
                _uiState.update {
                    it.copy(
                        selectedQari = prefs.selectedQari,
                        fontSizeSp = prefs.quranFontSizeSp,
                        isCreamPaper = prefs.mushafCreamPaper,
                        showInlineLabels = prefs.mushafShowInlineLabels,
                        lastMushafSurah = prefs.lastMushafSurah,
                        lastMushafAyah = prefs.lastMushafAyah
                    )
                }
                if (!didLoadInitialBookmark) {
                    didLoadInitialBookmark = true
                    loadSurah(prefs.lastMushafSurah, prefs.lastMushafAyah)
                }
            }
        }
        viewModelScope.launch {
            qariAudioPlayer.state.collect { playback ->
                _uiState.update { it.copy(audioPlayback = playback) }
            }
        }
    }

    fun selectEdition(edition: MushafEdition) {
        _uiState.update { it.copy(edition = edition) }
    }

    fun selectFilter(filter: TajweedFilterGroup) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun toggleInlineLabels() {
        val next = !_uiState.value.showInlineLabels
        _uiState.update { it.copy(showInlineLabels = next) }
        viewModelScope.launch {
            preferencesRepository.setMushafShowInlineLabels(next)
        }
    }

    fun togglePaperTheme() {
        val next = !_uiState.value.isCreamPaper
        _uiState.update { it.copy(isCreamPaper = next) }
        viewModelScope.launch {
            preferencesRepository.setMushafCreamPaper(next)
        }
    }

    fun adjustFontSize(deltaSp: Int) {
        val next = (_uiState.value.fontSizeSp + deltaSp).coerceIn(22, 42)
        _uiState.update { it.copy(fontSizeSp = next) }
        viewModelScope.launch {
            preferencesRepository.setQuranFontSizeSp(next)
        }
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

    fun openAyahDetails(ayah: ParsedTajweedAyah) {
        _uiState.update { it.copy(selectedAyahForSheet = ayah) }
    }

    fun dismissAyahDetails() {
        _uiState.update { it.copy(selectedAyahForSheet = null) }
    }

    fun saveBookmark(surahNumber: Int, ayahNumber: Int) {
        _uiState.update {
            it.copy(lastMushafSurah = surahNumber, lastMushafAyah = ayahNumber)
        }
        viewModelScope.launch {
            preferencesRepository.setLastMushafBookmark(surahNumber, ayahNumber)
        }
    }

    fun consumeJumpEvent() {
        _uiState.update { it.copy(jumpToAyahEvent = null) }
    }

    fun consumeJumpToLastPageEvent() {
        _uiState.update { it.copy(jumpToLastPageEvent = false) }
    }

    fun jumpToAyah(ayahNumber: Int) {
        val clamped = ayahNumber.coerceIn(1, _uiState.value.selectedSurahAyahCount.coerceAtLeast(1))
        _uiState.update { it.copy(jumpToAyahEvent = clamped) }
        saveBookmark(_uiState.value.selectedSurahNumber, clamped)
    }

    fun selectSurah(surah: SurahInfo, jumpAyah: Int = 1) {
        loadSurah(surah.number, jumpAyah, jumpToLastPage = false)
    }

    fun goToAdjacentSurah(delta: Int, jumpToLastPage: Boolean = false) {
        val current = _uiState.value.selectedSurahNumber
        val next = (current + delta).coerceIn(1, 114)
        if (next != current) {
            loadSurah(next, 1, jumpToLastPage = jumpToLastPage)
        }
    }

    fun retryCurrentSurah() {
        loadSurah(_uiState.value.selectedSurahNumber, 1, jumpToLastPage = false)
    }

    fun loadSurah(
        surahNumber: Int,
        jumpAyah: Int = 1,
        jumpToLastPage: Boolean = false,
        initialFilter: TajweedFilterGroup = TajweedFilterGroup.ALL
    ) {
        val targetNum = surahNumber.coerceIn(1, 114)
        stopAudio()
        val meta = _uiState.value.allSurahs.firstOrNull { it.number == targetNum }
        _uiState.update {
            it.copy(
                selectedSurahNumber = targetNum,
                selectedSurahNameArabic = meta?.nameArabic
                    ?.removePrefix("سُورَةُ ")?.removePrefix("سورة ")?.trim()
                    ?: it.selectedSurahNameArabic,
                selectedSurahRevelation = meta?.revelationType ?: it.selectedSurahRevelation,
                selectedSurahAyahCount = meta?.ayahCount ?: it.selectedSurahAyahCount,
                isLoading = true,
                errorMessage = null,
                isOfflineFallback = false,
                selectedFilter = initialFilter,
                jumpToAyahEvent = if (jumpAyah > 1) jumpAyah else null,
                jumpToLastPageEvent = jumpToLastPage
            )
        }
        viewModelScope.launch {
            preferencesRepository.setLastMushafBookmark(targetNum, jumpAyah.coerceAtLeast(1))
            val uthmaniResult = repository.getAyahsForSurah(targetNum)
            val tajweedResult = repository.getTajweedAyahsForSurah(targetNum)

            val uthmaniList = uthmaniResult.getOrDefault(emptyList())
            val tajweedList = tajweedResult.getOrDefault(emptyList())

            _uiState.update { state ->
                if (state.selectedSurahNumber != targetNum) return@update state
                if (tajweedList.isEmpty() && uthmaniList.isEmpty()) {
                    state.copy(
                        isLoading = false,
                        errorMessage = "تعذر تحميل السورة. تأكد من الاتصال بالإنترنت ثم أعد المحاولة."
                    )
                } else {
                    state.copy(
                        uthmaniAyahs = uthmaniList,
                        tajweedAyahs = tajweedList,
                        isOfflineFallback = tajweedList.any { it.isEstimatedFallback },
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }
            if (tajweedList.isNotEmpty() || uthmaniList.isNotEmpty()) {
                val tafsirMap = repository.getTafsirMuyassarForSurah(targetNum)
                if (tafsirMap.isNotEmpty()) {
                    _uiState.update { state ->
                        if (state.selectedSurahNumber != targetNum) return@update state
                        state.copy(tafsirMuyassar = tafsirMap)
                    }
                }
            }
        }
    }

    fun getCurrentSurahInfo(): SurahInfo? {
        val state = _uiState.value
        return state.allSurahs.firstOrNull { it.number == state.selectedSurahNumber }
    }

    fun togglePlayAyah(globalNumber: Int) {
        if (globalNumber <= 0) return
        val current = _uiState.value.audioPlayback
        if ((current.isPlaying || current.isPreparing) && current.playingGlobalAyah == globalNumber) {
            stopAudio()
            return
        }
        continuousQueueActive = false
        val repeats = _uiState.value.repeatMode
        remainingRepeatsForCurrentAyah = if (repeats == AyahRepeatMode.INFINITE) Int.MAX_VALUE else repeats.count - 1
        playInternal(globalNumber, isContinuous = false, indexInSurah = -1)
    }

    fun toggleContinuousSurahPlayback() {
        val state = _uiState.value
        if (state.audioPlayback.isContinuousMode &&
            (state.audioPlayback.isPlaying || state.audioPlayback.isPreparing)
        ) {
            stopAudio()
            return
        }
        val globals = globalNumbersInOrder()
        if (globals.isEmpty()) return
        continuousQueueActive = true
        val startIdx = globals.indexOf(state.audioPlayback.playingGlobalAyah).takeIf { it >= 0 } ?: 0
        playContinuousAt(startIdx)
    }

    private fun globalNumbersInOrder(): List<Int> {
        val state = _uiState.value
        return if (state.edition == MushafEdition.TAJWEED && state.tajweedAyahs.isNotEmpty()) {
            state.tajweedAyahs.map { it.globalNumber }
        } else {
            state.uthmaniAyahs.map { it.globalNumber }
        }
    }

    private fun playContinuousAt(index: Int) {
        if (!continuousQueueActive) return
        val globals = globalNumbersInOrder()
        val globalNumber = globals.getOrNull(index) ?: run {
            continuousQueueActive = false
            return
        }
        val repeats = _uiState.value.repeatMode
        remainingRepeatsForCurrentAyah = if (repeats == AyahRepeatMode.INFINITE) Int.MAX_VALUE else repeats.count - 1
        playInternal(globalNumber, isContinuous = true, indexInSurah = index)
    }

    private fun playInternal(globalNumber: Int, isContinuous: Boolean, indexInSurah: Int) {
        qariAudioPlayer.playAyah(
            reciterId = _uiState.value.selectedQari.id,
            globalAyahNumber = globalNumber,
            isContinuous = isContinuous,
            onCompleted = {
                if (remainingRepeatsForCurrentAyah > 0) {
                    if (remainingRepeatsForCurrentAyah != Int.MAX_VALUE) {
                        remainingRepeatsForCurrentAyah -= 1
                    }
                    playInternal(globalNumber, isContinuous, indexInSurah)
                } else if (continuousQueueActive && indexInSurah >= 0) {
                    playContinuousAt(indexInSurah + 1)
                }
            }
        )
    }

    fun stopAudio() {
        continuousQueueActive = false
        remainingRepeatsForCurrentAyah = 0
        qariAudioPlayer.stop()
    }

    override fun onCleared() {
        super.onCleared()
        stopAudio()
    }
}
