package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.configureAppCheck
import com.example.ui.LiveCoachViewModel
import com.example.ui.MushafEdition
import com.example.ui.MushafViewModel
import com.example.ui.components.AppNavDestination
import com.example.ui.components.CurvedBottomNavBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveCoachScreen
import com.example.ui.screens.MushafScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TajweedGuideScreen
import com.example.ui.theme.SmartSheikhTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase AI Logic operations.
        configureAppCheck(this, intent)

        // STEP 2: Full-screen edge-to-edge Emerald-and-Gold Quran experience with ZERO login gate.
        enableEdgeToEdge()
        setContent {
            SmartSheikhTheme(darkTheme = false) {
                SmartSheikhRoot()
            }
        }
    }
}

@Composable
private fun SmartSheikhRoot() {
    val context = LocalContext.current
    val liveCoachViewModel: LiveCoachViewModel = viewModel(
        key = "coach_default",
        factory = LiveCoachViewModel.factory(
            appContext = context,
            userName = ""
        )
    )
    val mushafViewModel: MushafViewModel = viewModel(
        key = "mushaf_default",
        factory = MushafViewModel.factory(appContext = context)
    )

    val coachState by liveCoachViewModel.uiState.collectAsStateWithLifecycle()
    val mushafState by mushafViewModel.uiState.collectAsStateWithLifecycle()
    var activeDestination by rememberSaveable { mutableStateOf(AppNavDestination.HOME) }
    var guideReturnDestination by rememberSaveable { mutableStateOf(AppNavDestination.HOME) }

    BackHandler(enabled = activeDestination != AppNavDestination.HOME) {
        if (activeDestination == AppNavDestination.TAJWEED_GUIDE) {
            activeDestination = guideReturnDestination
        } else {
            if (activeDestination == AppNavDestination.MUSHAF) {
                mushafViewModel.stopAudio()
            }
            activeDestination = AppNavDestination.HOME
        }
    }

    val isDarkMushaf = activeDestination == AppNavDestination.MUSHAF && !mushafState.isCreamPaper
    val navBarHeight = 66.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val bookmarkSurahName = remember(mushafState.allSurahs, mushafState.lastMushafSurah) {
        mushafState.allSurahs.firstOrNull { it.number == mushafState.lastMushafSurah }
            ?.nameArabic?.removePrefix("سُورَةُ ")?.removePrefix("سورة ")?.trim()
            ?: "الفاتحة"
    }

    val navigateTo: (AppNavDestination) -> Unit = { dest ->
        if (dest != activeDestination) {
            if (dest != AppNavDestination.MUSHAF) mushafViewModel.stopAudio()
            if (dest != AppNavDestination.COACH) liveCoachViewModel.stopReferenceAudio()
            activeDestination = dest
        }
    }

    val openTajweedGuide: () -> Unit = {
        guideReturnDestination = if (activeDestination == AppNavDestination.TAJWEED_GUIDE) {
            AppNavDestination.HOME
        } else {
            activeDestination
        }
        navigateTo(AppNavDestination.TAJWEED_GUIDE)
    }

    val isAyahOfDayPlaying = mushafState.audioPlayback.playingGlobalAyah == 5479 &&
        (mushafState.audioPlayback.isPlaying || mushafState.audioPlayback.isPreparing)

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    bottom = if (activeDestination == AppNavDestination.MUSHAF || activeDestination == AppNavDestination.COACH) {
                        navBarHeight
                    } else {
                        0.dp
                    }
                )
        ) {
            when (activeDestination) {
                AppNavDestination.HOME -> {
                    HomeScreen(
                        allSurahs = mushafState.allSurahs,
                        bookmarkSurahNumber = mushafState.lastMushafSurah,
                        bookmarkAyahNumber = mushafState.lastMushafAyah,
                        isCreamPaper = mushafState.isCreamPaper,
                        isAyahOfDayPlaying = isAyahOfDayPlaying,
                        onOpenLiveCoach = { navigateTo(AppNavDestination.COACH) },
                        onOpenTajweedMushaf = {
                            mushafViewModel.selectEdition(MushafEdition.TAJWEED)
                            navigateTo(AppNavDestination.MUSHAF)
                        },
                        onOpenUthmaniMushaf = {
                            mushafViewModel.selectEdition(MushafEdition.UTHMANI)
                            navigateTo(AppNavDestination.MUSHAF)
                        },
                        onOpenTajweedGuide = openTajweedGuide,
                        onOpenSurahInMushaf = { surah, ayah ->
                            mushafViewModel.selectSurah(surah, ayah)
                            navigateTo(AppNavDestination.MUSHAF)
                        },
                        onResumeBookmark = {
                            mushafViewModel.loadSurah(mushafState.lastMushafSurah, mushafState.lastMushafAyah)
                            navigateTo(AppNavDestination.MUSHAF)
                        },
                        onTogglePaperTheme = mushafViewModel::togglePaperTheme,
                        onPlayAyahOfDay = { globalNum ->
                            mushafViewModel.togglePlayAyah(globalNum)
                        }
                    )
                }

                AppNavDestination.COACH -> {
                    LiveCoachScreen(
                        uiState = coachState,
                        onStartSession = liveCoachViewModel::startLiveSession,
                        onRetryConnection = liveCoachViewModel::retryConnection,
                        onSelectEngineMode = liveCoachViewModel::selectEngineMode,
                        onPermissionMissing = liveCoachViewModel::onPermissionMissing,
                        onReset = liveCoachViewModel::resetSession,
                        onToggleMute = liveCoachViewModel::toggleSoundMute,
                        onSignOut = { navigateTo(AppNavDestination.HOME) },
                        onSelectMode = liveCoachViewModel::selectCoachMode,
                        onSelectQari = liveCoachViewModel::selectQari,
                        onAdjustFontSize = liveCoachViewModel::adjustFontSize,
                        onToggleVibration = liveCoachViewModel::toggleVibration,
                        onSelectTargetSurah = liveCoachViewModel::selectTargetSurah,
                        onResumeBookmark = liveCoachViewModel::resumeLastBookmark,
                        onToggleHiddenMode = liveCoachViewModel::togglePageHiddenMode,
                        onHintWord = liveCoachViewModel::revealNextHintWord,
                        onTalqeenListen = liveCoachViewModel::talqeenListenNextAyah,
                        onRevealSingleAyah = liveCoachViewModel::revealCurrentAyahManually,
                        onToggleContinuousSurah = liveCoachViewModel::toggleContinuousSurahPlayback,
                        onCycleRepeat = liveCoachViewModel::cycleRepeatMode,
                        onNextSurah = liveCoachViewModel::goToNextSurah,
                        onPlayQariAyah = liveCoachViewModel::playReferenceAyah,
                        onSaveReport = liveCoachViewModel::saveCurrentReport,
                        onDeleteReport = liveCoachViewModel::deleteSavedReport,
                        buildLiveReport = liveCoachViewModel::buildCurrentQualitativeReport,
                        consumeBottomInset = false
                    )
                }

                AppNavDestination.MUSHAF -> {
                    MushafScreen(
                        uiState = mushafState,
                        onSelectEdition = mushafViewModel::selectEdition,
                        onSelectFilter = mushafViewModel::selectFilter,
                        onToggleInlineLabels = mushafViewModel::toggleInlineLabels,
                        onTogglePaperTheme = mushafViewModel::togglePaperTheme,
                        onSelectSurah = mushafViewModel::selectSurah,
                        onAdjacentSurah = mushafViewModel::goToAdjacentSurah,
                        onRetry = mushafViewModel::retryCurrentSurah,
                        onPlayAyah = mushafViewModel::togglePlayAyah,
                        onToggleContinuousSurah = mushafViewModel::toggleContinuousSurahPlayback,
                        onCycleRepeat = mushafViewModel::cycleRepeatMode,
                        onSelectQari = mushafViewModel::selectQari,
                        onAdjustFontSize = mushafViewModel::adjustFontSize,
                        onSaveBookmark = mushafViewModel::saveBookmark,
                        onOpenAyahDetails = mushafViewModel::openAyahDetails,
                        onDismissAyahDetails = mushafViewModel::dismissAyahDetails,
                        onConsumeJumpEvent = mushafViewModel::consumeJumpEvent,
                        onConsumeJumpToLastPageEvent = mushafViewModel::consumeJumpToLastPageEvent,
                        onPracticeInLiveCoach = { surah ->
                            mushafViewModel.stopAudio()
                            liveCoachViewModel.selectTargetSurah(surah, 1)
                            activeDestination = AppNavDestination.COACH
                        },
                        onOpenTajweedGuide = openTajweedGuide
                    )
                }

                AppNavDestination.PROFILE -> {
                    ProfileScreen(
                        bookmarkSurahName = bookmarkSurahName,
                        bookmarkAyahNumber = mushafState.lastMushafAyah,
                        fontSizeSp = mushafState.fontSizeSp,
                        isCreamPaper = mushafState.isCreamPaper,
                        selectedQari = mushafState.selectedQari,
                        onResumeBookmark = {
                            mushafViewModel.loadSurah(mushafState.lastMushafSurah, mushafState.lastMushafAyah)
                            navigateTo(AppNavDestination.MUSHAF)
                        },
                        onAdjustFontSize = mushafViewModel::adjustFontSize,
                        onTogglePaperTheme = mushafViewModel::togglePaperTheme,
                        onSelectQari = mushafViewModel::selectQari,
                        onOpenTajweedGuide = openTajweedGuide
                    )
                }

                AppNavDestination.TAJWEED_GUIDE -> {
                    TajweedGuideScreen(
                        onBack = { activeDestination = guideReturnDestination },
                        onPracticeInMushaf = { surahNum, filterGroup ->
                            mushafViewModel.selectEdition(MushafEdition.TAJWEED)
                            mushafViewModel.loadSurah(
                                surahNumber = surahNum,
                                jumpAyah = 1,
                                jumpToLastPage = false,
                                initialFilter = filterGroup
                            )
                            navigateTo(AppNavDestination.MUSHAF)
                        }
                    )
                }
            }
        }

        CurvedBottomNavBar(
            activeDestination = activeDestination,
            isDarkTheme = isDarkMushaf,
            onNavigate = navigateTo,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
