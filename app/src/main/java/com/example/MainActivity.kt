package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.preferences.PreferencesRepository
import com.example.firebase.configureAppCheck
import com.example.ui.LiveCoachViewModel
import com.example.ui.MushafViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LiveCoachScreen
import com.example.ui.screens.MushafScreen
import com.example.ui.theme.SmartSheikhTheme
import kotlinx.coroutines.launch

private enum class HomeSection {
    COACH,
    MUSHAF
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase AI Logic operations.
        configureAppCheck(this, intent)

        // STEP 2: Full-screen edge-to-edge nocturnal glassmorphic Quran Live Coach + Dual Tajweed Mushaf.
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
    val scope = rememberCoroutineScope()
    val preferencesRepository = remember(context) { PreferencesRepository(context.applicationContext) }
    val savedUserName by preferencesRepository.userName.collectAsStateWithLifecycle(initialValue = null)

    when {
        savedUserName == null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFF6EFE0), Color(0xFFEEE1C8), Color(0xFFF6EFE0))
                        )
                    )
            )
        }
        savedUserName!!.isBlank() -> {
            AuthScreen(
                onNameSubmitted = { enteredName ->
                    scope.launch {
                        preferencesRepository.setUserName(enteredName)
                    }
                }
            )
        }
        else -> {
            val activeName = savedUserName!!
            key(activeName) {
                val liveCoachViewModel: LiveCoachViewModel = viewModel(
                    key = "coach_$activeName",
                    factory = LiveCoachViewModel.factory(
                        appContext = context,
                        userName = activeName
                    )
                )
                val mushafViewModel: MushafViewModel = viewModel(
                    key = "mushaf_$activeName",
                    factory = MushafViewModel.factory(appContext = context)
                )

                val coachState by liveCoachViewModel.uiState.collectAsStateWithLifecycle()
                val mushafState by mushafViewModel.uiState.collectAsStateWithLifecycle()
                var activeSection by rememberSaveable { mutableStateOf(HomeSection.COACH) }

                BackHandler(enabled = activeSection == HomeSection.MUSHAF) {
                    mushafViewModel.stopAudio()
                    activeSection = HomeSection.COACH
                }

                val isDarkMushaf = activeSection == HomeSection.MUSHAF && !mushafState.isCreamPaper
                val barContainer = if (isDarkMushaf) Color(0xFF05130E) else Color(0xFFEDE0C4)
                val barActiveIndicator = if (isDarkMushaf) Color(0x2E47C895) else Color(0x2A0E6B48)
                val barSelectedContent = if (isDarkMushaf) Color(0xFFE0BC63) else Color(0xFF0E6B48)
                val barUnselectedContent = if (isDarkMushaf) Color(0xA6F6F1E4) else Color(0xFF6B5F48)

                Scaffold(
                    containerColor = if (isDarkMushaf) Color(0xFF040D0A) else Color(0xFFF6EFE0),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        NavigationBar(
                            containerColor = barContainer,
                            contentColor = barSelectedContent
                        ) {
                            NavigationBarItem(
                                selected = activeSection == HomeSection.COACH,
                                onClick = {
                                    if (activeSection != HomeSection.COACH) {
                                        mushafViewModel.stopAudio()
                                        activeSection = HomeSection.COACH
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = stringResource(R.string.tab_live_coach)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(R.string.tab_live_coach),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = barSelectedContent,
                                    selectedTextColor = barSelectedContent,
                                    indicatorColor = barActiveIndicator,
                                    unselectedIconColor = barUnselectedContent,
                                    unselectedTextColor = barUnselectedContent
                                ),
                                modifier = Modifier.testTag("nav_live_coach")
                            )
                            NavigationBarItem(
                                selected = activeSection == HomeSection.MUSHAF,
                                onClick = {
                                    if (activeSection != HomeSection.MUSHAF) {
                                        liveCoachViewModel.stopReferenceAudio()
                                        activeSection = HomeSection.MUSHAF
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = stringResource(R.string.tab_mushaf)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(R.string.tab_mushaf),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = barSelectedContent,
                                    selectedTextColor = barSelectedContent,
                                    indicatorColor = barActiveIndicator,
                                    unselectedIconColor = barUnselectedContent,
                                    unselectedTextColor = barUnselectedContent
                                ),
                                modifier = Modifier.testTag("nav_mushaf")
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        when (activeSection) {
                            HomeSection.COACH -> {
                                LiveCoachScreen(
                                    uiState = coachState,
                                    onStartSession = liveCoachViewModel::startLiveSession,
                                    onRetryConnection = liveCoachViewModel::retryConnection,
                                    onSelectEngineMode = liveCoachViewModel::selectEngineMode,
                                    onPermissionMissing = liveCoachViewModel::onPermissionMissing,
                                    onReset = liveCoachViewModel::resetSession,
                                    onToggleMute = liveCoachViewModel::toggleSoundMute,
                                    onSignOut = {
                                        scope.launch {
                                            preferencesRepository.clearUserName()
                                        }
                                    },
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

                            HomeSection.MUSHAF -> {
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
                                    onPracticeInLiveCoach = { surah ->
                                        mushafViewModel.stopAudio()
                                        liveCoachViewModel.selectTargetSurah(surah, 1)
                                        activeSection = HomeSection.COACH
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
