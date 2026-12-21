package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AyahInfo
import com.example.ui.LiveCoachUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily

private val PageGlass = Color(0xFFFFFCF3)
private val PageVeil = Color(0xFFF1E5CD)
private val PageBorder = Color(0xFFD6C39B)
private val PageIvory = Color(0xFF1D241E)
private val PageEmerald = Color(0xFF0E6B48)
private val PageGold = Color(0xFF9E7418)
private val PageCrimson = Color(0xFFC02A2A)
private val PageCrimsonGlass = Color(0xFFFCE9E7)

@Composable
fun MaskedSurahPageView(
    uiState: LiveCoachUiState,
    onToggleHiddenMode: (Boolean) -> Unit,
    onPlayAyah: (Int, Int, Int) -> Unit,
    onRevealSingleAyah: (Int) -> Unit,
    onNextSurah: () -> Unit,
    onSaveReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val surahNum = uiState.targetSurahNumber ?: 1
    val totalAyahs = uiState.surahAyahs.size
    val revealedCount = uiState.revealedAyahNumbers.size
    val progress = if (totalAyahs > 0) revealedCount.toFloat() / totalAyahs else 0f
    val expectedAyah = uiState.expectedNextAyahNumber

    // Auto-scroll to expected next ayah or currently playing audio ayah
    LaunchedEffect(expectedAyah, uiState.audioPlayback.playingGlobalAyah, uiState.activeError?.ayahKey) {
        val targetIndex = when {
            uiState.activeError != null -> uiState.surahAyahs.indexOfFirst { it.numberInSurah == uiState.activeError.ayahNumber }
            uiState.audioPlayback.playingGlobalAyah != null -> uiState.surahAyahs.indexOfFirst { it.globalNumber == uiState.audioPlayback.playingGlobalAyah }
            uiState.isPageHiddenMode -> uiState.surahAyahs.indexOfFirst { it.numberInSurah == expectedAyah }
            else -> -1
        }
        if (targetIndex >= 0) {
            listState.animateScrollToItem((targetIndex).coerceAtLeast(0))
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .widthIn(max = 680.dp)
            .fillMaxSize()
    ) {
        // Dual Mode Switch (Hidden/Masked Recitation vs Show & Listen to Sheikhs)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            PageModeChip(
                label = stringResource(R.string.mode_page_hidden),
                icon = Icons.Rounded.VisibilityOff,
                selected = uiState.isPageHiddenMode,
                accent = PageEmerald,
                onClick = { onToggleHiddenMode(true) },
                modifier = Modifier.weight(1f).testTag("mode_hidden_page_chip")
            )
            PageModeChip(
                label = stringResource(R.string.mode_page_listen),
                icon = Icons.Rounded.Headphones,
                selected = !uiState.isPageHiddenMode,
                accent = PageGold,
                onClick = { onToggleHiddenMode(false) },
                modifier = Modifier.weight(1f).testTag("mode_listen_page_chip")
            )
        }

        // Subtle gold progress hairline (revealed / total)
        if (totalAyahs > 0 && uiState.isPageHiddenMode) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = PageGold,
                    trackColor = PageGlass,
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                )
                Text(
                    text = "${revealedCount.toArabicIndicDigits()} / ${totalAyahs.toArabicIndicDigits()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PageGold
                )
            }
        }

        when {
            uiState.isLoadingSurahPage -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = PageGold, strokeWidth = 2.5.dp)
                        Text(
                            text = stringResource(R.string.loading_surah_page),
                            style = MaterialTheme.typography.bodySmall,
                            color = PageIvory.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            !uiState.surahLoadError.isNullOrBlank() -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PageCrimsonGlass,
                        border = BorderStroke(1.dp, PageCrimson.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = uiState.surahLoadError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PageIvory,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("surah_masked_page_list")
                ) {
                    // Ornamental Bismillah Header (omitted for Surah 9 At-Tawbah and Surah 1 where Ayah 1 is Bismillah)
                    if (surahNum != 9 && surahNum != 1) {
                        item(key = "bismillah_header") {
                            Text(
                                text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = AmiriQuranFontFamily,
                                    fontSize = 26.sp
                                ),
                                color = PageGold.copy(alpha = 0.92f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }

                    // Celebration Banner on completing the entire Surah!
                    if (uiState.isSurahCompleted && uiState.isPageHiddenMode) {
                        item(key = "completion_card") {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = Color(0xFFE6F3EC),
                                border = BorderStroke(1.4.dp, PageGold.copy(alpha = 0.78f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(18.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = PageGold,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "${stringResource(R.string.surah_completed_title)} (${uiState.targetSurahNameArabic.orEmpty()})",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PageIvory,
                                        textAlign = TextAlign.Center
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = onSaveReport,
                                            enabled = !uiState.reportSavedRecently,
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = PageEmerald.copy(alpha = 0.25f),
                                                contentColor = PageEmerald
                                            ),
                                            border = BorderStroke(1.dp, PageEmerald.copy(alpha = 0.65f))
                                        ) {
                                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (uiState.reportSavedRecently) "تم الحفظ" else "حفظ التقرير",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                        Button(
                                            onClick = onNextSurah,
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = PageGold.copy(alpha = 0.24f),
                                                contentColor = PageGold
                                            ),
                                            border = BorderStroke(1.dp, PageGold.copy(alpha = 0.7f))
                                        ) {
                                            Text(
                                                text = stringResource(R.string.surah_next_button),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = null, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(uiState.surahAyahs, key = { it.numberInSurah }) { ayah ->
                        val isRevealed = !uiState.isPageHiddenMode || ayah.numberInSurah in uiState.revealedAyahNumbers
                        val isExpected = uiState.isPageHiddenMode && ayah.numberInSurah == expectedAyah && !isRevealed
                        val isErrorAyah = uiState.activeError?.surahNumber == ayah.surahNumber &&
                            uiState.activeError.ayahNumber == ayah.numberInSurah
                        val isPlaying = uiState.audioPlayback.playingGlobalAyah == ayah.globalNumber &&
                            (uiState.audioPlayback.isPlaying || uiState.audioPlayback.isPreparing)
                        val isAssisted = ayah.numberInSurah in uiState.manuallyRevealedAyahs
                        val hintCount = uiState.hintedWordCounts[ayah.numberInSurah] ?: 0

                        MaskedOrRevealedAyahRow(
                            ayah = ayah,
                            fontSizeSp = uiState.quranFontSizeSp,
                            isRevealed = isRevealed,
                            isExpected = isExpected,
                            isErrorAyah = isErrorAyah,
                            faultyWord = if (isErrorAyah) uiState.activeError?.faultyWord else null,
                            isPlaying = isPlaying,
                            isPreparing = isPlaying && uiState.audioPlayback.isPreparing,
                            isAssisted = isAssisted,
                            hintedWordCount = hintCount,
                            onPlay = { onPlayAyah(ayah.surahNumber, ayah.numberInSurah, ayah.globalNumber) },
                            onReveal = { onRevealSingleAyah(ayah.numberInSurah) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MaskedOrRevealedAyahRow(
    ayah: AyahInfo,
    fontSizeSp: Int,
    isRevealed: Boolean,
    isExpected: Boolean,
    isErrorAyah: Boolean,
    faultyWord: String?,
    isPlaying: Boolean,
    isPreparing: Boolean,
    isAssisted: Boolean,
    hintedWordCount: Int,
    onPlay: () -> Unit,
    onReveal: () -> Unit
) {
    val borderColor = when {
        isErrorAyah -> PageCrimson.copy(alpha = 0.78f)
        isPlaying -> PageGold.copy(alpha = 0.85f)
        isExpected -> PageEmerald.copy(alpha = 0.65f)
        isRevealed -> PageBorder
        else -> PageBorder.copy(alpha = 0.4f)
    }

    val containerColor = when {
        isErrorAyah -> PageCrimsonGlass
        isPlaying -> Color(0xFFF8EED4)
        isRevealed -> PageGlass
        isExpected -> Color(0xFFE3F2EB)
        else -> PageVeil
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(if (isErrorAyah || isPlaying || isExpected) 1.3.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("page_ayah_${ayah.surahNumber}_${ayah.numberInSurah}")
    ) {
        AnimatedContent(
            targetState = isRevealed,
            transitionSpec = { fadeIn(tween(380)) togetherWith fadeOut(tween(220)) },
            label = "ayahVeil"
        ) { shown ->
            if (!shown) {
                // HIDDEN / MASKED AYAH VEIL (No spoilers!)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AyahNumberMedallion(ayah.numberInSurah, highlighted = isExpected)

                        if (hintedWordCount > 0) {
                            val hintedWords = ayah.words.take(hintedWordCount).joinToString(" ")
                            Text(
                                text = "$hintedWords …",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AmiriQuranFontFamily,
                                    fontSize = (fontSizeSp - 4).coerceAtLeast(20).sp,
                                    lineHeight = (fontSizeSp * 1.65f).sp
                                ),
                                color = PageGold.copy(alpha = 0.92f)
                            )
                        } else {
                            // Subtle veiled glass bars representing hidden Quran text
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(if (isExpected) 0.85f else 0.72f)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (isExpected) PageEmerald.copy(alpha = 0.28f) else Color(0xFFD6C5A2))
                                )
                                if (isExpected) {
                                    Text(
                                        text = stringResource(R.string.masked_ayah_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PageEmerald.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Audio Talqeen button right on any masked ayah
                        SmallRoundAction(
                            isLoading = isPreparing,
                            isActive = isPlaying,
                            tint = PageGold,
                            contentDescription = stringResource(R.string.talqeen_listen_next),
                            onClick = onPlay,
                            icon = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp
                        )
                        if (isExpected) {
                            SmallRoundAction(
                                isLoading = false,
                                isActive = false,
                                tint = PageIvory.copy(alpha = 0.75f),
                                contentDescription = stringResource(R.string.talqeen_reveal_ayah),
                                onClick = onReveal,
                                icon = Icons.Rounded.Visibility
                            )
                        }
                    }
                }
            } else {
                // REVEALED FULL AUTHENTIC UTHMANI AYAH
                val words = remember(ayah.textUthmani) { ayah.words }
                val normalizedFaulty = remember(faultyWord) { faultyWord?.let(::stripDiacriticsForMatch) }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.Start),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        words.forEach { word ->
                            val isFaultyWord = !normalizedFaulty.isNullOrBlank() &&
                                (word == faultyWord || stripDiacriticsForMatch(word) == normalizedFaulty)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isFaultyWord) PageCrimsonGlass else Color.Transparent)
                                    .then(
                                        if (isFaultyWord) {
                                            Modifier.border(1.2.dp, PageCrimson, RoundedCornerShape(10.dp))
                                        } else Modifier
                                    )
                                    .padding(horizontal = if (isFaultyWord) 8.dp else 2.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = word,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = AmiriQuranFontFamily,
                                        fontSize = fontSizeSp.sp,
                                        lineHeight = (fontSizeSp * 1.9f).sp,
                                        textDecoration = if (isFaultyWord) TextDecoration.Underline else TextDecoration.None
                                    ),
                                    color = if (isFaultyWord) PageCrimson else PageIvory
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AyahNumberMedallion(ayah.numberInSurah, highlighted = isPlaying)
                            if (isAssisted) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PageGold.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = stringResource(R.string.hinted_ayah_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PageGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        SmallRoundAction(
                            isLoading = isPreparing,
                            isActive = isPlaying,
                            tint = PageGold,
                            contentDescription = stringResource(R.string.action_listen_qari),
                            onClick = onPlay,
                            icon = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TalqeenAndAudioDock(
    uiState: LiveCoachUiState,
    onHintWord: () -> Unit,
    onTalqeenListen: () -> Unit,
    onRevealCurrent: () -> Unit,
    onToggleContinuousSurah: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenQariPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isContinuousPlaying = uiState.audioPlayback.isContinuousMode &&
        (uiState.audioPlayback.isPlaying || uiState.audioPlayback.isPreparing)

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp)
    ) {
        if (uiState.isPageHiddenMode && !uiState.isSurahCompleted) {
            DockPillButton(
                label = stringResource(R.string.talqeen_hint_word),
                icon = Icons.Rounded.Lightbulb,
                accent = PageGold,
                onClick = onHintWord,
                testTag = "talqeen_hint_button"
            )
            DockPillButton(
                label = stringResource(R.string.talqeen_listen_next),
                icon = Icons.Rounded.RecordVoiceOver,
                accent = PageEmerald,
                onClick = onTalqeenListen,
                testTag = "talqeen_listen_button"
            )
            DockPillButton(
                label = stringResource(R.string.talqeen_reveal_ayah),
                icon = Icons.Rounded.Visibility,
                accent = PageIvory,
                onClick = onRevealCurrent,
                testTag = "talqeen_reveal_button"
            )
        } else {
            DockPillButton(
                label = if (isContinuousPlaying) stringResource(R.string.talqeen_stop_surah) else stringResource(R.string.talqeen_play_surah),
                icon = if (isContinuousPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                accent = if (isContinuousPlaying) PageCrimson else PageGold,
                onClick = onToggleContinuousSurah,
                testTag = "continuous_play_button"
            )
            DockPillButton(
                label = uiState.selectedQari.shortName,
                icon = Icons.Rounded.Headphones,
                accent = PageEmerald,
                onClick = onOpenQariPicker,
                testTag = "quick_qari_button"
            )
        }

        DockPillButton(
            label = "${stringResource(R.string.talqeen_repeat_loop)} ${uiState.repeatMode.labelArabic}",
            icon = Icons.Rounded.Repeat,
            accent = PageGold,
            onClick = onCycleRepeat,
            testTag = "repeat_mode_button"
        )
    }
}

@Composable
private fun PageModeChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) accent.copy(alpha = 0.20f) else PageGlass,
        border = BorderStroke(1.dp, if (selected) accent.copy(alpha = 0.72f) else PageBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) accent else PageIvory.copy(alpha = 0.72f), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) accent else PageIvory.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun DockPillButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.48f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = PageIvory
            )
        }
    }
}

@Composable
private fun AyahNumberMedallion(number: Int, highlighted: Boolean) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(PageGold.copy(alpha = if (highlighted) 0.28f else 0.12f))
            .border(1.dp, PageGold.copy(alpha = if (highlighted) 0.85f else 0.48f), CircleShape)
    ) {
        Text(
            text = number.toArabicIndicDigits(),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmiriFontFamily, fontSize = 13.sp),
            color = PageGold
        )
    }
}

@Composable
private fun SmallRoundAction(
    isLoading: Boolean,
    isActive: Boolean,
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = if (isActive) 0.24f else 0.10f))
            .border(1.dp, tint.copy(alpha = 0.42f), CircleShape)
            .clickable(onClickLabel = contentDescription, onClick = onClick)
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = tint, strokeWidth = 2.dp, modifier = Modifier.size(15.dp))
        } else {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(17.dp))
        }
    }
}

private fun stripDiacriticsForMatch(input: String): String =
    input.replace(Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]"), "")
        .replace('ٱ', 'ا')
        .trim()
