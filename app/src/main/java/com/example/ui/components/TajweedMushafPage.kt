package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.tajweed.ParsedTajweedAyah
import com.example.data.tajweed.TajweedFilterGroup
import com.example.data.tajweed.TajweedRuleType
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.IbmPlexArabicFontFamily
import com.example.ui.theme.NotoNaskhArabicFontFamily
import kotlin.math.abs
import kotlin.math.roundToInt

private data class PrintedMushafPalette(
    val outerBeige: Color,
    val outerEdge: Color,
    val innerBlueTop: Color,
    val innerBlueBottom: Color,
    val tileTeal: Color,
    val tileTerracotta: Color,
    val tileCream: Color,
    val tileGold: Color,
    val cartoucheBg: Color,
    val cartoucheBorder: Color,
    val inkMain: Color,
    val inkDimmed: Color,
    val marginHeading: Color,
    val marginBody: Color,
    val marginDivider: Color,
    val selectedBg: Color,
    val playingBg: Color,
    val medallionColor: Color,
    val badgeSurfaceLight: Color
)

private fun printedPalette(isCreamPaper: Boolean): PrintedMushafPalette =
    if (isCreamPaper) {
        PrintedMushafPalette(
            outerBeige = Color(0xFFE8DBC4),
            outerEdge = Color(0xFFCBB692),
            innerBlueTop = Color(0xFFDDEDF6),
            innerBlueBottom = Color(0xFFD2E4EF),
            tileTeal = Color(0xFF1F7D8E),
            tileTerracotta = Color(0xFFB54F38),
            tileCream = Color(0xFFF6EFE2),
            tileGold = Color(0xFFC69C48),
            cartoucheBg = Color(0xFFF3EEE3),
            cartoucheBorder = Color(0xFF2E6B75),
            inkMain = Color(0xFF0E1418),
            inkDimmed = Color(0x3F0E1418),
            marginHeading = Color(0xFFA6372D),
            marginBody = Color(0xFF2D241A),
            marginDivider = Color(0xFFAE4638),
            selectedBg = Color(0x281F7D8E),
            playingBg = Color(0x36C69C48),
            medallionColor = Color(0xFF196674),
            badgeSurfaceLight = Color(0xD4E8F3F9)
        )
    } else {
        PrintedMushafPalette(
            outerBeige = Color(0xFF0A1713),
            outerEdge = Color(0xFF26473C),
            innerBlueTop = Color(0xFF112530),
            innerBlueBottom = Color(0xFF0C1C26),
            tileTeal = Color(0xFF2E95A6),
            tileTerracotta = Color(0xFFB85C46),
            tileCream = Color(0xFF1C3540),
            tileGold = Color(0xFFD9B25B),
            cartoucheBg = Color(0xFF162C36),
            cartoucheBorder = Color(0xFFD9B25B),
            inkMain = Color(0xFFF4EFE2),
            inkDimmed = Color(0x45F4EFE2),
            marginHeading = Color(0xFFE88C7A),
            marginBody = Color(0xFFD9D1C0),
            marginDivider = Color(0x99D9B25B),
            selectedBg = Color(0x3A2E95A6),
            playingBg = Color(0x3ED9B25B),
            medallionColor = Color(0xFFE0BC63),
            badgeSurfaceLight = Color(0xCC0E222C)
        )
    }

private data class LetterRuleMark(
    val anchorIndex: Int,
    val label: String,
    val filterGroup: TajweedFilterGroup?,
    val paperColor: Color,
    val darkColor: Color,
    val priority: Int
)

private data class BuiltContinuousPage(
    val text: AnnotatedString,
    val marks: List<LetterRuleMark>
)

private data class PlacedLetterBadge(
    val xPx: Float,
    val yPx: Float,
    val widthPx: Float,
    val anchorXPx: Float,
    val dotYPx: Float,
    val mark: LetterRuleMark
)

private fun shortLetterLabel(rule: TajweedRuleType): String = when (rule) {
    TajweedRuleType.QALQALAH -> "قلقلة"
    TajweedRuleType.IDGHAM_WITH_GHUNNAH -> "إدغام بغنة"
    TajweedRuleType.IDGHAM_WITHOUT_GHUNNAH -> "إدغام بلا غنة"
    TajweedRuleType.IDGHAM_SHAFAWI -> "إدغام شفوي"
    TajweedRuleType.IDGHAM_MUTAJANISAYN -> "إدغام"
    TajweedRuleType.IKHFA -> "إخفاء"
    TajweedRuleType.IKHFA_SHAFAWI -> "إخفاء شفوي"
    TajweedRuleType.IQLAB -> "إقلاب"
    TajweedRuleType.GHUNNAH -> "غنة"
    TajweedRuleType.MADD_NORMAL -> "مد"
    TajweedRuleType.MADD_PERMISSIBLE -> "مد جائز"
    TajweedRuleType.MADD_OBLIGATORY -> "مد متصل"
    TajweedRuleType.MADD_LAZIM -> "مد لازم"
    else -> ""
}

private fun rulePriority(rule: TajweedRuleType): Int = when (rule) {
    TajweedRuleType.QALQALAH,
    TajweedRuleType.IQLAB,
    TajweedRuleType.IDGHAM_WITH_GHUNNAH,
    TajweedRuleType.IDGHAM_WITHOUT_GHUNNAH,
    TajweedRuleType.IDGHAM_SHAFAWI,
    TajweedRuleType.IKHFA,
    TajweedRuleType.IKHFA_SHAFAWI -> 4
    TajweedRuleType.GHUNNAH,
    TajweedRuleType.MADD_LAZIM,
    TajweedRuleType.MADD_OBLIGATORY,
    TajweedRuleType.IDGHAM_MUTAJANISAYN -> 3
    TajweedRuleType.MADD_PERMISSIBLE -> 2
    TajweedRuleType.MADD_NORMAL -> 1
    else -> 0
}

private fun isBaseArabicChar(ch: Char): Boolean = ch in '\u0621'..'\u064A' || ch == 'ٱ'

private val QALQALAH_LETTERS = setOf('ق', 'ط', 'ب', 'ج', 'د')
private val MADD_CHARS = setOf('ا', 'و', 'ي', 'ى', '\u0670', '\u06E5', '\u06E6')
private val THROAT_LETTERS = setOf('ء', 'أ', 'إ', 'آ', 'ؤ', 'ئ', 'ه', 'ع', 'ح', 'غ', 'خ')

/**
 * Picks the exact ruled Arabic letter inside a Tajweed span:
 * - For Noon/Meem Sakinah rules (idgham, ikhfa, iqlab), anchors on the ن or م (or ل for lam-into-raa).
 * - For Qalqalah, anchors on ق ط ب ج د.
 * - For Ghunnah, anchors on ن or م.
 * - For Madd, anchors on the madd letter itself.
 */
private fun findTargetBaseCharIndex(text: String, start: Int, end: Int, rule: TajweedRuleType): Int {
    val safeStart = start.coerceIn(0, (text.length - 1).coerceAtLeast(0))
    val safeEnd = end.coerceIn(safeStart + 1, text.length)
    when (rule) {
        TajweedRuleType.IDGHAM_WITH_GHUNNAH,
        TajweedRuleType.IDGHAM_WITHOUT_GHUNNAH,
        TajweedRuleType.IDGHAM_SHAFAWI,
        TajweedRuleType.IKHFA,
        TajweedRuleType.IKHFA_SHAFAWI,
        TajweedRuleType.IQLAB,
        TajweedRuleType.GHUNNAH -> {
            for (i in safeStart until safeEnd) {
                if (text[i] == 'ن' || text[i] == 'م') return i
            }
        }
        TajweedRuleType.IDGHAM_MUTAJANISAYN -> {
            for (i in safeStart until safeEnd) {
                if (isBaseArabicChar(text[i])) return i
            }
        }
        TajweedRuleType.QALQALAH -> {
            for (i in safeStart until safeEnd) {
                if (text[i] in QALQALAH_LETTERS) return i
            }
        }
        TajweedRuleType.MADD_NORMAL,
        TajweedRuleType.MADD_PERMISSIBLE,
        TajweedRuleType.MADD_OBLIGATORY,
        TajweedRuleType.MADD_LAZIM -> {
            for (i in safeStart until safeEnd) {
                if (text[i] in MADD_CHARS) return i
            }
        }
        else -> Unit
    }
    for (i in safeStart until safeEnd) {
        if (isBaseArabicChar(text[i])) return i
    }
    return safeStart
}

private fun buildContinuousTajweedPageWithMarks(
    ayahs: List<ParsedTajweedAyah>,
    isCreamPaper: Boolean,
    filterGroup: TajweedFilterGroup,
    selectedAyahNumber: Int?,
    playingGlobalAyah: Int?,
    palette: PrintedMushafPalette
): BuiltContinuousPage {
    val marks = mutableListOf<LetterRuleMark>()
    val annotated = buildAnnotatedString {
        ayahs.forEachIndexed { idx, ayah ->
            val ayahStart = length
            val isPlaying = playingGlobalAyah != null && ayah.globalNumber == playingGlobalAyah
            val isSelected = selectedAyahNumber == ayah.numberInSurah
            val ayahBg = when {
                isPlaying -> palette.playingBg
                isSelected -> palette.selectedBg
                else -> Color.Transparent
            }

            append(ayah.plainText)
            val ayahTextEnd = length
            addStyle(
                style = SpanStyle(
                    color = if (filterGroup == TajweedFilterGroup.ALL) palette.inkMain else palette.inkDimmed,
                    background = ayahBg
                ),
                start = ayahStart,
                end = ayahTextEnd
            )

            // Color exact ruled letters using canonical TajweedRuleType colors & attach letter-anchored labels
            for (span in ayah.spans) {
                val s = (ayahStart + span.start).coerceIn(ayahStart, ayahTextEnd)
                val e = (ayahStart + span.end).coerceIn(s, ayahTextEnd)
                if (e <= s) continue

                val matches = filterGroup == TajweedFilterGroup.ALL || span.rule.filterGroup == filterGroup
                val pigment = if (isCreamPaper) span.rule.paperColor else span.rule.darkColor
                val letterWash = when {
                    !matches -> ayahBg
                    !span.rule.isSecondaryVisual && isCreamPaper -> pigment.copy(alpha = 0.14f)
                    !span.rule.isSecondaryVisual && !isCreamPaper -> pigment.copy(alpha = 0.24f)
                    else -> ayahBg
                }

                addStyle(
                    style = SpanStyle(
                        color = if (matches) pigment else palette.inkDimmed,
                        background = letterWash
                    ),
                    start = s,
                    end = e
                )

                if (!span.rule.isSecondaryVisual && matches) {
                    val labelText = shortLetterLabel(span.rule)
                    if (labelText.isNotEmpty()) {
                        val anchor = findTargetBaseCharIndex(ayah.plainText, span.start, span.end, span.rule) + ayahStart
                        marks.add(
                            LetterRuleMark(
                                anchorIndex = anchor,
                                label = labelText,
                                filterGroup = span.rule.filterGroup,
                                paperColor = span.rule.paperColor,
                                darkColor = span.rule.darkColor,
                                priority = rulePriority(span.rule)
                            )
                        )
                    }
                }
            }

            // Bonus Tafkheem al-Laam on exact lam letter in "الله" when preceded by fathah/dammah
            if (filterGroup == TajweedFilterGroup.ALL) {
                val allahMatches = Regex("ٱ?لل[ًٌََُّ]*ه[َُِْ]*").findAll(ayah.plainText)
                for (m in allahMatches) {
                    val mStart = m.range.first
                    val prevText = ayah.plainText.substring(0, mStart).trimEnd()
                    val lastVowel = prevText.lastOrNull {
                        it in listOf('\u064E', '\u064B', '\u064F', '\u064C', '\u0650', '\u064D')
                    }
                    if (lastVowel == '\u064E' || lastVowel == '\u064B' || lastVowel == '\u064F' || lastVowel == '\u064C') {
                        val lamIdx = ayah.plainText.indexOf('ل', mStart).takeIf { it >= 0 } ?: mStart
                        marks.add(
                            LetterRuleMark(
                                anchorIndex = ayahStart + lamIdx,
                                label = "تفخيم اللام",
                                filterGroup = null,
                                paperColor = Color(0xFF9A2140),
                                darkColor = Color(0xFFFF8AA1),
                                priority = 2
                            )
                        )
                    }
                }

                // Bonus Izhar detection (noon sakinah / tanween before throat letter)
                val wordMatches = Regex("\\S+").findAll(ayah.plainText).toList()
                for (wIdx in 0 until wordMatches.lastIndex) {
                    val wMatch = wordMatches[wIdx]
                    val nextWord = wordMatches[wIdx + 1].value
                    val nextFirst = nextWord.firstOrNull { isBaseArabicChar(it) } ?: continue
                    if (nextFirst !in THROAT_LETTERS) continue
                    val w = wMatch.value
                    val wStart = wMatch.range.first
                    val hasTanween = w.any { it == '\u064B' || it == '\u064C' || it == '\u064D' }
                    val noonPos = w.indexOfLast { it == 'ن' }
                    val hasNoonSakinah = noonPos >= 0 && noonPos >= w.length - 3 &&
                        (w.substring(noonPos).any { it == '\u0652' || it == '\u06E1' } ||
                            w.substring(noonPos + 1).none { it in listOf('\u064E', '\u064F', '\u0650', '\u0651') })
                    if (hasTanween || hasNoonSakinah) {
                        val localIdx = if (hasNoonSakinah && noonPos >= 0) wStart + noonPos else wMatch.range.last
                        val globalAnchor = ayahStart + localIdx
                        if (marks.none { abs(it.anchorIndex - globalAnchor) <= 2 && it.priority >= 3 }) {
                            marks.add(
                                LetterRuleMark(
                                    anchorIndex = globalAnchor,
                                    label = "إظهار",
                                    filterGroup = null,
                                    paperColor = Color(0xFF475C41),
                                    darkColor = Color(0xFFB5CCA8),
                                    priority = 2
                                )
                            )
                        }
                    }
                }
            }

            // Compact inline Quranic ayah-end medallion directly touching its ayah (zero extra gap)
            val markerStart = length
            append("\u00A0\u06DD${ayah.numberInSurah.toArabicIndicDigits()}")
            addStyle(
                style = SpanStyle(
                    color = palette.medallionColor,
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

            // Single natural space between ayahs (zero artificial gaps)
            if (idx < ayahs.lastIndex) {
                append(" ")
            }
        }
    }

    return BuiltContinuousPage(text = annotated, marks = marks)
}

@Composable
fun TajweedMushafPageCard(
    surahNumber: Int,
    surahNameArabic: String,
    surahRevelation: String,
    pageIndex: Int,
    pageCount: Int,
    ayahs: List<ParsedTajweedAyah>,
    tafsirMuyassar: Map<Int, String>,
    isCreamPaper: Boolean,
    showMargin: Boolean,
    filterGroup: TajweedFilterGroup,
    fontSizeSp: Int,
    selectedAyahNumber: Int?,
    playingGlobalAyah: Int?,
    isOfflineFallback: Boolean,
    onSelectAyah: (Int) -> Unit,
    onOpenAyahDetails: (ParsedTajweedAyah) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(isCreamPaper) { printedPalette(isCreamPaper) }
    val density = LocalDensity.current

    val builtPage = remember(ayahs, isCreamPaper, filterGroup, selectedAyahNumber, playingGlobalAyah, palette) {
        buildContinuousTajweedPageWithMarks(
            ayahs = ayahs,
            isCreamPaper = isCreamPaper,
            filterGroup = filterGroup,
            selectedAyahNumber = selectedAyahNumber,
            playingGlobalAyah = playingGlobalAyah,
            palette = palette
        )
    }

    var textLayoutResult by remember(builtPage.text) { mutableStateOf<TextLayoutResult?>(null) }

    val marginRuleEntries = remember(ayahs, filterGroup) {
        ayahs.flatMap { ayah ->
            ayah.primaryRuleBadges
                .filter { span -> filterGroup == TajweedFilterGroup.ALL || span.rule.filterGroup == filterGroup }
                .distinctBy { it.wordContext }
                .take(2)
                .map { span -> Triple(ayah, span.wordContext, span.rule) }
        }.take(6)
    }

    val marginTafsirEntries = remember(ayahs, tafsirMuyassar, selectedAyahNumber) {
        if (tafsirMuyassar.isEmpty()) return@remember emptyList()
        val ordered = if (selectedAyahNumber != null && ayahs.any { it.numberInSurah == selectedAyahNumber }) {
            ayahs.filter { it.numberInSurah >= selectedAyahNumber } + ayahs.filter { it.numberInSurah < selectedAyahNumber }
        } else {
            ayahs
        }
        ordered.mapNotNull { ayah ->
            val text = tafsirMuyassar[ayah.numberInSurah]?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            ayah to text
        }.take(4)
    }

    val isFirstPage = pageIndex == 0

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.outerBeige)
                .border(1.dp, palette.outerEdge, RoundedCornerShape(12.dp))
                .padding(horizontal = 5.dp, vertical = 7.dp)
                .testTag("tajweed_printed_page_$pageIndex")
        ) {
            val marginWidth: Dp = when {
                !showMargin -> 0.dp
                maxWidth >= 600.dp -> 120.dp
                maxWidth >= 410.dp -> 84.dp
                else -> 72.dp
            }

            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                // RIGHT: Ornate Framed Sky-Blue Quran Text Panel
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .drawBehind {
                            drawOrnateMushafFrame(palette)
                        }
                        .padding(horizontal = 13.dp, vertical = 12.dp)
                ) {
                    if (isFirstPage) {
                        SurahCartoucheHeader(
                            title = "سُورَةُ $surahNameArabic",
                            palette = palette
                        )
                        if (surahNumber != 1 && surahNumber != 9) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = AmiriQuranFontFamily,
                                    fontSize = (fontSizeSp - 5).coerceIn(19, 28).sp,
                                    lineHeight = (fontSizeSp + 6).sp
                                ),
                                color = palette.inkMain,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "سُورَةُ $surahNameArabic",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = palette.cartoucheBorder
                            )
                            Text(
                                text = if (surahRevelation == "Medinan") "مدنية" else "مكية",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CairoFontFamily,
                                    fontSize = 10.sp
                                ),
                                color = palette.marginHeading
                            )
                        }
                        HorizontalDivider(
                            color = palette.tileTeal.copy(alpha = 0.25f),
                            thickness = 0.8.dp,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Generous interlinear space with authentic printed-Mushaf calligraphic rule annotations
                    val lineHeightRatio = 2.86f
                    val badgeFontSp = if (fontSizeSp >= 30) 11.2f else 10.2f
                    val textMeasurer = rememberTextMeasurer()
                    val labelTextStyle = remember(badgeFontSp) {
                        TextStyle(
                            fontFamily = NotoNaskhArabicFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = badgeFontSp.sp,
                            lineHeight = (badgeFontSp + 3f).sp,
                            textDirection = TextDirection.Rtl,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        )
                    }
                    val badgeHPaddingPx = with(density) { 4.dp.toPx() }
                    val badgeVPaddingPx = with(density) { 1.dp.toPx() }
                    val badgeHeightPx = with(density) { (badgeFontSp + 4.5f).dp.toPx() }
                    val tierStepPx = with(density) { (badgeFontSp + 5.5f).dp.toPx() }
                    val minGapPx = with(density) { 2.5.dp.toPx() }

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val containerWidthPx = with(density) { maxWidth.toPx() }

                        val placedBadges = remember(
                            textLayoutResult,
                            builtPage.marks,
                            containerWidthPx,
                            labelTextStyle,
                            fontSizeSp
                        ) {
                            val layout = textLayoutResult ?: return@remember emptyList()
                            if (layout.lineCount == 0 || builtPage.text.isEmpty() || containerWidthPx <= 1f) {
                                return@remember emptyList()
                            }

                            val widthCache = HashMap<String, Float>()
                            fun measuredWidthPx(label: String): Float = widthCache.getOrPut(label) {
                                textMeasurer.measure(text = label, style = labelTextStyle, maxLines = 1).size.width +
                                    badgeHPaddingPx * 2f
                            }

                            val byLine = builtPage.marks
                                .distinctBy { "${it.anchorIndex}:${it.label}" }
                                .mapNotNull { mark ->
                                    val idx = mark.anchorIndex.coerceIn(0, builtPage.text.length - 1)
                                    val line = runCatching { layout.getLineForOffset(idx) }.getOrNull()
                                        ?: return@mapNotNull null
                                    val bbox = runCatching { layout.getBoundingBox(idx) }.getOrNull()
                                        ?: return@mapNotNull null
                                    val lineTop = layout.getLineTop(line)
                                    val lineBaseline = layout.getLineBaseline(line)
                                    val anchorX = if (bbox.width > 0.5f) {
                                        (bbox.left + bbox.right) / 2f
                                    } else {
                                        runCatching { layout.getHorizontalPosition(idx, usePrimaryDirection = true) }
                                            .getOrDefault(bbox.left)
                                    }
                                    Triple(line, Triple(anchorX, lineTop, lineBaseline), mark)
                                }
                                .groupBy { it.first }

                            val result = mutableListOf<PlacedLetterBadge>()
                            val nudgeCandidates = listOf(0f, -9f, 9f, -18f, 18f).map { with(density) { it.dp.toPx() } }

                            byLine.forEach { (_, items) ->
                                val sorted = items.sortedWith(
                                    compareByDescending<Triple<Int, Triple<Float, Float, Float>, LetterRuleMark>> {
                                        it.third.priority
                                    }.thenBy { it.second.first }
                                )

                                // Three staggered tiers above each line so every rule displays cleanly without overlap
                                val lanes = List(3) { mutableListOf<Pair<Float, Float>>() }

                                for ((_, posTriple, mark) in sorted) {
                                    val (rawAnchorX, lineTop, lineBaseline) = posTriple
                                    val w = measuredWidthPx(mark.label)
                                    val anchorX = rawAnchorX.coerceIn(3f, (containerWidthPx - 3f).coerceAtLeast(3f))

                                    val glyphTopY = (lineBaseline - with(density) { (fontSizeSp * 0.78f).dp.toPx() })
                                        .coerceAtLeast(lineTop + badgeHeightPx + with(density) { 4.dp.toPx() })
                                    val dotY = (glyphTopY - with(density) { 2.dp.toPx() })
                                        .coerceAtLeast(lineTop + badgeHeightPx)

                                    var placed = false
                                    outerLoop@ for (laneIdx in lanes.indices) {
                                        val lane = lanes[laneIdx]
                                        val laneY = (glyphTopY - with(density) { 5.dp.toPx() } - badgeHeightPx - (laneIdx * tierStepPx))
                                            .coerceAtLeast(lineTop + with(density) { 0.5.dp.toPx() })

                                        for (nudge in nudgeCandidates) {
                                            val candidateX = (anchorX + nudge - w / 2f)
                                                .coerceIn(0f, (containerWidthPx - w).coerceAtLeast(0f))
                                            val collides = lane.any { (l, r) ->
                                                candidateX < r + minGapPx && (candidateX + w) > l - minGapPx
                                            }
                                            if (!collides) {
                                                lane.add(candidateX to (candidateX + w))
                                                result.add(
                                                    PlacedLetterBadge(
                                                        xPx = candidateX,
                                                        yPx = laneY,
                                                        widthPx = w,
                                                        anchorXPx = anchorX,
                                                        dotYPx = dotY,
                                                        mark = mark
                                                    )
                                                )
                                                placed = true
                                                break@outerLoop
                                            }
                                        }
                                    }
                                    if (!placed && mark.priority >= 4) {
                                        val fallbackX = (anchorX - w / 2f)
                                            .coerceIn(0f, (containerWidthPx - w).coerceAtLeast(0f))
                                        val fallbackY = (lineTop + with(density) { 0.5.dp.toPx() })
                                        result.add(
                                            PlacedLetterBadge(
                                                xPx = fallbackX,
                                                yPx = fallbackY,
                                                widthPx = w,
                                                anchorXPx = anchorX,
                                                dotYPx = dotY,
                                                mark = mark
                                            )
                                        )
                                    }
                                }
                            }
                            result
                        }

                        Box(modifier = Modifier.fillMaxWidth()) {
                            // 1. Natural flush-right Arabic Quran text (ZERO stretched justification gaps)
                            Text(
                                text = builtPage.text,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = AmiriQuranFontFamily,
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * lineHeightRatio).sp,
                                    textAlign = TextAlign.Start,
                                    textDirection = TextDirection.Rtl,
                                    letterSpacing = 0.sp
                                ),
                                onTextLayout = { textLayoutResult = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .pointerInput(builtPage.text) {
                                        detectTapGestures { pos ->
                                            val layout = textLayoutResult ?: return@detectTapGestures
                                            val offset = layout.getOffsetForPosition(pos)
                                            val tag = builtPage.text.getStringAnnotations("AYAH", offset, offset).firstOrNull()
                                            val ayahNum = tag?.item?.toIntOrNull() ?: return@detectTapGestures
                                            onSelectAyah(ayahNum)
                                        }
                                    }
                            )

                            // 2. Physical LTR overlay matching TextLayoutResult.getBoundingBox(idx) & Canvas coordinates
                            val topPaddingPx = with(density) { 8.dp.toPx() }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Box(modifier = Modifier.matchParentSize()) {
                                    // Delicate vertical pointer tick & anchor dot connecting each calligraphic label to its exact letter
                                    Canvas(modifier = Modifier.matchParentSize()) {
                                        val stemW = 0.85.dp.toPx()
                                        val dotR = 1.6.dp.toPx()
                                        placedBadges.forEach { badge ->
                                            val c = if (isCreamPaper) badge.mark.paperColor else badge.mark.darkColor
                                            val badgeCenterX = badge.xPx + badge.widthPx / 2f
                                            val startY = badge.yPx + topPaddingPx + badgeHeightPx - badgeVPaddingPx
                                            val endY = (badge.dotYPx + topPaddingPx).coerceAtLeast(startY + 2f)
                                            val xDiff = abs(badgeCenterX - badge.anchorXPx)
                                            if (xDiff < 2.dp.toPx()) {
                                                drawLine(
                                                    color = c.copy(alpha = 0.55f),
                                                    start = Offset(badge.anchorXPx, startY),
                                                    end = Offset(badge.anchorXPx, endY),
                                                    strokeWidth = stemW
                                                )
                                            } else {
                                                val elbowY = startY + (endY - startY) * 0.45f
                                                val p = Path().apply {
                                                    moveTo(badgeCenterX, startY)
                                                    quadraticTo(badgeCenterX, elbowY, badge.anchorXPx, endY)
                                                }
                                                drawPath(p, color = c.copy(alpha = 0.48f), style = Stroke(width = stemW))
                                            }
                                            drawCircle(
                                                color = c.copy(alpha = 0.88f),
                                                radius = dotR,
                                                center = Offset(badge.anchorXPx, endY)
                                            )
                                        }
                                    }

                                    // Refined printed-Mushaf calligraphic rule annotations (no boxy borders)
                                    placedBadges.forEach { badge ->
                                        val color = if (isCreamPaper) badge.mark.paperColor else badge.mark.darkColor
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .offset {
                                                    IntOffset(
                                                        x = badge.xPx.roundToInt(),
                                                        y = (badge.yPx + topPaddingPx).roundToInt()
                                                    )
                                                }
                                                .clip(RoundedCornerShape(50))
                                                .background(palette.badgeSurfaceLight)
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = badge.mark.label,
                                                style = labelTextStyle.copy(color = color),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isOfflineFallback) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "تحليل تجويدي محلي مؤقت",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = IbmPlexArabicFontFamily,
                                fontSize = 9.5.sp
                            ),
                            color = palette.marginHeading,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.cartoucheBg)
                            .border(0.9.dp, palette.tileGold, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "${(pageIndex + 1).toArabicIndicDigits()} / ${pageCount.toArabicIndicDigits()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.cartoucheBorder
                        )
                    }
                }

                // LEFT: Warm Beige Side Margin Column
                if (showMargin && marginWidth > 0.dp) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .width(marginWidth)
                            .padding(vertical = 8.dp, horizontal = 2.dp)
                    ) {
                        Text(
                            text = "أحكام الكلمات",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = IbmPlexArabicFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = palette.marginHeading,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )

                        marginRuleEntries.forEach { (ayah, wordContext, rule) ->
                            val ruleTint = if (isCreamPaper) rule.paperColor else rule.darkColor
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { onOpenAyahDetails(ayah) }
                                    .padding(vertical = 1.5.dp)
                            ) {
                                Text(
                                    text = "${ayah.numberInSurah.toArabicIndicDigits()}- ﴿$wordContext﴾",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = NotoNaskhArabicFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 15.sp
                                    ),
                                    color = palette.marginHeading,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${rule.shortBadge} • ${rule.countHint}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = IbmPlexArabicFontFamily,
                                        fontSize = 9.sp,
                                        lineHeight = 13.sp
                                    ),
                                    color = ruleTint,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        HorizontalDivider(
                            color = palette.marginDivider,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )

                        if (marginTafsirEntries.isNotEmpty()) {
                            Text(
                                text = "التفسير الميسر",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = IbmPlexArabicFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = palette.marginHeading
                            )
                            marginTafsirEntries.forEach { (ayah, tafsirText) ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable { onOpenAyahDetails(ayah) }
                                        .padding(vertical = 1.5.dp)
                                ) {
                                    Text(
                                        text = "${ayah.numberInSurah.toArabicIndicDigits()}: $tafsirText",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = IbmPlexArabicFontFamily,
                                            fontSize = 9.2.sp,
                                            lineHeight = 13.5.sp
                                        ),
                                        color = palette.marginBody,
                                        maxLines = 6,
                                        overflow = TextOverflow.Ellipsis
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

@Composable
private fun SurahCartoucheHeader(
    title: String,
    palette: PrintedMushafPalette
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .drawBehind {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = palette.cartoucheBg,
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = palette.cartoucheBorder,
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                val inset = 3.dp.toPx()
                drawRoundRect(
                    color = palette.tileGold,
                    topLeft = Offset(inset, inset),
                    size = Size(w - inset * 2, h - inset * 2),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = Stroke(width = 0.8.dp.toPx())
                )
                val r = 5.dp.toPx()
                listOf(10.dp.toPx(), w - 10.dp.toPx()).forEach { cx ->
                    val cy = h / 2f
                    val diamond = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    drawPath(diamond, palette.tileTerracotta)
                    drawCircle(palette.tileCream, radius = r * 0.34f, center = Offset(cx, cy))
                }
            }
            .padding(vertical = 5.dp, horizontal = 24.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = AmiriFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            ),
            color = palette.inkMain,
            maxLines = 1
        )
    }
}

private fun DrawScope.drawOrnateMushafFrame(palette: PrintedMushafPalette) {
    val w = size.width
    val h = size.height
    val band = 10.dp.toPx()
    val step = 11.dp.toPx()

    drawRect(color = palette.tileCream)
    drawRect(
        color = palette.tileTeal,
        style = Stroke(width = 1.4.dp.toPx())
    )

    fun drawTile(cx: Float, cy: Float, tileSize: Float, alt: Boolean) {
        val half = tileSize / 2f
        val d = Path().apply {
            moveTo(cx, cy - half)
            lineTo(cx + half, cy)
            lineTo(cx, cy + half)
            lineTo(cx - half, cy)
            close()
        }
        drawPath(d, if (alt) palette.tileTerracotta else palette.tileTeal)
        drawCircle(color = palette.tileCream, radius = half * 0.36f, center = Offset(cx, cy))
        drawCircle(color = palette.tileGold, radius = half * 0.16f, center = Offset(cx, cy))
    }

    val hCount = (w / step).toInt().coerceAtLeast(1)
    for (i in 0..hCount) {
        val cx = (i * step + band / 2f).coerceIn(band / 2f, w - band / 2f)
        val alt = i % 2 == 0
        drawTile(cx, band / 2f, band * 0.88f, alt)
        drawTile(cx, h - band / 2f, band * 0.88f, !alt)
    }

    val vCount = (h / step).toInt().coerceAtLeast(1)
    for (j in 0..vCount) {
        val cy = (j * step + band / 2f).coerceIn(band / 2f, h - band / 2f)
        val alt = j % 2 == 0
        drawTile(band / 2f, cy, band * 0.88f, alt)
        drawTile(w - band / 2f, cy, band * 0.88f, !alt)
    }

    val innerTopLeft = Offset(band, band)
    val innerSize = Size((w - band * 2).coerceAtLeast(0f), (h - band * 2).coerceAtLeast(0f))
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.innerBlueTop, palette.innerBlueBottom),
            startY = band,
            endY = h - band
        ),
        topLeft = innerTopLeft,
        size = innerSize
    )
    drawRect(
        color = palette.tileTeal,
        topLeft = innerTopLeft,
        size = innerSize,
        style = Stroke(width = 1.dp.toPx())
    )
    val innerGoldOffset = band + 2.dp.toPx()
    drawRect(
        color = palette.tileGold.copy(alpha = 0.65f),
        topLeft = Offset(innerGoldOffset, innerGoldOffset),
        size = Size((w - innerGoldOffset * 2).coerceAtLeast(0f), (h - innerGoldOffset * 2).coerceAtLeast(0f)),
        style = Stroke(width = 0.6.dp.toPx())
    )
}
