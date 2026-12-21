package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.CoachMode
import com.example.data.model.FindingSeverity
import com.example.data.model.QariOption
import com.example.data.model.RecitationReport
import com.example.data.model.SurahInfo
import com.example.ui.ActiveTajweedError
import com.example.ui.LiveCoachStatus
import com.example.ui.LiveCoachUiState
import com.example.ui.RecitationEngineMode
import com.example.ui.RevealedAyah
import com.example.ui.components.AcousticMandalaCanvas
import com.example.ui.components.MaskedSurahPageView
import com.example.ui.components.TalqeenAndAudioDock
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily

private val ObsidianDeep = Color(0xFFF6EFE0)
private val EmeraldNight = Color(0xFFECE0C8)
private val GlassSurface = Color(0xE8FFFBF2)
private val GlassBorder = Color(0xFFD6C39B)
private val WarmIvory = Color(0xFF1D241E)
private val EmeraldGlow = Color(0xFF0E6B48)
private val GoldGlow = Color(0xFF9E7418)
private val CrimsonGlow = Color(0xFFC02A2A)
private val AmberGlow = Color(0xFFAE6907)
private val CrimsonGlass = Color(0xFFFCE9E7)
private val JadeSoftGlass = Color(0xFFDDF1E7)

@Composable
fun LiveCoachScreen(
    uiState: LiveCoachUiState,
    onStartSession: () -> Unit,
    onRetryConnection: () -> Unit = onStartSession,
    onSelectEngineMode: (RecitationEngineMode) -> Unit = {},
    onPermissionMissing: () -> Unit,
    onReset: () -> Unit,
    onToggleMute: () -> Unit,
    onSignOut: () -> Unit = {},
    onSelectMode: (CoachMode) -> Unit = {},
    onSelectQari: (QariOption) -> Unit = {},
    onAdjustFontSize: (Int) -> Unit = {},
    onToggleVibration: (Boolean) -> Unit = {},
    onSelectTargetSurah: (SurahInfo?, Int) -> Unit = { _, _ -> },
    onResumeBookmark: () -> Unit = {},
    onToggleHiddenMode: (Boolean) -> Unit = {},
    onHintWord: () -> Unit = {},
    onTalqeenListen: () -> Unit = {},
    onRevealSingleAyah: (Int) -> Unit = {},
    onToggleContinuousSurah: () -> Unit = {},
    onCycleRepeat: () -> Unit = {},
    onNextSurah: () -> Unit = {},
    onPlayQariAyah: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onSaveReport: () -> Unit = {},
    onDeleteReport: (Long) -> Unit = {},
    buildLiveReport: () -> RecitationReport = {
        RecitationReport(
            surahNumber = 1,
            surahNameArabic = "الفاتحة",
            startAyah = 1,
            endAyah = 1,
            correctWords = emptyList(),
            findings = emptyList(),
            dimensions = emptyList(),
            generalFeedbackArabic = ""
        )
    },
    consumeBottomInset: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var permissionChecked by remember { mutableStateOf(false) }
    var showStudioSheet by remember { mutableStateOf(false) }
    var studioInitialTab by remember { mutableIntStateOf(0) }
    var showReportSheet by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartSession() else onPermissionMissing()
    }

    LaunchedEffect(Unit) {
        if (!permissionChecked) {
            permissionChecked = true
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) onStartSession() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(uiState.revealedAyahs.size, uiState.activeError?.ayahKey) {
        if (uiState.targetSurahNumber == null && uiState.revealedAyahs.isNotEmpty()) {
            listState.animateScrollToItem(uiState.revealedAyahs.lastIndex)
        }
    }

    val statusColor by animateColorAsState(
        targetValue = when (uiState.status) {
            LiveCoachStatus.LISTENING -> EmeraldGlow
            LiveCoachStatus.SHEIKH_SPEAKING -> GoldGlow
            LiveCoachStatus.ERROR_WAIT_REPEAT -> {
                if (uiState.activeError?.severity == FindingSeverity.NEEDS_SHEIKH) AmberGlow else CrimsonGlow
            }
            LiveCoachStatus.CONNECTING -> GoldGlow.copy(alpha = 0.75f)
            LiveCoachStatus.PERMISSION_NEEDED,
            LiveCoachStatus.CONNECTION_ERROR -> CrimsonGlow.copy(alpha = 0.85f)
        },
        animationSpec = tween(360),
        label = "statusColor"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "orbPulse")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (uiState.isUserSpeaking || uiState.isSheikhSpeaking) 1.24f else 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (uiState.status == LiveCoachStatus.ERROR_WAIT_REPEAT) 700 else 1850,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathScale"
    )

    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = if (uiState.isUserSpeaking || uiState.isSheikhSpeaking) 0.44f else 0.26f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraAlpha"
    )

    val hasSelectedSurah = uiState.targetSurahNumber != null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianDeep, EmeraldNight, ObsidianDeep)
                )
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_islamic_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.055f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            statusColor.copy(alpha = if (uiState.revealedAyahs.isEmpty() && !hasSelectedSurah) 0.14f else 0.08f),
                            Color.Transparent
                        ),
                        radius = 980f
                    )
                )
        )

        // Main Center Canvas:
        //  - Selected Surah -> Hidden/Masked Mushaf Page revealing ayah-by-ayah (or Listen & Follow mode!)
        //  - No Surah selected -> 100% pure BLANK launch canvas with AcousticMandalaCanvas (auto-reveals when reciting!)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .then(if (consumeBottomInset) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier)
                .padding(
                    top = 122.dp,
                    bottom = if (hasSelectedSurah) 256.dp else 224.dp,
                    start = 16.dp,
                    end = 16.dp
                )
                .testTag("quran_live_canvas")
        ) {
            if (hasSelectedSurah) {
                MaskedSurahPageView(
                    uiState = uiState,
                    onToggleHiddenMode = onToggleHiddenMode,
                    onPlayAyah = onPlayQariAyah,
                    onRevealSingleAyah = onRevealSingleAyah,
                    onNextSurah = onNextSurah,
                    onSaveReport = onSaveReport
                )
            } else if (uiState.revealedAyahs.isEmpty()) {
                AcousticMandalaCanvas(
                    statusColor = statusColor,
                    isActiveSpeech = uiState.isUserSpeaking || uiState.isSheikhSpeaking,
                    isErrorHalted = uiState.status == LiveCoachStatus.ERROR_WAIT_REPEAT,
                    modifier = Modifier.size(280.dp)
                )
            } else {
                LazyColumn(
                    state = listState,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                    contentPadding = PaddingValues(vertical = 20.dp),
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize()
                ) {
                    items(uiState.revealedAyahs, key = { it.key }) { ayah ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(420)) + expandVertically()
                        ) {
                            val isPlayingAyah = uiState.audioPlayback.playingGlobalAyah == ayah.globalAyahNumber &&
                                ayah.globalAyahNumber > 0 &&
                                (uiState.audioPlayback.isPlaying || uiState.audioPlayback.isPreparing)
                            ProgressiveAyahView(
                                ayah = ayah,
                                fontSizeSp = uiState.quranFontSizeSp,
                                isActiveErrorAyah = uiState.activeError?.ayahKey == ayah.key,
                                isPlayingAudio = isPlayingAyah,
                                isPreparingAudio = isPlayingAyah && uiState.audioPlayback.isPreparing,
                                onPlayAyah = {
                                    onPlayQariAyah(ayah.surahNumber, ayah.ayahNumber, ayah.globalAyahNumber)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Top Floating Bar + Centered Surah Picker / Active Surah Pill
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassCircleIconButton(
                        onClick = onReset,
                        contentDescription = "إعادة تعيين الجلسة",
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "إعادة تعيين الجلسة",
                                tint = WarmIvory.copy(alpha = 0.9f),
                                modifier = Modifier.size(21.dp)
                            )
                        },
                        testTag = "reset_session_button"
                    )
                    GlassCircleIconButton(
                        onClick = onSignOut,
                        contentDescription = stringResource(R.string.action_change_name),
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = stringResource(R.string.action_change_name),
                                tint = WarmIvory.copy(alpha = 0.78f),
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        testTag = "sign_out_button"
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box {
                        GlassCircleIconButton(
                            onClick = { showReportSheet = true },
                            contentDescription = stringResource(R.string.action_open_report),
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Assessment,
                                    contentDescription = stringResource(R.string.action_open_report),
                                    tint = WarmIvory.copy(alpha = 0.9f),
                                    modifier = Modifier.size(21.dp)
                                )
                            },
                            testTag = "session_report_button"
                        )
                        if (uiState.findings.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 8.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonGlow)
                            )
                        }
                    }
                    GlassCircleIconButton(
                        onClick = {
                            studioInitialTab = 1
                            showStudioSheet = true
                        },
                        contentDescription = stringResource(R.string.action_open_studio),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = stringResource(R.string.action_open_studio),
                                tint = GoldGlow.copy(alpha = 0.9f),
                                modifier = Modifier.size(21.dp)
                            )
                        },
                        testTag = "studio_settings_button"
                    )
                    GlassCircleIconButton(
                        onClick = onToggleMute,
                        contentDescription = if (uiState.isSoundMuted) "تشغيل صوت المعلم" else "كتم صوت المعلم",
                        borderColor = if (uiState.isSoundMuted) CrimsonGlow.copy(alpha = 0.55f) else GlassBorder,
                        icon = {
                            Icon(
                                imageVector = if (uiState.isSoundMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (uiState.isSoundMuted) "تشغيل صوت المعلم" else "كتم صوت المعلم",
                                tint = if (uiState.isSoundMuted) CrimsonGlow else WarmIvory.copy(alpha = 0.9f),
                                modifier = Modifier.size(21.dp)
                            )
                        },
                        testTag = "sound_toggle_button"
                    )
                }
            }

            // Sleek centered Surah Picker / Active Surah Badge (always accessible, zero text spoilers!)
            val displaySurah = uiState.targetSurahNameArabic ?: uiState.activeSurahNameArabic
            Surface(
                shape = RoundedCornerShape(50),
                color = GlassSurface,
                border = BorderStroke(1.dp, GoldGlow.copy(alpha = if (displaySurah != null) 0.55f else 0.35f)),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .minimumInteractiveComponentSize()
                    .clickable {
                        studioInitialTab = 0
                        showStudioSheet = true
                    }
                    .testTag("surah_badge_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = GoldGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (displaySurah != null) {
                            buildString {
                                append("سورة ")
                                append(displaySurah)
                                if (uiState.targetSurahNumber == null) {
                                    val lastAyah = uiState.revealedAyahs.lastOrNull()?.ayahNumber
                                    if (lastAyah != null) {
                                        append(" • ")
                                        append(lastAyah.toArabicIndicDigits())
                                    }
                                }
                            }
                        } else {
                            stringResource(R.string.action_pick_surah)
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 15.sp
                        ),
                        color = GoldGlow
                    )
                }
            }

            // Sleek 2-engine selector: معلم ذكي (Gemini Live) vs تسميع فوري (fast on-device Arabic speech)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                RecitationEngineMode.entries.forEach { mode ->
                    val selected = uiState.engineMode == mode
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) EmeraldGlow.copy(alpha = 0.16f) else GlassSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) EmeraldGlow.copy(alpha = 0.72f) else GlassBorder
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectEngineMode(mode) }
                            .testTag("engine_mode_${mode.name.lowercase()}")
                    ) {
                        Text(
                            text = mode.arabicLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) EmeraldGlow else WarmIvory.copy(alpha = 0.72f),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Bottom Floating Zone: Insight Toast + Correct-Ayah Error Card + Talqeen Dock + Stats + Mic Orb
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .then(if (consumeBottomInset) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            AnimatedVisibility(
                visible = !uiState.latestInsightToast.isNullOrBlank() && uiState.activeError == null,
                enter = fadeIn(tween(240)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(240))
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFE3F2EB),
                    border = BorderStroke(1.dp, EmeraldGlow.copy(alpha = 0.65f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldGlow, modifier = Modifier.size(16.dp))
                        Text(uiState.latestInsightToast.orEmpty(), style = MaterialTheme.typography.labelLarge, color = WarmIvory)
                    }
                }
            }

            // Full Correct-Ayah Tajweed Correction & Talqeen Card (ONLY during active mistake)
            AnimatedVisibility(
                visible = uiState.activeError != null,
                enter = fadeIn(tween(240)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(220))
            ) {
                uiState.activeError?.let { error ->
                    val isPlayingErr = uiState.audioPlayback.playingGlobalAyah == error.globalAyahNumber &&
                        error.globalAyahNumber > 0 &&
                        (uiState.audioPlayback.isPlaying || uiState.audioPlayback.isPreparing)
                    TajweedInterruptionCard(
                        error = error,
                        isPlayingAudio = isPlayingErr,
                        isPreparingAudio = isPlayingErr && uiState.audioPlayback.isPreparing,
                        onPlayQari = {
                            onPlayQariAyah(error.surahNumber, error.ayahNumber, error.globalAyahNumber)
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = uiState.status == LiveCoachStatus.CONNECTION_ERROR && !uiState.connectionErrorMessage.isNullOrBlank(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CrimsonGlass,
                    border = BorderStroke(1.dp, CrimsonGlow.copy(alpha = 0.55f)),
                    modifier = Modifier.widthIn(max = 360.dp).testTag("live_error_pill")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = uiState.connectionErrorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF7D1B17),
                            textAlign = TextAlign.Center
                        )
                        if (uiState.engineMode == RecitationEngineMode.LIVE_AI) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = EmeraldGlow,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onSelectEngineMode(RecitationEngineMode.FAST_LOCAL) }
                                    .testTag("switch_fast_local_button")
                            ) {
                                Text(
                                    text = "جرّب التسميع الفوري",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFFFFBF2),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Talqeen & Sheikh Audio Dock (when a Surah is selected and no blocking error card is covering)
            AnimatedVisibility(visible = hasSelectedSurah && uiState.activeError == null && uiState.surahAyahs.isNotEmpty()) {
                TalqeenAndAudioDock(
                    uiState = uiState,
                    onHintWord = onHintWord,
                    onTalqeenListen = onTalqeenListen,
                    onRevealCurrent = { onRevealSingleAyah(uiState.expectedNextAyahNumber) },
                    onToggleContinuousSurah = onToggleContinuousSurah,
                    onCycleRepeat = onCycleRepeat,
                    onOpenQariPicker = {
                        studioInitialTab = 1
                        showStudioSheet = true
                    }
                )
            }

            // Compact live session stats pill in free-recite mode
            AnimatedVisibility(visible = !hasSelectedSurah && uiState.revealedAyahs.isNotEmpty() && uiState.activeError == null) {
                val mins = (uiState.elapsedSeconds / 60).toInt()
                val secs = (uiState.elapsedSeconds % 60).toInt()
                val timerStr = "${mins.toArabicIndicDigits().padStart(2, '٠')}:${secs.toArabicIndicDigits().padStart(2, '٠')}"
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GlassSurface,
                    border = BorderStroke(1.dp, GlassBorder.copy(alpha = 0.55f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    ) {
                        Text("${uiState.revealedAyahs.size.toArabicIndicDigits()} آية", style = MaterialTheme.typography.labelSmall, color = WarmIvory.copy(alpha = 0.85f))
                        if (uiState.cleanStreak > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = GoldGlow, modifier = Modifier.size(13.dp))
                                Text(uiState.cleanStreak.toArabicIndicDigits(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = GoldGlow)
                            }
                        }
                        Text(timerStr, style = MaterialTheme.typography.labelSmall, color = EmeraldGlow.copy(alpha = 0.9f))
                    }
                }
            }

            // Live connection & heard-speech confirmation pill (instant visual proof audio reaches the app)
            if (uiState.status != LiveCoachStatus.CONNECTION_ERROR) {
                val pillText = when {
                    uiState.status == LiveCoachStatus.PERMISSION_NEEDED ->
                        stringResource(R.string.live_status_permission_needed)
                    uiState.status == LiveCoachStatus.CONNECTING ->
                        stringResource(R.string.live_status_connecting)
                    uiState.status == LiveCoachStatus.SHEIKH_SPEAKING ->
                        stringResource(R.string.live_status_sheikh_speaking)
                    uiState.status == LiveCoachStatus.ERROR_WAIT_REPEAT ->
                        stringResource(R.string.live_status_error_wait)
                    uiState.liveHeardText.isNotBlank() ->
                        "«${uiState.liveHeardText}»"
                    else ->
                        stringResource(R.string.live_status_listening)
                }
                val hasLiveWords = uiState.status == LiveCoachStatus.LISTENING && uiState.liveHeardText.isNotBlank()
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (hasLiveWords) Color(0xFFE3F2EB) else GlassSurface,
                    border = BorderStroke(
                        1.dp,
                        if (hasLiveWords) EmeraldGlow.copy(alpha = 0.72f) else statusColor.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .testTag("live_heard_status_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.isUserSpeaking || hasLiveWords) EmeraldGlow
                                    else statusColor
                                )
                        )
                        Text(
                            text = pillText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = if (hasLiveWords) AmiriFontFamily else MaterialTheme.typography.labelSmall.fontFamily,
                                fontSize = if (hasLiveWords) 14.sp else 12.sp,
                                fontWeight = if (hasLiveWords) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = WarmIvory.copy(alpha = if (hasLiveWords) 0.96f else 0.82f),
                            maxLines = 1
                        )
                    }
                }
            }

            // Signature Circular Mic Status Orb (Auto-listening; zero press-to-talk!)
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(92.dp)) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .scale(breathScale)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = auraAlpha))
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(colors = listOf(statusColor.copy(alpha = 0.22f), Color(0xFFFFFBF2))))
                        .border(1.6.dp, statusColor.copy(alpha = 0.85f), CircleShape)
                        .clickable {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (!granted) {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else if (
                                uiState.status == LiveCoachStatus.CONNECTION_ERROR ||
                                uiState.status == LiveCoachStatus.PERMISSION_NEEDED ||
                                uiState.status == LiveCoachStatus.CONNECTING
                            ) {
                                onRetryConnection()
                            }
                        }
                        .testTag("mic_status_orb")
                ) {
                    when (uiState.status) {
                        LiveCoachStatus.CONNECTING -> {
                            CircularProgressIndicator(color = GoldGlow, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                        }
                        LiveCoachStatus.PERMISSION_NEEDED -> {
                            Icon(Icons.Rounded.MicOff, contentDescription = "إذن الميكروفون مطلوب", tint = CrimsonGlow, modifier = Modifier.size(30.dp))
                        }
                        LiveCoachStatus.SHEIKH_SPEAKING -> {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = "الشيخ يلقّن ويصحح الآن", tint = GoldGlow, modifier = Modifier.size(32.dp))
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = when (uiState.status) {
                                    LiveCoachStatus.ERROR_WAIT_REPEAT -> "أعد الكلمة"
                                    LiveCoachStatus.CONNECTION_ERROR -> "إعادة الاتصال"
                                    else -> "الميكروفون يستمع"
                                },
                                tint = statusColor,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showStudioSheet) {
        CoachStudioSheet(
            uiState = uiState,
            initialTab = studioInitialTab,
            onDismiss = { showStudioSheet = false },
            onSelectMode = onSelectMode,
            onSelectQari = onSelectQari,
            onAdjustFontSize = onAdjustFontSize,
            onToggleVibration = onToggleVibration,
            onSelectTargetSurah = onSelectTargetSurah,
            onResumeBookmark = onResumeBookmark
        )
    }

    if (showReportSheet) {
        LiveMasteryReportSheet(
            uiState = uiState,
            report = remember(uiState.revealedAyahs, uiState.revealedAyahNumbers, uiState.findings) { buildLiveReport() },
            onDismiss = { showReportSheet = false },
            onSaveReport = onSaveReport,
            onDeleteReport = onDeleteReport,
            onPlayQariAyah = onPlayQariAyah
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProgressiveAyahView(
    ayah: RevealedAyah,
    fontSizeSp: Int,
    isActiveErrorAyah: Boolean,
    isPlayingAudio: Boolean,
    isPreparingAudio: Boolean,
    onPlayAyah: () -> Unit
) {
    val words = remember(ayah.textArabic) {
        ayah.textArabic.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    val normalizedFaulty = remember(ayah.faultyWord) {
        ayah.faultyWord?.let(::stripArabicDiacritics)
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = if (isActiveErrorAyah) CrimsonGlass.copy(alpha = 0.22f) else GlassSurface,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isActiveErrorAyah -> CrimsonGlow.copy(alpha = 0.58f)
                ayah.justCorrected -> EmeraldGlow.copy(alpha = 0.58f)
                else -> GlassBorder
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("revealed_ayah_${ayah.surahNumber}_${ayah.ayahNumber}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                words.forEach { word ->
                    val isFaulty = !normalizedFaulty.isNullOrBlank() &&
                        (word == ayah.faultyWord || stripArabicDiacritics(word) == normalizedFaulty)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isFaulty -> CrimsonGlass
                                    ayah.justCorrected -> JadeSoftGlass
                                    else -> Color.Transparent
                                }
                            )
                            .then(
                                if (isFaulty) Modifier.border(1.2.dp, CrimsonGlow.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                                else Modifier
                            )
                            .padding(horizontal = if (isFaulty) 10.dp else 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = word,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = AmiriQuranFontFamily,
                                fontSize = (if (isFaulty) fontSizeSp + 2 else fontSizeSp).sp,
                                lineHeight = (fontSizeSp * 2.0f).sp,
                                textDecoration = if (isFaulty) TextDecoration.Underline else TextDecoration.None
                            ),
                            color = when {
                                isFaulty -> CrimsonGlow
                                ayah.justCorrected -> EmeraldGlow
                                else -> WarmIvory
                            }
                        )
                    }
                }
            }

            if (ayah.isComplete || isActiveErrorAyah) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (ayah.isComplete) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(GoldGlow.copy(alpha = 0.14f))
                                .border(1.dp, GoldGlow.copy(alpha = 0.55f), CircleShape)
                        ) {
                            Text(
                                text = ayah.ayahNumber.toArabicIndicDigits(),
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmiriFontFamily, fontSize = 14.sp),
                                color = GoldGlow
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(GoldGlow.copy(alpha = if (isPlayingAudio) 0.28f else 0.12f))
                            .border(1.dp, GoldGlow.copy(alpha = 0.48f), CircleShape)
                            .clickable(onClickLabel = stringResource(R.string.action_listen_qari), onClick = onPlayAyah)
                    ) {
                        if (isPreparingAudio) {
                            CircularProgressIndicator(color = GoldGlow, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        } else {
                            Icon(
                                imageVector = if (isPlayingAudio) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.action_listen_qari),
                                tint = GoldGlow,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TajweedInterruptionCard(
    error: ActiveTajweedError,
    isPlayingAudio: Boolean,
    isPreparingAudio: Boolean,
    onPlayQari: () -> Unit
) {
    val isConfirmed = error.severity == FindingSeverity.CONFIRMED_ERROR
    val accent = if (isConfirmed) CrimsonGlow else AmberGlow

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFFFF6F5),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.78f)),
        modifier = Modifier
            .widthIn(max = 540.dp)
            .fillMaxWidth()
            .testTag("tajweed_error_pill")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.22f)) {
                    Text(
                        text = error.tajweedRuleArabic,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                if (error.letterOrHarakah.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(50), color = GoldGlow.copy(alpha = 0.16f)) {
                        Text(
                            text = error.letterOrHarakah,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldGlow,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = error.faultyWord,
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriQuranFontFamily, fontSize = 23.sp),
                    color = WarmIvory
                )
            }

            // Full authentic correct ayah for immediate Talqeen & visual correction!
            if (error.correctAyahText.isNotBlank()) {
                Text(
                    text = stringResource(R.string.correct_ayah_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldGlow.copy(alpha = 0.85f)
                )
                Text(
                    text = error.correctAyahText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AmiriQuranFontFamily,
                        fontSize = 21.sp,
                        lineHeight = 38.sp
                    ),
                    color = WarmIvory,
                    textAlign = TextAlign.Center
                )
            }

            if (error.correctionCueArabic.isNotBlank()) {
                Text(
                    text = error.correctionCueArabic,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmIvory.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )
            }
            if (error.correctPronunciationGuide.isNotBlank()) {
                Text(
                    text = error.correctPronunciationGuide,
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldGlow,
                    textAlign = TextAlign.Center
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldGlow.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, GoldGlow.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onPlayQari)
                        .testTag("play_qari_error_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        if (isPreparingAudio) {
                            CircularProgressIndicator(color = GoldGlow, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                        } else {
                            Icon(
                                imageVector = if (isPlayingAudio) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = GoldGlow,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = if (isPlayingAudio) stringResource(R.string.action_stop_qari) else "تلقين / استماع للشيخ",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = WarmIvory
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.waiting_repeat_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmIvory.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@Composable
private fun GlassCircleIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: @Composable () -> Unit,
    testTag: String,
    borderColor: Color = GlassBorder
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(GlassSurface)
            .border(1.dp, borderColor, CircleShape)
            .clickable(onClickLabel = contentDescription, onClick = onClick)
            .testTag(testTag)
    ) {
        icon()
    }
}

private fun stripArabicDiacritics(input: String): String {
    return input.replace(Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]"), "")
        .replace('ٱ', 'ا')
        .trim()
}
