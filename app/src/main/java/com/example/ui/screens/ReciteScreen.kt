package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.TutorSessionState
import com.example.ui.MainUiState
import com.example.ui.components.AyahNumberMedallion
import com.example.ui.components.BismillahOrnament
import com.example.ui.components.LiveWaveformBar
import com.example.ui.components.PrivacyShieldBadge
import com.example.ui.components.TajweedAlertCard
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.LocalTajweedColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReciteScreen(
    uiState: MainUiState,
    onStartRecitation: () -> Unit,
    onPauseRecitation: () -> Unit,
    onResumeRecitation: () -> Unit,
    onFlushChunkNow: () -> Unit,
    onStopAndReport: () -> Unit,
    onOpenSurahBrowser: () -> Unit,
    onPreviousAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onToggleAutoDetect: (Boolean) -> Unit,
    onPlayQariAyah: (Int) -> Unit,
    onRetryWord: (String) -> Unit,
    onDismissAlert: () -> Unit,
    onClearAiError: () -> Unit,
    onClearAudioError: () -> Unit,
    onRetryLoadSurah: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tajweedColors = LocalTajweedColors.current
    val scrollState = rememberScrollState()

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var showPermissionRationale by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        showPermissionRationale = !granted
        if (granted) {
            onStartRecitation()
        }
    }

    val handleStartClick = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            hasMicPermission = true
            showPermissionRationale = false
            onStartRecitation()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Islamic Emerald Geometric Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0B4630))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_islamic_banner),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x99062A1C),
                                    Color(0xCC0B4630)
                                )
                            )
                        )
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                ) {
                    PrivacyShieldBadge()

                    Spacer(modifier = Modifier.height(10.dp))

                    val surah = uiState.currentSurah
                    Text(
                        text = surah?.nameArabic ?: stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 30.sp
                        ),
                        color = Color(0xFFFAF6EE),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val revelationLabel = if (surah?.revelationType == "Medinan") {
                        stringResource(R.string.revelation_medinan)
                    } else {
                        stringResource(R.string.revelation_meccan)
                    }
                    val currentAyahNum = uiState.currentAyah?.numberInSurah ?: 1
                    val totalAyahs = surah?.ayahCount ?: uiState.ayahs.size
                    Text(
                        text = "$revelationLabel • آية ${currentAyahNum.toArabicIndicDigits()} من ${totalAyahs.toArabicIndicDigits()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE6C973)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color(0xFFE6C973).copy(alpha = 0.45f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onOpenSurahBrowser() }
                                .testTag("pick_surah_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = stringResource(R.string.btn_pick_surah),
                                    tint = Color(0xFFF6F1E4),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.btn_pick_surah),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFF6F1E4)
                                )
                            }
                        }

                        FilterChip(
                            selected = uiState.autoDetectEnabled,
                            onClick = { onToggleAutoDetect(!uiState.autoDetectEnabled) },
                            label = {
                                Text(
                                    text = stringResource(R.string.btn_auto_detect),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White.copy(alpha = 0.1f),
                                labelColor = Color(0xFFF6F1E4),
                                iconColor = Color(0xFFE6C973),
                                selectedContainerColor = Color(0xFFC9A44C).copy(alpha = 0.28f),
                                selectedLabelColor = Color(0xFFFAF6EE),
                                selectedLeadingIconColor = Color(0xFFE6C973)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = uiState.autoDetectEnabled,
                                borderColor = Color.White.copy(alpha = 0.25f),
                                selectedBorderColor = Color(0xFFE6C973)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("auto_detect_chip")
                        )
                    }
                }
            }

            // Permission rationale banner
            AnimatedVisibility(visible = showPermissionRationale && !hasMicPermission) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = tajweedColors.warningContainer),
                    border = BorderStroke(1.dp, tajweedColors.warning.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = stringResource(R.string.mic_permission_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = tajweedColors.warning
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.mic_permission_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                            modifier = Modifier.testTag("grant_mic_permission_button")
                        ) {
                            Text(stringResource(R.string.btn_grant_permission))
                        }
                    }
                }
            }

            // Live Listening & Status Indicator Strip
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = when (uiState.sessionState) {
                        TutorSessionState.LISTENING -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        TutorSessionState.ANALYZING -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                        else -> MaterialTheme.colorScheme.outline
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    if (uiState.sessionState == TutorSessionState.ANALYZING) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    when (uiState.sessionState) {
                                        TutorSessionState.LISTENING -> MaterialTheme.colorScheme.primaryContainer
                                        TutorSessionState.PAUSED -> tajweedColors.warningContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = when (uiState.sessionState) {
                                    TutorSessionState.LISTENING -> MaterialTheme.colorScheme.primary
                                    TutorSessionState.PAUSED -> tajweedColors.warning
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.lastStatusMessage,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (uiState.retryTargetWord != null) {
                            Text(
                                text = "إعادة التركيز على: ${uiState.retryTargetWord}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    LiveWaveformBar(
                        amplitude = uiState.amplitude,
                        isActive = uiState.sessionState == TutorSessionState.LISTENING
                    )
                }
            }

            // Real surfaced AI / Network error banner (never mocked or hidden!)
            val errorMsg = uiState.aiErrorMessage ?: uiState.audioState.errorMessage
            AnimatedVisibility(visible = !errorMsg.isNullOrBlank()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = tajweedColors.errorContainerSoft),
                    border = BorderStroke(1.dp, tajweedColors.errorStrong.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_error_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = tajweedColors.errorStrong,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMsg.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                onClearAiError()
                                onClearAudioError()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "إغلاق التنبيه",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Sacred Illuminated Mushaf Reading Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
                    .testTag("mushaf_reading_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                        .border(
                            width = 0.8.dp,
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 16.dp)
                ) {
                    when {
                        uiState.isLoadingSurah -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp)
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.loading_surah),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        uiState.surahError != null -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp)
                            ) {
                                Text(
                                    text = uiState.surahError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tajweedColors.errorStrong,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(onClick = onRetryLoadSurah) {
                                    Text("إعادة المحاولة")
                                }
                            }
                        }

                        uiState.currentAyah != null -> {
                            val currentAyah = uiState.currentAyah!!
                            val showBismillah = uiState.currentSurah?.number != null &&
                                uiState.currentSurah.number != 1 &&
                                uiState.currentSurah.number != 9 &&
                                currentAyah.numberInSurah == 1

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (showBismillah) {
                                    BismillahOrnament()
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                // Top Ayah bar: Medallion + Listen to Qari button
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    AyahNumberMedallion(number = currentAyah.numberInSurah)

                                    val isPlayingThis = uiState.audioState.isPlaying &&
                                        uiState.audioState.playingGlobalAyah == currentAyah.globalNumber
                                    val isPreparingThis = uiState.audioState.isPreparing &&
                                        uiState.audioState.playingGlobalAyah == currentAyah.globalNumber

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isPlayingThis) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onPlayQariAyah(currentAyah.globalNumber) }
                                            .testTag("listen_ayah_qari_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            if (isPreparingThis) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = if (isPlayingThis) Icons.Rounded.Stop
                                                    else Icons.Rounded.VolumeUp,
                                                    contentDescription = stringResource(R.string.btn_listen_correct),
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Text(
                                                text = if (isPlayingThis) stringResource(R.string.btn_stop_audio)
                                                else uiState.userPreferences.selectedQari.arabicName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Word-by-word Uthmani display with live highlight & Tajweed coloring
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    currentAyah.words.forEachIndexed { idx, word ->
                                        val pos = currentAyah.numberInSurah to idx
                                        val isError = pos in uiState.wordErrorPositions
                                        val isUncertain = pos in uiState.wordUncertainPositions
                                        val isCorrect = pos in uiState.wordCorrectPositions
                                        val isCurrent = idx == uiState.currentWordIndex &&
                                            uiState.sessionState != TutorSessionState.IDLE

                                        val bgColor = when {
                                            isError -> tajweedColors.errorContainerSoft
                                            isUncertain -> tajweedColors.warningContainer
                                            isCurrent -> MaterialTheme.colorScheme.secondaryContainer
                                            isCorrect -> tajweedColors.successContainer.copy(alpha = 0.55f)
                                            else -> Color.Transparent
                                        }
                                        val txtColor = when {
                                            isError -> tajweedColors.errorStrong
                                            isUncertain -> tajweedColors.warning
                                            isCurrent -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                        val borderStroke = when {
                                            isCurrent -> BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary)
                                            isError -> BorderStroke(1.dp, tajweedColors.errorStrong.copy(alpha = 0.6f))
                                            isUncertain -> BorderStroke(1.dp, tajweedColors.warning.copy(alpha = 0.6f))
                                            else -> null
                                        }

                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(bgColor)
                                                .then(
                                                    if (borderStroke != null) {
                                                        Modifier.border(borderStroke, RoundedCornerShape(10.dp))
                                                    } else Modifier
                                                )
                                                .clickable { onPlayQariAyah(currentAyah.globalNumber) }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = word,
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontFamily = AmiriQuranFontFamily,
                                                    fontSize = if (isCurrent) 29.sp else 27.sp,
                                                    lineHeight = 56.sp,
                                                    textDecoration = if (isError) TextDecoration.Underline else TextDecoration.None
                                                ),
                                                color = txtColor
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "اضغط على أي كلمة لسماع تلاوة الآية من القارئ المرجعي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )

                                // Next Ayah subtle preview
                                val nextAyah = uiState.nextAyah
                                if (nextAyah != null) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        AyahNumberMedallion(
                                            number = nextAyah.numberInSurah,
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = nextAyah.textUthmani,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = AmiriQuranFontFamily,
                                                fontSize = 18.sp,
                                                lineHeight = 38.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Manual Ayah navigation buttons (48dp touch targets)
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedButton(
                                        onClick = onPreviousAyah,
                                        enabled = uiState.currentAyahIndex > 0,
                                        modifier = Modifier.testTag("prev_ayah_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                                            contentDescription = "الآية السابقة",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("السابقة")
                                    }

                                    Text(
                                        text = "${(uiState.currentAyahIndex + 1).toArabicIndicDigits()} / ${uiState.ayahs.size.toArabicIndicDigits()}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    OutlinedButton(
                                        onClick = onNextAyah,
                                        enabled = uiState.currentAyahIndex < uiState.ayahs.lastIndex,
                                        modifier = Modifier.testTag("next_ayah_button")
                                    ) {
                                        Text("التالية")
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                                            contentDescription = "الآية التالية",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Instant Tajweed Alert Card when an error or uncertain spot is detected
            AnimatedVisibility(
                visible = uiState.activeFinding != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                uiState.activeFinding?.let { finding ->
                    val isPlayingThis = uiState.audioState.isPlaying &&
                        uiState.audioState.playingGlobalAyah == finding.globalAyahNumber
                    TajweedAlertCard(
                        finding = finding,
                        isPlayingAudio = isPlayingThis,
                        onListenCorrect = { onPlayQariAyah(finding.globalAyahNumber) },
                        onRetryWord = { onRetryWord(finding.wordUthmani) },
                        onDismiss = onDismissAlert
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Docked Recitation Control Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                when (uiState.sessionState) {
                    TutorSessionState.IDLE -> {
                        Button(
                            onClick = handleStartClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("start_recitation_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.btn_start_recitation),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    TutorSessionState.LISTENING,
                    TutorSessionState.ANALYZING,
                    TutorSessionState.PAUSED -> {
                        val isPaused = uiState.sessionState == TutorSessionState.PAUSED
                        Button(
                            onClick = if (isPaused) onResumeRecitation else onPauseRecitation,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPaused) MaterialTheme.colorScheme.primary
                                else tajweedColors.warning
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("pause_resume_button")
                        ) {
                            Icon(
                                imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPaused) stringResource(R.string.btn_resume)
                                else stringResource(R.string.btn_pause),
                                maxLines = 1
                            )
                        }

                        if (!isPaused && uiState.sessionState == TutorSessionState.LISTENING) {
                            OutlinedButton(
                                onClick = onFlushChunkNow,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .testTag("analyze_now_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = stringResource(R.string.btn_analyze_now),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onStopAndReport,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("stop_report_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Assessment,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "إنهاء وتقرير",
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
