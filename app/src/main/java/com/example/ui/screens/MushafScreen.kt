package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AyahInfo
import com.example.data.model.QariOption
import com.example.data.model.SurahInfo
import com.example.data.tajweed.ParsedTajweedAyah
import com.example.data.tajweed.TajweedFilterGroup
import com.example.data.tajweed.TajweedRuleType
import com.example.ui.MushafEdition
import com.example.ui.MushafUiState
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import kotlinx.coroutines.launch

private data class MushafPageSlice<T>(
    val pageIndex: Int,
    val items: List<T>,
    val charCount: Int
)

private fun <T> paginateMushafItems(
    items: List<T>,
    maxCharsPerPage: Int = 580,
    maxAyahsPerPage: Int = 12,
    textOf: (T) -> String
): List<MushafPageSlice<T>> {
    if (items.isEmpty()) return emptyList()
    val pages = mutableListOf<MushafPageSlice<T>>()
    var current = mutableListOf<T>()
    var chars = 0

    for (item in items) {
        val len = textOf(item).length.coerceAtLeast(18)
        if (current.isNotEmpty() && (chars + len > maxCharsPerPage || current.size >= maxAyahsPerPage)) {
            pages.add(MushafPageSlice(pages.size, current.toList(), chars))
            current = mutableListOf()
            chars = 0
        }
        current.add(item)
        chars += len
    }
    if (current.isNotEmpty()) {
        pages.add(MushafPageSlice(pages.size, current.toList(), chars))
    }
    return pages
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun MushafScreen(
    uiState: MushafUiState,
    onSelectEdition: (MushafEdition) -> Unit,
    onSelectFilter: (TajweedFilterGroup) -> Unit,
    onToggleInlineLabels: () -> Unit,
    onTogglePaperTheme: () -> Unit,
    onSelectSurah: (SurahInfo, Int) -> Unit,
    onAdjacentSurah: (Int) -> Unit,
    onRetry: () -> Unit,
    onPlayAyah: (Int) -> Unit,
    onToggleContinuousSurah: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSelectQari: (QariOption) -> Unit,
    onAdjustFontSize: (Int) -> Unit,
    onSaveBookmark: (Int, Int) -> Unit,
    onOpenAyahDetails: (ParsedTajweedAyah) -> Unit,
    onDismissAyahDetails: () -> Unit,
    onConsumeJumpEvent: () -> Unit,
    onPracticeInLiveCoach: (SurahInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showPickerSheet by remember { mutableStateOf(false) }
    var pickerInitialTab by remember { mutableIntStateOf(0) }
    var showLegendSheet by remember { mutableStateOf(false) }
    var selectedAyahNumber by remember(uiState.selectedSurahNumber) { mutableStateOf<Int?>(null) }

    val isCream = uiState.isCreamPaper
    val bgTop = if (isCream) Color(0xFFF6ECDA) else Color(0xFF040E0A)
    val bgMid = if (isCream) Color(0xFFEEE0C5) else Color(0xFF0B251B)
    val pagePaper = if (isCream) Color(0xFFFFFCF2) else Color(0xFF0A1D16)
    val frameOuter = if (isCream) Color(0xFFB58C35) else Color(0x99E0BC63)
    val frameInner = if (isCream) Color(0xFFD8BE82) else Color(0x44E0BC63)
    val cardColor = if (isCream) Color(0xFFFFFBF2) else Color(0x1CFFFFFF)
    val borderColor = if (isCream) Color(0xFFD6C39B) else Color(0x32F2E8D0)
    val inkPrimary = if (isCream) Color(0xFF1D241E) else Color(0xFFF6F1E4)
    val inkMuted = if (isCream) Color(0xFF625743) else Color(0xB8F6F1E4)
    val accentGold = if (isCream) Color(0xFF9E7418) else Color(0xFFE0BC63)
    val accentEmerald = if (isCream) Color(0xFF0E6B48) else Color(0xFF47C895)

    // Paginate into real continuous Mushaf pages (صحف / صفحات متصلة)
    val tajweedPages = remember(uiState.tajweedAyahs) {
        paginateMushafItems(uiState.tajweedAyahs, maxCharsPerPage = 560, maxAyahsPerPage = 12) { it.plainText }
    }
    val uthmaniPages = remember(uiState.uthmaniAyahs) {
        paginateMushafItems(uiState.uthmaniAyahs, maxCharsPerPage = 560, maxAyahsPerPage = 12) { it.textUthmani }
    }
    val pageCount = if (uiState.edition == MushafEdition.TAJWEED) {
        tajweedPages.size.coerceAtLeast(1)
    } else {
        uthmaniPages.size.coerceAtLeast(1)
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })

    // Reset page when switching Surah
    LaunchedEffect(uiState.selectedSurahNumber) {
        pagerState.scrollToPage(0)
    }

    // Jump to page containing target ayah
    LaunchedEffect(uiState.jumpToAyahEvent, tajweedPages.size, uthmaniPages.size) {
        val targetAyah = uiState.jumpToAyahEvent ?: return@LaunchedEffect
        val targetPage = if (uiState.edition == MushafEdition.TAJWEED) {
            tajweedPages.indexOfFirst { p -> p.items.any { it.numberInSurah == targetAyah } }
        } else {
            uthmaniPages.indexOfFirst { p -> p.items.any { it.numberInSurah == targetAyah } }
        }
        if (targetPage >= 0 && targetPage < pageCount) {
            pagerState.animateScrollToPage(targetPage)
            selectedAyahNumber = targetAyah
            onConsumeJumpEvent()
        }
    }

    // Auto-turn page during continuous Sheikh playback
    LaunchedEffect(uiState.audioPlayback.playingGlobalAyah) {
        val global = uiState.audioPlayback.playingGlobalAyah ?: return@LaunchedEffect
        val targetPage = if (uiState.edition == MushafEdition.TAJWEED) {
            tajweedPages.indexOfFirst { p -> p.items.any { it.globalNumber == global } }
        } else {
            uthmaniPages.indexOfFirst { p -> p.items.any { it.globalNumber == global } }
        }
        if (targetPage >= 0 && targetPage < pageCount && targetPage != pagerState.currentPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    val copyAyah: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Quran Ayah", text))
        Toast.makeText(context, context.getString(R.string.mushaf_copied_ayah), Toast.LENGTH_SHORT).show()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgMid, bgTop)))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // Top Mushaf Header Bar
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        MushafSmallIconButton(
                            icon = Icons.Rounded.Palette,
                            tint = accentGold,
                            borderColor = borderColor,
                            bgColor = cardColor,
                            contentDescription = stringResource(R.string.mushaf_legend_title),
                            onClick = { showLegendSheet = true },
                            testTag = "mushaf_legend_button"
                        )
                        MushafSmallIconButton(
                            icon = if (isCream) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            tint = accentGold,
                            borderColor = borderColor,
                            bgColor = cardColor,
                            contentDescription = if (isCream) stringResource(R.string.mushaf_paper_dark) else stringResource(R.string.mushaf_paper_cream),
                            onClick = onTogglePaperTheme,
                            testTag = "mushaf_paper_toggle"
                        )
                    }

                    // Centered Surah Selector Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = cardColor,
                        border = BorderStroke(1.dp, accentGold.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("mushaf_surah_header_pill")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = uiState.selectedSurahNumber > 1) { onAdjacentSurah(-1) }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                                    contentDescription = "السورة السابقة",
                                    tint = if (uiState.selectedSurahNumber > 1) accentGold else inkMuted.copy(alpha = 0.35f),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        pickerInitialTab = 0
                                        showPickerSheet = true
                                    }
                                    .padding(horizontal = 6.dp, vertical = 5.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = accentGold, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "سورة ${uiState.selectedSurahNameArabic}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = inkPrimary,
                                    maxLines = 1
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = uiState.selectedSurahNumber < 114) { onAdjacentSurah(+1) }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                                    contentDescription = "السورة التالية",
                                    tint = if (uiState.selectedSurahNumber < 114) accentGold else inkMuted.copy(alpha = 0.35f),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    MushafSmallIconButton(
                        icon = Icons.Rounded.Tune,
                        tint = inkPrimary,
                        borderColor = borderColor,
                        bgColor = cardColor,
                        contentDescription = "القارئ وحجم الخط",
                        onClick = {
                            pickerInitialTab = 1
                            showPickerSheet = true
                        },
                        testTag = "mushaf_settings_button"
                    )
                }

                // Dual Mushaf Switcher + Quick Memorization Shortcut
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MushafEdition.entries.forEach { edition ->
                        val active = uiState.edition == edition
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) accentEmerald.copy(alpha = if (isCream) 0.14f else 0.22f) else cardColor,
                            border = BorderStroke(1.dp, if (active) accentEmerald else borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { onSelectEdition(edition) }
                                .testTag("edition_${edition.name.lowercase()}")
                        ) {
                            Text(
                                text = edition.arabicTitle,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (active) accentEmerald else inkMuted,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentGold.copy(alpha = if (isCream) 0.14f else 0.18f),
                        border = BorderStroke(1.dp, accentGold.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                val surah = uiState.allSurahs.firstOrNull { it.number == uiState.selectedSurahNumber }
                                    ?: SurahInfo(uiState.selectedSurahNumber, "سورة ${uiState.selectedSurahNameArabic}", "", uiState.selectedSurahRevelation, uiState.selectedSurahAyahCount)
                                onPracticeInLiveCoach(surah)
                            }
                            .testTag("mushaf_practice_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null, tint = accentGold, modifier = Modifier.size(14.dp))
                            Text(
                                text = stringResource(R.string.mushaf_practice_recite),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accentGold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Rule Filter Strip (Tajweed Mushaf Edition)
                AnimatedVisibility(visible = uiState.edition == MushafEdition.TAJWEED) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (uiState.showInlineLabels) accentGold.copy(alpha = 0.16f) else cardColor,
                            border = BorderStroke(1.dp, if (uiState.showInlineLabels) accentGold else borderColor),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onToggleInlineLabels() }
                                .testTag("toggle_inline_labels_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(Icons.Rounded.Label, contentDescription = null, tint = if (uiState.showInlineLabels) accentGold else inkMuted, modifier = Modifier.size(14.dp))
                                Text(
                                    text = if (uiState.showInlineLabels) "هامش الأحكام" else "إظهار الهامش",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (uiState.showInlineLabels) accentGold else inkMuted
                                )
                            }
                        }
                        TajweedFilterGroup.entries.forEach { group ->
                            val selected = uiState.selectedFilter == group
                            val chipColor = when (group) {
                                TajweedFilterGroup.ALL -> accentGold
                                TajweedFilterGroup.IDGHAM -> if (isCream) Color(0xFF0E7A56) else Color(0xFF39D99B)
                                TajweedFilterGroup.QALQALAH -> if (isCream) Color(0xFFC81E1E) else Color(0xFFFF6464)
                                TajweedFilterGroup.IKHFA -> if (isCream) Color(0xFF7B1FA2) else Color(0xFFC48CFF)
                                TajweedFilterGroup.IQLAB -> if (isCream) Color(0xFF0077A8) else Color(0xFF4AD9FF)
                                TajweedFilterGroup.GHUNNAH -> if (isCream) Color(0xFFD96400) else Color(0xFFFFAE42)
                                TajweedFilterGroup.MADD -> if (isCream) Color(0xFF2B5FD9) else Color(0xFF7CA7FF)
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) chipColor.copy(alpha = if (isCream) 0.14f else 0.24f) else cardColor,
                                border = BorderStroke(1.dp, if (selected) chipColor else borderColor),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onSelectFilter(group) }
                                    .testTag("filter_${group.name.lowercase()}")
                            ) {
                                Text(
                                    text = group.arabicLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) chipColor else inkMuted,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // REAL SWIPEABLE CONTINUOUS MUSHAF PAGES (صحف متصلة كالمصحف المطبوع)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    uiState.isLoading -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = accentGold, strokeWidth = 2.5.dp)
                            Text(
                                text = stringResource(R.string.mushaf_loading_tajweed),
                                style = MaterialTheme.typography.bodySmall,
                                color = inkMuted
                            )
                        }
                    }

                    !uiState.errorMessage.isNullOrBlank() -> {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = cardColor,
                            border = BorderStroke(1.dp, Color(0x88C02A2A)),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Text(uiState.errorMessage, color = inkPrimary, textAlign = TextAlign.Center)
                                Button(
                                    onClick = onRetry,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = accentEmerald)
                                ) {
                                    Text(stringResource(R.string.mushaf_retry_load), color = Color(0xFFFFFBF2))
                                }
                            }
                        }
                    }

                    else -> {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("mushaf_pages_pager")
                        ) { pageIdx ->
                            val isFirstPage = pageIdx == 0
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                // Illuminated Double-Bordered Mushaf Page Frame
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 720.dp)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(pagePaper)
                                        .border(2.dp, frameOuter, RoundedCornerShape(18.dp))
                                        .padding(5.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(1.dp, frameInner, RoundedCornerShape(14.dp))
                                            .padding(horizontal = 16.dp, vertical = 14.dp)
                                    ) {
                                        // Top Page Meta Header (Surah | Page No | Revelation)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = if (uiState.selectedSurahRevelation == "Medinan") "مدنية" else "مكية",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accentGold
                                            )
                                            Text(
                                                text = "صفحة ${(pageIdx + 1).toArabicIndicDigits()} من ${pageCount.toArabicIndicDigits()}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = inkMuted
                                            )
                                            Text(
                                                text = uiState.edition.arabicTitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accentEmerald
                                            )
                                        }

                                        // Ornamental Surah Header Banner on Page 1
                                        if (isFirstPage) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (isCream) Color(0xFFF3E4C0) else Color(0x22E0BC63)
                                                    )
                                                    .border(1.2.dp, accentGold.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
                                                    .padding(vertical = 8.dp, horizontal = 12.dp)
                                            ) {
                                                Text(
                                                    text = "سُورَةُ ${uiState.selectedSurahNameArabic}",
                                                    style = MaterialTheme.typography.headlineSmall.copy(
                                                        fontFamily = AmiriFontFamily,
                                                        fontSize = 23.sp,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = accentGold
                                                )
                                            }

                                            if (uiState.selectedSurahNumber != 9 && uiState.selectedSurahNumber != 1) {
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Text(
                                                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                                    style = MaterialTheme.typography.headlineSmall.copy(
                                                        fontFamily = AmiriQuranFontFamily,
                                                        fontSize = (uiState.fontSizeSp - 2).coerceAtLeast(22).sp
                                                    ),
                                                    color = inkPrimary,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Continuous Flowing Mushaf Page Paragraph (NOT individual ayah cards!)
                                        if (uiState.edition == MushafEdition.TAJWEED) {
                                            val pageSlice = tajweedPages.getOrNull(pageIdx)
                                            val playingGlobal = uiState.audioPlayback.playingGlobalAyah
                                            val pageAnnotated = remember(
                                                pageSlice,
                                                isCream,
                                                uiState.selectedFilter,
                                                selectedAyahNumber,
                                                playingGlobal
                                            ) {
                                                buildContinuousTajweedPage(
                                                    ayahs = pageSlice?.items.orEmpty(),
                                                    isCreamPaper = isCream,
                                                    filterGroup = uiState.selectedFilter,
                                                    selectedAyahNumber = selectedAyahNumber,
                                                    playingGlobalAyah = playingGlobal
                                                )
                                            }
                                            @Suppress("DEPRECATION")
                                            ClickableText(
                                                text = pageAnnotated,
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontFamily = AmiriQuranFontFamily,
                                                    fontSize = uiState.fontSizeSp.sp,
                                                    lineHeight = (uiState.fontSizeSp * 2.1f).sp,
                                                    textAlign = TextAlign.Justify
                                                ),
                                                onClick = { offset ->
                                                    val tag = pageAnnotated.getStringAnnotations("AYAH", offset, offset).firstOrNull()
                                                    val ayahNum = tag?.item?.toIntOrNull() ?: return@ClickableText
                                                    selectedAyahNumber = ayahNum
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("tajweed_mushaf_page_$pageIdx")
                                            )

                                            if (uiState.isOfflineFallback) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = stringResource(R.string.mushaf_offline_fallback_note),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = accentGold,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        } else {
                                            val pageSlice = uthmaniPages.getOrNull(pageIdx)
                                            val playingGlobal = uiState.audioPlayback.playingGlobalAyah
                                            val pageAnnotated = remember(
                                                pageSlice,
                                                isCream,
                                                selectedAyahNumber,
                                                playingGlobal
                                            ) {
                                                buildContinuousUthmaniPage(
                                                    ayahs = pageSlice?.items.orEmpty(),
                                                    inkPrimary = inkPrimary,
                                                    accentGold = accentGold,
                                                    isCreamPaper = isCream,
                                                    selectedAyahNumber = selectedAyahNumber,
                                                    playingGlobalAyah = playingGlobal
                                                )
                                            }
                                            @Suppress("DEPRECATION")
                                            ClickableText(
                                                text = pageAnnotated,
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontFamily = AmiriQuranFontFamily,
                                                    fontSize = uiState.fontSizeSp.sp,
                                                    lineHeight = (uiState.fontSizeSp * 2.1f).sp,
                                                    textAlign = TextAlign.Justify
                                                ),
                                                onClick = { offset ->
                                                    val tag = pageAnnotated.getStringAnnotations("AYAH", offset, offset).firstOrNull()
                                                    val ayahNum = tag?.item?.toIntOrNull() ?: return@ClickableText
                                                    selectedAyahNumber = ayahNum
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("uthmani_mushaf_page_$pageIdx")
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        // Subtle Page Footer Medallion
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .border(0.9.dp, frameOuter.copy(alpha = 0.7f), RoundedCornerShape(50))
                                                .padding(horizontal = 14.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = (pageIdx + 1).toArabicIndicDigits(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = accentGold
                                            )
                                        }
                                    }
                                }

                                // Quick Action Strip when user taps any Ayah inside the continuous Mushaf page
                                val tappedTajweed = if (uiState.edition == MushafEdition.TAJWEED) {
                                    tajweedPages.getOrNull(pageIdx)?.items?.firstOrNull { it.numberInSurah == selectedAyahNumber }
                                } else null
                                val tappedUthmani = if (uiState.edition == MushafEdition.UTHMANI) {
                                    uthmaniPages.getOrNull(pageIdx)?.items?.firstOrNull { it.numberInSurah == selectedAyahNumber }
                                } else null
                                if (tappedTajweed != null || tappedUthmani != null) {
                                    val ayahNum = tappedTajweed?.numberInSurah ?: tappedUthmani!!.numberInSurah
                                    val globalNum = tappedTajweed?.globalNumber ?: tappedUthmani!!.globalNumber
                                    val plainText = tappedTajweed?.plainText ?: tappedUthmani!!.textUthmani
                                    val isPlayingSel = uiState.audioPlayback.playingGlobalAyah == globalNum &&
                                        (uiState.audioPlayback.isPlaying || uiState.audioPlayback.isPreparing)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = cardColor,
                                        border = BorderStroke(1.dp, accentGold.copy(alpha = 0.72f)),
                                        modifier = Modifier.widthIn(max = 720.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "آية ${ayahNum.toArabicIndicDigits()}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = accentGold
                                            )
                                            if (tappedTajweed != null) {
                                                FooterActionIcon(Icons.Rounded.Info, "شرح أحكام الآية", accentEmerald) {
                                                    onOpenAyahDetails(tappedTajweed)
                                                }
                                            }
                                            FooterActionIcon(Icons.Rounded.Bookmark, "حفظ علامة التوقف", accentGold) {
                                                onSaveBookmark(uiState.selectedSurahNumber, ayahNum)
                                                Toast.makeText(context, context.getString(R.string.mushaf_bookmark_saved), Toast.LENGTH_SHORT).show()
                                            }
                                            FooterActionIcon(Icons.Rounded.ContentCopy, "نسخ الآية", inkMuted) {
                                                copyAyah(plainText)
                                            }
                                            FooterActionIcon(
                                                icon = if (isPlayingSel) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = stringResource(R.string.action_listen_qari),
                                                tint = accentEmerald
                                            ) {
                                                onPlayAyah(globalNum)
                                            }
                                        }
                                    }
                                }

                                // Authentic Margin Guide BELOW the framed page (هامش أحكام الصفحة: إدغام، قلقلة، إخفاء، إقلاب، غنة، مد...)
                                if (uiState.edition == MushafEdition.TAJWEED && uiState.showInlineLabels) {
                                    val pageAyahs = tajweedPages.getOrNull(pageIdx)?.items.orEmpty()
                                    val groupedRules = remember(pageAyahs, uiState.selectedFilter) {
                                        pageAyahs
                                            .flatMap { ayah -> ayah.primaryRuleBadges.map { span -> ayah to span } }
                                            .filter { (_, span) ->
                                                uiState.selectedFilter == TajweedFilterGroup.ALL ||
                                                    span.rule.filterGroup == uiState.selectedFilter
                                            }
                                            .groupBy { (_, span) -> span.rule }
                                    }
                                    if (groupedRules.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = cardColor,
                                            border = BorderStroke(1.dp, borderColor),
                                            modifier = Modifier
                                                .widthIn(max = 720.dp)
                                                .fillMaxWidth()
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.padding(12.dp)
                                            ) {
                                                Text(
                                                    text = "هامش أحكام هذه الصفحة (المس أي كلمة للشرح):",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = accentGold
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    groupedRules.forEach { (rule, entries) ->
                                                        val pigment = if (isCream) rule.paperColor else rule.darkColor
                                                        entries.distinctBy { it.second.wordContext }.take(4).forEach { (ayah, span) ->
                                                            Surface(
                                                                shape = RoundedCornerShape(50),
                                                                color = pigment.copy(alpha = if (isCream) 0.11f else 0.18f),
                                                                border = BorderStroke(0.9.dp, pigment.copy(alpha = 0.5f)),
                                                                modifier = Modifier
                                                                    .minimumInteractiveComponentSize()
                                                                    .clickable { onOpenAyahDetails(ayah) }
                                                            ) {
                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                                ) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(6.dp)
                                                                            .clip(CircleShape)
                                                                            .background(pigment)
                                                                    )
                                                                    Text(
                                                                        text = "${rule.shortBadge}: ${span.wordContext}",
                                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                                            fontWeight = FontWeight.SemiBold,
                                                                            fontSize = 11.sp
                                                                        ),
                                                                        color = pigment
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }
            }

            // Bottom Page Turner + Continuous Sheikh Audio Dock
            val isContinuousPlaying = uiState.audioPlayback.isContinuousMode &&
                (uiState.audioPlayback.isPlaying || uiState.audioPlayback.isPreparing)
            Surface(
                color = if (isCream) Color(0xFFEDE0C4) else Color(0xCC061610),
                border = BorderStroke(1.dp, borderColor),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    if (pageCount > 1) {
                        MushafDockChip(
                            label = "السابقة",
                            icon = Icons.AutoMirrored.Rounded.NavigateBefore,
                            tint = accentGold,
                            textColor = inkPrimary,
                            bgColor = cardColor,
                            onClick = {
                                if (pagerState.currentPage > 0) {
                                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                                }
                            },
                            testTag = "mushaf_prev_page"
                        )
                        MushafDockChip(
                            label = "التالية",
                            icon = Icons.AutoMirrored.Rounded.NavigateNext,
                            tint = accentGold,
                            textColor = inkPrimary,
                            bgColor = cardColor,
                            onClick = {
                                if (pagerState.currentPage < pageCount - 1) {
                                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                                }
                            },
                            testTag = "mushaf_next_page"
                        )
                    }
                    MushafDockChip(
                        label = if (isContinuousPlaying) stringResource(R.string.talqeen_stop_surah) else stringResource(R.string.talqeen_play_surah),
                        icon = if (isContinuousPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        tint = if (isContinuousPlaying) Color(0xFFC02A2A) else accentEmerald,
                        textColor = inkPrimary,
                        bgColor = cardColor,
                        onClick = onToggleContinuousSurah,
                        testTag = "mushaf_continuous_play_button"
                    )
                    MushafDockChip(
                        label = uiState.selectedQari.shortName,
                        icon = Icons.Rounded.Headphones,
                        tint = accentEmerald,
                        textColor = inkPrimary,
                        bgColor = cardColor,
                        onClick = {
                            pickerInitialTab = 1
                            showPickerSheet = true
                        },
                        testTag = "mushaf_qari_button"
                    )
                    MushafDockChip(
                        label = "${stringResource(R.string.talqeen_repeat_loop)} ${uiState.repeatMode.labelArabic}",
                        icon = Icons.Rounded.Repeat,
                        tint = accentGold,
                        textColor = inkPrimary,
                        bgColor = cardColor,
                        onClick = onCycleRepeat,
                        testTag = "mushaf_repeat_button"
                    )
                }
            }
        }
    }

    if (showPickerSheet) {
        MushafSurahPickerSheet(
            uiState = uiState,
            initialTab = pickerInitialTab,
            onDismiss = { showPickerSheet = false },
            onSelectSurah = onSelectSurah,
            onSelectQari = onSelectQari,
            onAdjustFontSize = onAdjustFontSize
        )
    }

    if (showLegendSheet) {
        TajweedLegendSheet(
            isCreamPaper = isCream,
            onDismiss = { showLegendSheet = false }
        )
    }

    uiState.selectedAyahForSheet?.let { ayah ->
        val isPlaying = uiState.audioPlayback.playingGlobalAyah == ayah.globalNumber &&
            (uiState.audioPlayback.isPlaying || uiState.audioPlayback.isPreparing)
        TajweedAyahDetailSheet(
            ayah = ayah,
            surahNameArabic = uiState.selectedSurahNameArabic,
            isPlaying = isPlaying,
            isPreparing = isPlaying && uiState.audioPlayback.isPreparing,
            onDismiss = onDismissAyahDetails,
            onPlayAyah = { onPlayAyah(ayah.globalNumber) },
            onCopyText = copyAyah
        )
    }
}

private fun buildContinuousTajweedPage(
    ayahs: List<ParsedTajweedAyah>,
    isCreamPaper: Boolean,
    filterGroup: TajweedFilterGroup,
    selectedAyahNumber: Int?,
    playingGlobalAyah: Int?
): AnnotatedString = buildAnnotatedString {
    val baseInk = if (isCreamPaper) Color(0xFF1D241E) else Color(0xFFF6F1E4)
    val dimmedInk = if (isCreamPaper) Color(0x451D241E) else Color(0x48F6F1E4)
    val medallionColor = if (isCreamPaper) Color(0xFF9E7418) else Color(0xFFE0BC63)
    val highlightBg = if (isCreamPaper) Color(0x280E6B48) else Color(0x3347C895)
    val playingBg = if (isCreamPaper) Color(0x33C9972C) else Color(0x33E0BC63)

    ayahs.forEachIndexed { idx, ayah ->
        val ayahStart = length
        val isPlaying = playingGlobalAyah != null && ayah.globalNumber == playingGlobalAyah
        val isSelected = selectedAyahNumber == ayah.numberInSurah
        val ayahBg = when {
            isPlaying -> playingBg
            isSelected -> highlightBg
            else -> Color.Transparent
        }

        append(ayah.plainText)
        val ayahTextEnd = length
        addStyle(
            style = SpanStyle(
                color = if (filterGroup == TajweedFilterGroup.ALL) baseInk else dimmedInk,
                background = ayahBg
            ),
            start = ayahStart,
            end = ayahTextEnd
        )

        for (span in ayah.spans) {
            val s = (ayahStart + span.start).coerceIn(ayahStart, ayahTextEnd)
            val e = (ayahStart + span.end).coerceIn(s, ayahTextEnd)
            if (e <= s) continue
            val matches = filterGroup == TajweedFilterGroup.ALL || span.rule.filterGroup == filterGroup
            val pigment = if (isCreamPaper) span.rule.paperColor else span.rule.darkColor
            addStyle(
                style = SpanStyle(
                    color = if (matches) pigment else dimmedInk,
                    background = when {
                        filterGroup != TajweedFilterGroup.ALL && matches -> pigment.copy(alpha = if (isCreamPaper) 0.16f else 0.24f)
                        else -> ayahBg
                    }
                ),
                start = s,
                end = e
            )
        }

        // Inline ornamental Quranic ayah-end medallion (۝١)
        val markerStart = length
        append(" \u06DD${ayah.numberInSurah.toArabicIndicDigits()}")
        addStyle(
            style = SpanStyle(
                color = medallionColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                background = ayahBg
            ),
            start = markerStart,
            end = length
        )

        addStringAnnotation(
            tag = "AYAH",
            annotation = ayah.numberInSurah.toString(),
            start = ayahStart,
            end = length
        )

        if (idx < ayahs.lastIndex) {
            append("  ")
        }
    }
}

private fun buildContinuousUthmaniPage(
    ayahs: List<AyahInfo>,
    inkPrimary: Color,
    accentGold: Color,
    isCreamPaper: Boolean,
    selectedAyahNumber: Int?,
    playingGlobalAyah: Int?
): AnnotatedString = buildAnnotatedString {
    val highlightBg = if (isCreamPaper) Color(0x280E6B48) else Color(0x3347C895)
    val playingBg = if (isCreamPaper) Color(0x33C9972C) else Color(0x33E0BC63)

    ayahs.forEachIndexed { idx, ayah ->
        val start = length
        val isPlaying = playingGlobalAyah != null && ayah.globalNumber == playingGlobalAyah
        val isSelected = selectedAyahNumber == ayah.numberInSurah
        val bg = when {
            isPlaying -> playingBg
            isSelected -> highlightBg
            else -> Color.Transparent
        }

        append(ayah.textUthmani)
        addStyle(SpanStyle(color = inkPrimary, background = bg), start, length)

        val markerStart = length
        append(" \u06DD${ayah.numberInSurah.toArabicIndicDigits()}")
        addStyle(
            SpanStyle(color = accentGold, fontSize = 18.sp, fontWeight = FontWeight.Bold, background = bg),
            markerStart,
            length
        )

        addStringAnnotation(
            tag = "AYAH",
            annotation = ayah.numberInSurah.toString(),
            start = start,
            end = length
        )

        if (idx < ayahs.lastIndex) {
            append("  ")
        }
    }
}

@Composable
private fun FooterActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(CircleShape)
            .clickable(onClickLabel = contentDescription, onClick = onClick)
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun MushafSmallIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    borderColor: Color,
    bgColor: Color,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(onClickLabel = contentDescription, onClick = onClick)
            .testTag(testTag)
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun MushafDockChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    textColor: Color,
    bgColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.50f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = textColor,
                maxLines = 1
            )
        }
    }
}
