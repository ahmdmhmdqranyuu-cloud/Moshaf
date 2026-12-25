package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.tajweed.ParsedTajweedAyah
import com.example.data.tajweed.QuranJuzHelper
import com.example.data.tajweed.TajweedFilterGroup
import com.example.data.tajweed.TajweedRuleType
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.IbmPlexArabicFontFamily
import com.example.ui.theme.NotoNaskhArabicFontFamily
import kotlin.math.abs
import kotlin.math.roundToInt

private data class ClassicMushafPalette(
    val paperBg: Color,
    val surahBandBg: Color,
    val hairline: Color,
    val inkMain: Color,
    val inkDimmed: Color,
    val ruledLetterBlue: Color,
    val ruleLabelRed: Color,
    val secondaryGlyph: Color,
    val ayahNumberInk: Color,
    val metaInk: Color,
    val notesHeading: Color,
    val notesBody: Color,
    val selectedBg: Color,
    val playingBg: Color
)

private fun classicPalette(isCreamPaper: Boolean): ClassicMushafPalette =
    if (isCreamPaper) {
        ClassicMushafPalette(
            paperBg = Color(0xFFF3E8CE),
            surahBandBg = Color(0xFFE9DAC0),
            hairline = Color(0xFFD1BFA0),
            inkMain = Color(0xFF1A1610),
            inkDimmed = Color(0x451A1610),
            ruledLetterBlue = Color(0xFF0F4FA8),
            ruleLabelRed = Color(0xFFB91C1C),
            secondaryGlyph = Color(0xFF7A6E5C),
            ayahNumberInk = Color(0xFF3A3125),
            metaInk = Color(0xFF6B5D47),
            notesHeading = Color(0xFF8C2520),
            notesBody = Color(0xFF332B20),
            selectedBg = Color(0x1E0F4FA8),
            playingBg = Color(0x28C69C48)
        )
    } else {
        ClassicMushafPalette(
            paperBg = Color(0xFF161510),
            surahBandBg = Color(0xFF222018),
            hairline = Color(0xFF3A3528),
            inkMain = Color(0xFFF2EAD8),
            inkDimmed = Color(0x48F2EAD8),
            ruledLetterBlue = Color(0xFF6BB4FF),
            ruleLabelRed = Color(0xFFFF7B7B),
            secondaryGlyph = Color(0xFFA39A8A),
            ayahNumberInk = Color(0xFFD8C8A8),
            metaInk = Color(0xFFB5A78C),
            notesHeading = Color(0xFFFF8E8E),
            notesBody = Color(0xFFE2D8C4),
            selectedBg = Color(0x2B6BB4FF),
            playingBg = Color(0x2FD9B25B)
        )
    }

private data class LetterRuleMark(
    val anchorIndex: Int,
    val label: String,
    val priority: Int
)

private data class BuiltClassicPage(
    val text: AnnotatedString,
    val marks: List<LetterRuleMark>
)

private data class PlacedRedLabel(
    val xPx: Float,
    val yPx: Float,
    val widthPx: Float,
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
 * Returns the exact [start, end) range of ONLY the single ruled Arabic letter cluster
 * (base letter + its attached combining diacritics) inside a Tajweed span, so we never
 * color an entire word when the rule belongs to a single letter.
 */
private fun findTargetClusterRange(
    text: String,
    start: Int,
    end: Int,
    rule: TajweedRuleType
): IntRange {
    val safeStart = start.coerceIn(0, (text.length - 1).coerceAtLeast(0))
    val safeEnd = end.coerceIn(safeStart + 1, text.length)
    var baseIdx = -1

    when (rule) {
        TajweedRuleType.IDGHAM_WITH_GHUNNAH,
        TajweedRuleType.IDGHAM_WITHOUT_GHUNNAH,
        TajweedRuleType.IDGHAM_SHAFAWI,
        TajweedRuleType.IKHFA,
        TajweedRuleType.IKHFA_SHAFAWI,
        TajweedRuleType.IQLAB,
        TajweedRuleType.GHUNNAH -> {
            for (i in safeStart until safeEnd) {
                if (text[i] == 'ن' || text[i] == 'م') {
                    baseIdx = i
                    break
                }
            }
        }
        TajweedRuleType.IDGHAM_MUTAJANISAYN -> {
            for (i in safeStart until safeEnd) {
                if (isBaseArabicChar(text[i])) {
                    baseIdx = i
                    break
                }
            }
        }
        TajweedRuleType.QALQALAH -> {
            for (i in safeStart until safeEnd) {
                if (text[i] in QALQALAH_LETTERS) {
                    baseIdx = i
                    break
                }
            }
        }
        TajweedRuleType.MADD_NORMAL,
        TajweedRuleType.MADD_PERMISSIBLE,
        TajweedRuleType.MADD_OBLIGATORY,
        TajweedRuleType.MADD_LAZIM -> {
            for (i in safeStart until safeEnd) {
                if (text[i] in MADD_CHARS) {
                    baseIdx = i
                    break
                }
            }
        }
        else -> Unit
    }

    if (baseIdx < 0) {
        for (i in safeStart until safeEnd) {
            if (isBaseArabicChar(text[i])) {
                baseIdx = i
                break
            }
        }
    }
    if (baseIdx < 0) baseIdx = safeStart

    // Include combining diacritics/marks directly attached to that single letter
    var clusterEnd = (baseIdx + 1).coerceAtMost(text.length)
    while (clusterEnd < text.length && !isBaseArabicChar(text[clusterEnd]) && !text[clusterEnd].isWhitespace()) {
        clusterEnd++
    }
    // Keep strictly within span end unless the span stopped before the letter's own diacritic
    val boundedEnd = clusterEnd.coerceAtLeast(safeStart + 1).coerceAtMost(text.length)
    return baseIdx until boundedEnd
}

private fun buildClassicTajweedPageWithMarks(
    ayahs: List<ParsedTajweedAyah>,
    filterGroup: TajweedFilterGroup,
    selectedAyahNumber: Int?,
    playingGlobalAyah: Int?,
    palette: ClassicMushafPalette
): BuiltClassicPage {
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

            // Style ONLY the exact ruled letter cluster in blue (no whole-word tint, no background wash)
            for (span in ayah.spans) {
                val s = (ayahStart + span.start).coerceIn(ayahStart, ayahTextEnd)
                val e = (ayahStart + span.end).coerceIn(s, ayahTextEnd)
                if (e <= s) continue

                val matches = filterGroup == TajweedFilterGroup.ALL || span.rule.filterGroup == filterGroup
                if (span.rule.isSecondaryVisual) {
                    if (matches) {
                        addStyle(
                            style = SpanStyle(
                                color = palette.secondaryGlyph,
                                background = ayahBg
                            ),
                            start = s,
                            end = e
                        )
                    }
                    continue
                }

                if (!matches) continue

                val localCluster = findTargetClusterRange(ayah.plainText, span.start, span.end, span.rule)
                val clusterStart = (ayahStart + localCluster.first).coerceIn(ayahStart, ayahTextEnd)
                val clusterEnd = (ayahStart + localCluster.last + 1).coerceIn(clusterStart, ayahTextEnd)

                if (clusterEnd > clusterStart) {
                    addStyle(
                        style = SpanStyle(
                            color = palette.ruledLetterBlue,
                            background = ayahBg
                        ),
                        start = clusterStart,
                        end = clusterEnd
                    )
                }

                val labelText = shortLetterLabel(span.rule)
                if (labelText.isNotEmpty()) {
                    marks.add(
                        LetterRuleMark(
                            anchorIndex = clusterStart,
                            label = labelText,
                            priority = rulePriority(span.rule)
                        )
                    )
                }
            }

            // Additional classic Mushaf marks: Tafkheem al-Laam on exact lam letter & Izhar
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
                        var lamEnd = lamIdx + 1
                        while (lamEnd < ayah.plainText.length &&
                            !isBaseArabicChar(ayah.plainText[lamEnd]) &&
                            !ayah.plainText[lamEnd].isWhitespace()
                        ) {
                            lamEnd++
                        }
                        addStyle(
                            style = SpanStyle(color = palette.ruledLetterBlue, background = ayahBg),
                            start = ayahStart + lamIdx,
                            end = (ayahStart + lamEnd).coerceAtMost(ayahTextEnd)
                        )
                        marks.add(
                            LetterRuleMark(
                                anchorIndex = ayahStart + lamIdx,
                                label = "تفخيم اللام",
                                priority = 2
                            )
                        )
                    }
                }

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
                        val localIdx = if (hasNoonSakinah && noonPos >= 0) wStart + noonPos else {
                            w.indexOfLast { isBaseArabicChar(it) }.takeIf { it >= 0 }?.let { wStart + it } ?: wMatch.range.last
                        }
                        val globalAnchor = ayahStart + localIdx
                        if (marks.none { abs(it.anchorIndex - globalAnchor) <= 2 && it.priority >= 3 }) {
                            var letterEnd = localIdx + 1
                            while (letterEnd < ayah.plainText.length &&
                                !isBaseArabicChar(ayah.plainText[letterEnd]) &&
                                !ayah.plainText[letterEnd].isWhitespace()
                            ) {
                                letterEnd++
                            }
                            addStyle(
                                style = SpanStyle(color = palette.ruledLetterBlue, background = ayahBg),
                                start = globalAnchor,
                                end = (ayahStart + letterEnd).coerceAtMost(ayahTextEnd)
                            )
                            marks.add(
                                LetterRuleMark(
                                    anchorIndex = globalAnchor,
                                    label = "إظهار",
                                    priority = 2
                                )
                            )
                        }
                    }
                }
            }

            // Traditional Quranic ayah-end rosette with Arabic-Indic number
            val markerStart = length
            append("\u00A0\u06DD${ayah.numberInSurah.toArabicIndicDigits()}")
            addStyle(
                style = SpanStyle(
                    color = palette.ayahNumberInk,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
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

            // Single natural space between ayahs — preserves authentic Mushaf flow
            if (idx < ayahs.lastIndex) {
                append(" ")
            }
        }
    }

    return BuiltClassicPage(text = annotated, marks = marks)
}

/**
 * Frameless traditional printed Uthmani Naskh Tajweed Mushaf page on warm cream paper (#F3E8CE):
 * - NO outer border, NO tile frame, NO heavy boxes
 * - ONLY the specific ruled letter cluster is tinted blue (#0F4FA8)
 * - Rule name appears directly above the ruled letter in crisp small red Naskh (#B91C1C)
 * - Optional Tajweed/Tafsir notes render cleanly BELOW the page rather than shrinking it
 */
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
    val palette = remember(isCreamPaper) { classicPalette(isCreamPaper) }
    val density = LocalDensity.current

    val builtPage = remember(ayahs, filterGroup, selectedAyahNumber, playingGlobalAyah, palette) {
        buildClassicTajweedPageWithMarks(
            ayahs = ayahs,
            filterGroup = filterGroup,
            selectedAyahNumber = selectedAyahNumber,
            playingGlobalAyah = playingGlobalAyah,
            palette = palette
        )
    }

    var textLayoutResult by remember(builtPage.text) { mutableStateOf<TextLayoutResult?>(null) }

    val firstAyahNum = ayahs.firstOrNull()?.numberInSurah ?: 1
    val juzNumber = remember(surahNumber, firstAyahNum) {
        QuranJuzHelper.getJuzFor(surahNumber, firstAyahNum)
    }
    val juzArabicLabel = remember(juzNumber) {
        "الجزء ${QuranJuzHelper.getArabicJuzName(juzNumber)}"
    }

    val notesRuleEntries = remember(ayahs, filterGroup) {
        ayahs.flatMap { ayah ->
            ayah.primaryRuleBadges
                .filter { span -> filterGroup == TajweedFilterGroup.ALL || span.rule.filterGroup == filterGroup }
                .distinctBy { "${it.wordContext}:${it.rule.name}" }
                .take(2)
                .map { span -> Triple(ayah, span.wordContext, span.rule) }
        }.take(6)
    }

    val notesTafsirEntries = remember(ayahs, tafsirMuyassar, selectedAyahNumber) {
        if (tafsirMuyassar.isEmpty()) return@remember emptyList()
        val ordered = if (selectedAyahNumber != null && ayahs.any { it.numberInSurah == selectedAyahNumber }) {
            ayahs.filter { it.numberInSurah >= selectedAyahNumber } + ayahs.filter { it.numberInSurah < selectedAyahNumber }
        } else {
            ayahs
        }
        ordered.mapNotNull { ayah ->
            val text = tafsirMuyassar[ayah.numberInSurah]?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            ayah to text
        }.take(3)
    }

    val isFirstPage = pageIndex == 0

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier
                .fillMaxWidth()
                .background(palette.paperBg)
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("tajweed_printed_page_$pageIndex")
        ) {
            // Subtle traditional running header (Juz | Revelation/Page)
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp)
            ) {
                Text(
                    text = juzArabicLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = palette.metaInk
                )
                Text(
                    text = if (isFirstPage) {
                        if (surahRevelation == "Medinan") "مدنية" else "مكية"
                    } else {
                        "سُورَةُ $surahNameArabic"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = palette.metaInk
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Simple darker beige Surah name band on page 1 (NO ornate cartouche or geometric border)
            if (isFirstPage) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surahBandBg)
                ) {
                    HorizontalDivider(color = palette.hairline, thickness = 0.9.dp)
                    Text(
                        text = "سُورَةُ $surahNameArabic",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = palette.inkMain,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 12.dp)
                    )
                    HorizontalDivider(color = palette.hairline, thickness = 0.9.dp)
                }

                if (surahNumber != 1 && surahNumber != 9) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = AmiriQuranFontFamily,
                            fontSize = (fontSizeSp - 4).coerceIn(20, 28).sp,
                            lineHeight = (fontSizeSp + 10).sp
                        ),
                        color = palette.inkMain,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            } else {
                HorizontalDivider(color = palette.hairline.copy(alpha = 0.7f), thickness = 0.7.dp)
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Centered Uthmani Naskh Quran text with floating borderless red Naskh rule names above exact blue letters
            val lineHeightRatio = 2.65f
            val labelFontSp = if (fontSizeSp >= 30) 10.6f else 9.6f
            val textMeasurer = rememberTextMeasurer()
            val labelTextStyle = remember(labelFontSp) {
                TextStyle(
                    fontFamily = NotoNaskhArabicFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = labelFontSp.sp,
                    lineHeight = (labelFontSp + 2.5f).sp,
                    textDirection = TextDirection.Rtl,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            }
            val labelHeightPx = with(density) { (labelFontSp + 3f).dp.toPx() }
            val tierStepPx = with(density) { (labelFontSp + 3.2f).dp.toPx() }
            val minGapPx = with(density) { 2.5.dp.toPx() }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                val containerWidthPx = with(density) { maxWidth.toPx() }

                val placedLabels = remember(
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
                        textMeasurer.measure(text = label, style = labelTextStyle, maxLines = 1).size.width + 2f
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

                    val result = mutableListOf<PlacedRedLabel>()
                    val nudgeCandidates = listOf(0f, -8f, 8f, -16f, 16f, -24f, 24f).map { with(density) { it.dp.toPx() } }

                    byLine.forEach { (_, items) ->
                        val sorted = items.sortedWith(
                            compareByDescending<Triple<Int, Triple<Float, Float, Float>, LetterRuleMark>> {
                                it.third.priority
                            }.thenBy { it.second.first }
                        )

                        // Three clean tiers above each line so names never collide with each other or diacritics
                        val lanes = List(3) { mutableListOf<Pair<Float, Float>>() }

                        for ((_, posTriple, mark) in sorted) {
                            val (rawAnchorX, lineTop, lineBaseline) = posTriple
                            val w = measuredWidthPx(mark.label)
                            val anchorX = rawAnchorX.coerceIn(2f, (containerWidthPx - 2f).coerceAtLeast(2f))

                            val glyphClearTopY = (lineBaseline - with(density) { (fontSizeSp * 0.86f).dp.toPx() })
                                .coerceAtLeast(lineTop + labelHeightPx + with(density) { 2.dp.toPx() })

                            var placed = false
                            outerLoop@ for (laneIdx in lanes.indices) {
                                val lane = lanes[laneIdx]
                                val laneY = (glyphClearTopY - with(density) { 2.dp.toPx() } - labelHeightPx - (laneIdx * tierStepPx))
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
                                            PlacedRedLabel(
                                                xPx = candidateX,
                                                yPx = laneY,
                                                widthPx = w,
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
                                    PlacedRedLabel(
                                        xPx = fallbackX,
                                        yPx = fallbackY,
                                        widthPx = w,
                                        mark = mark
                                    )
                                )
                            }
                        }
                    }
                    result
                }

                val topPaddingPx = with(density) { 10.dp.toPx() }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = builtPage.text,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = AmiriQuranFontFamily,
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp * lineHeightRatio).sp,
                            textAlign = TextAlign.Center,
                            textDirection = TextDirection.Rtl,
                            letterSpacing = 0.sp
                        ),
                        onTextLayout = { textLayoutResult = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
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

                    // Physical LTR overlay matches TextLayoutResult.getBoundingBox(idx) coordinates
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(modifier = Modifier.matchParentSize()) {
                            placedLabels.forEach { badge ->
                                Text(
                                    text = badge.mark.label,
                                    style = labelTextStyle.copy(color = palette.ruleLabelRed),
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .offset {
                                            IntOffset(
                                                x = badge.xPx.roundToInt(),
                                                y = (badge.yPx + topPaddingPx).roundToInt()
                                            )
                                        }
                                )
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
                        fontSize = 10.sp
                    ),
                    color = palette.metaInk,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quiet classic page number at the bottom center (no heavy badge frame)
            Text(
                text = "${(pageIndex + 1).toArabicIndicDigits()} / ${pageCount.toArabicIndicDigits()}",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = palette.metaInk,
                textAlign = TextAlign.Center
            )

            // Clean unobtrusive Tajweed & Tafsir notes BELOW the Mushaf page when toggled on
            if (showMargin && (notesRuleEntries.isNotEmpty() || notesTafsirEntries.isNotEmpty())) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = palette.hairline, thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (notesRuleEntries.isNotEmpty()) {
                        Text(
                            text = "أحكام الكلمات في هذه الصفحة",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = IbmPlexArabicFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = palette.notesHeading
                        )
                        notesRuleEntries.forEach { (ayah, wordContext, rule) ->
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onOpenAyahDetails(ayah) }
                                    .padding(vertical = 4.dp, horizontal = 4.dp)
                            ) {
                                Text(
                                    text = "${ayah.numberInSurah.toArabicIndicDigits()} - ﴿$wordContext﴾",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AmiriQuranFontFamily,
                                        fontSize = 15.sp,
                                        lineHeight = 24.sp
                                    ),
                                    color = palette.ruledLetterBlue,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${rule.shortBadge} • ${rule.countHint}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = IbmPlexArabicFontFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = palette.ruleLabelRed,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    if (notesTafsirEntries.isNotEmpty()) {
                        if (notesRuleEntries.isNotEmpty()) {
                            HorizontalDivider(color = palette.hairline.copy(alpha = 0.65f), thickness = 0.6.dp)
                        }
                        Text(
                            text = "التفسير الميسر",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = IbmPlexArabicFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = palette.notesHeading
                        )
                        notesTafsirEntries.forEach { (ayah, tafsirText) ->
                            Text(
                                text = "${ayah.numberInSurah.toArabicIndicDigits()}: $tafsirText",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = IbmPlexArabicFontFamily,
                                    fontSize = 11.5.sp,
                                    lineHeight = 19.sp
                                ),
                                color = palette.notesBody,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onOpenAyahDetails(ayah) }
                                    .padding(vertical = 3.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
