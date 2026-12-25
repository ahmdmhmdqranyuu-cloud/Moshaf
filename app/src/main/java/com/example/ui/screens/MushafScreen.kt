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
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.absoluteValue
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
import com.example.data.tajweed.QuranJuzHelper
import com.example.data.tajweed.TajweedFilterGroup
import com.example.data.tajweed.TajweedRuleType
import com.example.ui.MushafEdition
import com.example.ui.MushafUiState
import com.example.ui.components.TajweedMushafPageCard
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
    onAdjacentSurah: (Int, Boolean) -> Unit,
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
    onConsumeJumpToLastPageEvent: () -> Unit,
    onPracticeInLiveCoach: (SurahInfo) -> Unit,
    onOpenTajweedGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showPickerSheet by remember { mutableStateOf(false) }
    var pickerInitialTab by remember { mutableIntStateOf(0) }
    var showLegendSheet by remember { mutableStateOf(false) }
    var selectedAyahNumber by remember(uiState.selectedSurahNumber) { mutableStateOf<Int?>(null) }

    val isCream = uiState.isCreamPaper
    val bgTop = if (isCream) Color(0xFFF3E8CE) else Color(0xFF161510)
    val bgMid = if (isCream) Color(0xFFF3E8CE) else Color(0xFF161510)
    val pagePaper = if (isCream) Color(0xFFF3E8CE) else Color(0xFF161510)
    val frameOuter = if (isCream) Color(0xFFD1BFA0) else Color(0xFF3A3528)
    val frameInner = if (isCream) Color(0xFFD1BFA0) else Color(0xFF3A3528)
    val cardColor = if (isCream) Color(0xFFEBE0C6) else Color(0xFF222018)
    val borderColor = if (isCream) Color(0xFFD1BFA0) else Color(0xFF3A3528)
    val inkPrimary = if (isCream) Color(0xFF1A1610) else Color(0xFFF2EAD8)
    val inkMuted = if (isCream) Color(0xFF6B5D47) else Color(0xFFB5A78C)
    val accentGold = if (isCream) Color(0xFF8C6418) else Color(0xFFE0BC63)
    val accentEmerald = if (isCream) Color(0xFF0F4FA8) else Color(0xFF6BB4FF)

    // Paginate into real continuous Mushaf pages (صحف / صفحات متصلة)
    val tajweedPages = remember(uiState.tajweedAyahs) {
        paginateMushafItems(uiState.tajweedAyahs, maxCharsPerPage = 440, maxAyahsPerPage = 12) { it.plainText }
    }
    val uthmaniPages = remember(uiState.uthmaniAyahs) {
        paginateMushafItems(uiState.uthmaniAyahs, maxCharsPerPage = 540, maxAyahsPerPage = 12) { it.textUthmani }
    }
    val pageCount = if (uiState.edition == MushafEdition.TAJWEED) {
        tajweedPages.size.coerceAtLeast(1)
    } else {
        uthmaniPages.size.coerceAtLeast(1)
    }

    // Seamless cross-Surah swipe paging (swipe right/left even on 1-page Surahs like Al-Fatihah!)
    val hasPrevSurah = uiState.selectedSurahNumber > 1
    val hasNextSurah = uiState.selectedSurahNumber < 114
    val prevOffset = if (hasPrevSurah) 1 else 0
    val totalPagerCount = prevOffset + pageCount + (if (hasNextSurah) 1 else 0)
    val prevSurahMeta = remember(uiState.allSurahs, uiState.selectedSurahNumber) {
        uiState.allSurahs.firstOrNull { it.number == uiState.selectedSurahNumber - 1 }
    }
    val nextSurahMeta = remember(uiState.allSurahs, uiState.selectedSurahNumber) {
        uiState.allSurahs.firstOrNull { it.number == uiState.selectedSurahNumber + 1 }
    }

    val pagerState = rememberPagerState(
        initialPage = prevOffset.coerceIn(0, (totalPagerCount - 1).coerceAtLeast(0)),
        pageCount = { totalPagerCount }
    )
    var isPagerAligned by remember(uiState.selectedSurahNumber, uiState.isLoading, uiState.edition, pageCount) {
        mutableStateOf(false)
    }
    var surahSwitchDispatched by remember(uiState.selectedSurahNumber, uiState.isLoading) { mutableStateOf(false) }

    // Align pager to page 1 (or last page when swiping backward from next Surah)
    LaunchedEffect(uiState.selectedSurahNumber, uiState.isLoading, uiState.edition, pageCount, uiState.jumpToLastPageEvent) {
        if (!uiState.isLoading) {
            val target = if (uiState.jumpToLastPageEvent) {
                (prevOffset + pageCount - 1).coerceIn(0, totalPagerCount - 1)
            } else {
                prevOffset.coerceIn(0, totalPagerCount - 1)
            }
            if (pagerState.currentPage != target) {
                pagerState.scrollToPage(target)
            }
            if (uiState.jumpToLastPageEvent) {
                onConsumeJumpToLastPageEvent()
            }
            isPagerAligned = true
        }
    }

    // Trigger adjacent Surah when user drags & settles onto a cross-Surah edge page
    LaunchedEffect(pagerState.settledPage, isPagerAligned, uiState.selectedSurahNumber, uiState.isLoading, pageCount) {
        if (!isPagerAligned || uiState.isLoading || surahSwitchDispatched) return@LaunchedEffect
        val settled = pagerState.settledPage
        if (hasPrevSurah && settled == 0) {
            surahSwitchDispatched = true
            onAdjacentSurah(-1, true)
        } else if (hasNextSurah && settled == prevOffset + pageCount) {
            surahSwitchDispatched = true
            onAdjacentSurah(+1, false)
        }
    }

    val currentContentPage = (pagerState.currentPage - prevOffset).coerceIn(0, (pageCount - 1).coerceAtLeast(0))
    val currentFirstAyah = if (uiState.edition == MushafEdition.TAJWEED) {
        tajweedPages.getOrNull(currentContentPage)?.items?.firstOrNull()?.numberInSurah ?: 1
    } else {
        uthmaniPages.getOrNull(currentContentPage)?.items?.firstOrNull()?.numberInSurah ?: 1
    }
    val currentJuz = remember(uiState.selectedSurahNumber, currentFirstAyah) {
        QuranJuzHelper.getJuzFor(uiState.selectedSurahNumber, currentFirstAyah)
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
            pagerState.animateScrollToPage(prevOffset + targetPage)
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
        val pagerTarget = prevOffset + targetPage
        if (targetPage >= 0 && targetPage < pageCount && pagerTarget != pagerState.currentPage) {
            pagerState.animateScrollToPage(pagerTarget)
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
                            onClick = onOpenTajweedGuide,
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

                    // Centered Surah Selector Pill (arrow-free; swipe page to flip across Surahs)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = cardColor,
                        border = BorderStroke(1.dp, accentGold.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                pickerInitialTab = 0
                                showPickerSheet = true
                            }
                            .testTag("mushaf_surah_header_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = accentGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "سورة ${uiState.selectedSurahNameArabic}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = inkPrimary,
                                maxLines = 1
                            )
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
                                    text = if (uiState.showInlineLabels) "إخفاء الشرح" else "شرح الآيات",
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
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            HorizontalPager(
                                state = pagerState,
                                beyondViewportPageCount = 1,
                                pageSpacing = 12.dp,
                                userScrollEnabled = true,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("mushaf_pages_pager")
                            ) { pagerIdx ->
                                val isPrevSentinel = hasPrevSurah && pagerIdx == 0
                                val isNextSentinel = hasNextSurah && pagerIdx == prevOffset + pageCount
                                val pageOffset = pagerState.getOffsetDistanceInPages(pagerIdx).absoluteValue.coerceIn(0f, 1f)

                                if (isPrevSentinel || isNextSentinel) {
                                    val targetMeta = if (isPrevSentinel) prevSurahMeta else nextSurahMeta
                                    val cleanName = targetMeta?.nameArabic
                                        ?.removePrefix("سُورَةُ ")?.removePrefix("سورة ")?.trim()
                                        ?: if (isPrevSentinel) "السورة السابقة" else "السورة التالية"
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isCream) Color(0xFFE9DAC0) else Color(0xFF222018),
                                            border = BorderStroke(1.dp, borderColor)
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp)
                                            ) {
                                                Text(
                                                    text = if (isPrevSentinel) "السورة السابقة" else "السورة التالية",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = accentGold
                                                )
                                                Text(
                                                    text = "سُورَةُ $cleanName",
                                                    style = MaterialTheme.typography.headlineSmall.copy(
                                                        fontFamily = AmiriFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 26.sp
                                                    ),
                                                    color = inkPrimary
                                                )
                                            }
                                        }
                                    }
                                    return@HorizontalPager
                                }

                                val pageIdx = (pagerIdx - prevOffset).coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                                val isFirstPage = pageIdx == 0
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            val scale = 1f - (pageOffset * 0.04f)
                                            scaleX = scale
                                            scaleY = scale
                                            alpha = 1f - (pageOffset * 0.22f)
                                        }
                                        .verticalScroll(rememberScrollState())
                                        .padding(
                                            horizontal = if (uiState.edition == MushafEdition.TAJWEED) 0.dp else 8.dp,
                                            vertical = if (uiState.edition == MushafEdition.TAJWEED) 0.dp else 6.dp
                                        )
                                ) {
                                    if (uiState.edition == MushafEdition.TAJWEED) {
                                        val pageSlice = tajweedPages.getOrNull(pageIdx)
                                        TajweedMushafPageCard(
                                            surahNumber = uiState.selectedSurahNumber,
                                            surahNameArabic = uiState.selectedSurahNameArabic,
                                            surahRevelation = uiState.selectedSurahRevelation,
                                            pageIndex = pageIdx,
                                            pageCount = pageCount,
                                            ayahs = pageSlice?.items.orEmpty(),
                                            tafsirMuyassar = uiState.tafsirMuyassar,
                                            isCreamPaper = isCream,
                                            showMargin = uiState.showInlineLabels,
                                            filterGroup = uiState.selectedFilter,
                                            fontSizeSp = uiState.fontSizeSp,
                                            selectedAyahNumber = selectedAyahNumber,
                                            playingGlobalAyah = uiState.audioPlayback.playingGlobalAyah,
                                            isOfflineFallback = uiState.isOfflineFallback,
                                            onSelectAyah = { ayahNum -> selectedAyahNumber = ayahNum },
                                            onOpenAyahDetails = onOpenAyahDetails,
                                            modifier = Modifier.widthIn(max = 760.dp)
                                        )
                                    } else {
                                        // Illuminated Double-Bordered Uthmani Mushaf Page Frame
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
                                                        lineHeight = (uiState.fontSizeSp * 2.05f).sp,
                                                        textAlign = TextAlign.Start,
                                                        letterSpacing = 0.sp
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

                                                Spacer(modifier = Modifier.height(10.dp))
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
                                    }

                                    // Quick Action Strip when user taps any word/ayah inside the Mushaf page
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
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Page Turner + Continuous Sheikh Audio Dock
            val isContinuousPlaying = uiState.audioPlayback.isContinuousMode &&
                (uiState.audioPlayback.isPlaying || uiState.audioPlayback.isPreparing)
            Surface(
                color = if (isCream) Color(0xFFE9DAC0) else Color(0xFF1F1D16),
                border = BorderStroke(1.dp, borderColor),
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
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
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentGold.copy(alpha = if (isCream) 0.14f else 0.20f),
                        border = BorderStroke(1.dp, accentGold.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("mushaf_page_indicator")
                    ) {
                        Text(
                            text = "ج ${currentJuz.toArabicIndicDigits()} • ص ${(currentContentPage + 1).toArabicIndicDigits()}/${pageCount.toArabicIndicDigits()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = inkPrimary,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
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
        append("\u00A0\u06DD${ayah.numberInSurah.toArabicIndicDigits()}")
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
            append(" ")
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
