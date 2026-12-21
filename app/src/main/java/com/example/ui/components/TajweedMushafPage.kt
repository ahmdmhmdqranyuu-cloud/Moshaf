package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.tajweed.ParsedTajweedAyah
import com.example.data.tajweed.TajweedFilterGroup
import com.example.data.tajweed.TajweedRuleType
import com.example.data.tajweed.TajweedWordToken
import com.example.data.tajweed.toWordTokens
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    val selectedWordBg: Color,
    val playingWordBg: Color,
    val rosetteTeal: Color,
    val rosetteGold: Color,
    val rosetteCenter: Color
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
            inkMain = Color(0xFF10161B),
            inkDimmed = Color(0x4510161B),
            marginHeading = Color(0xFFA6372D),
            marginBody = Color(0xFF2D241A),
            marginDivider = Color(0xFFAE4638),
            selectedWordBg = Color(0x2E1F7D8E),
            playingWordBg = Color(0x3AC69C48),
            rosetteTeal = Color(0xFF1E717F),
            rosetteGold = Color(0xFFC69C48),
            rosetteCenter = Color(0xFFF1F7FA)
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
            inkDimmed = Color(0x48F4EFE2),
            marginHeading = Color(0xFFE88C7A),
            marginBody = Color(0xFFD9D1C0),
            marginDivider = Color(0x99D9B25B),
            selectedWordBg = Color(0x3A2E95A6),
            playingWordBg = Color(0x3ED9B25B),
            rosetteTeal = Color(0xFF39A4B5),
            rosetteGold = Color(0xFFE0BC63),
            rosetteCenter = Color(0xFF122630)
        )
    }

@OptIn(ExperimentalLayoutApi::class)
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
    val pageTokens = remember(ayahs) { ayahs.flatMap { it.toWordTokens() } }

    // Concise margin key-words/rules (matching photo's numbered terracotta entries)
    val marginRuleEntries = remember(ayahs, filterGroup) {
        ayahs.flatMap { ayah ->
            ayah.primaryRuleBadges
                .filter { span -> filterGroup == TajweedFilterGroup.ALL || span.rule.filterGroup == filterGroup }
                .distinctBy { it.wordContext }
                .take(2)
                .map { span -> Triple(ayah, span.wordContext, span.rule) }
        }.take(6)
    }

    // Real Tafsir Muyassar entries for this page (starting with selected ayah if inside this page)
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

    // Force RTL so the ornate blue frame is on the RIGHT and the warm beige margin sits on the LEFT
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.outerBeige)
                .border(1.dp, palette.outerEdge, RoundedCornerShape(12.dp))
                .padding(horizontal = 6.dp, vertical = 8.dp)
                .testTag("tajweed_printed_page_$pageIndex")
        ) {
            val marginWidth: Dp = when {
                !showMargin -> 0.dp
                maxWidth >= 600.dp -> 128.dp
                maxWidth >= 410.dp -> 96.dp
                else -> 84.dp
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
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    // Surah Cartouche overlapping top border on Page 1 (or compact running header on later pages)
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

                    Spacer(modifier = Modifier.height(6.dp))

                    // Interlinear Flowing Quranic Words with Micro Tajweed Labels RIGHT ABOVE EACH WORD
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(
                            space = 4.dp,
                            alignment = Alignment.CenterHorizontally
                        ),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pageTokens.forEach { token ->
                            val isSelected = selectedAyahNumber == token.ayahNumber
                            val isPlaying = playingGlobalAyah != null && token.globalNumber == playingGlobalAyah
                            val tokenBg = when {
                                isPlaying -> palette.playingWordBg
                                isSelected -> palette.selectedWordBg
                                else -> Color.Transparent
                            }

                            val wordAnnotated = remember(token, isCreamPaper, filterGroup, palette) {
                                buildColorizedWord(token, isCreamPaper, filterGroup, palette)
                            }

                            // Individual word + micro rule label stacked directly on top (printed-Mushaf style)
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(tokenBg)
                                    .clickable { onSelectAyah(token.ayahNumber) }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 1.dp)
                                ) {
                                    // Fixed-height micro-annotation row directly above word
                                    Box(
                                        contentAlignment = Alignment.BottomCenter,
                                        modifier = Modifier.height(14.dp)
                                    ) {
                                        if (token.labels.isNotEmpty()) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                verticalAlignment = Alignment.Bottom
                                            ) {
                                                token.labels.forEach { label ->
                                                    val matchesFilter = filterGroup == TajweedFilterGroup.ALL ||
                                                        label.filterGroup == filterGroup
                                                    val labelColor = if (isCreamPaper) label.paperColor else label.darkColor
                                                    Text(
                                                        text = label.text,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = if (fontSizeSp >= 30) 9.sp else 7.8.sp,
                                                            lineHeight = 11.sp
                                                        ),
                                                        color = if (matchesFilter) labelColor else labelColor.copy(alpha = 0.22f),
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Authentic Uthmani script word with colorized Tajweed letters
                                    Text(
                                        text = wordAnnotated,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = AmiriQuranFontFamily,
                                            fontSize = (fontSizeSp - 2).coerceIn(20, 34).sp,
                                            lineHeight = ((fontSizeSp - 2).coerceIn(20, 34) * 1.48f).sp
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                // Ornate Ayah-End Rosette Medallion right after last word of ayah
                                if (token.isAyahEnd) {
                                    Spacer(modifier = Modifier.width(2.dp))
                                    AyahRosetteMedallion(
                                        ayahNumber = token.ayahNumber,
                                        palette = palette,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (isOfflineFallback) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "تحليل تجويدي محلي مؤقت — يتحدث تلقائياً عند الاتصال",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontSize = 9.sp
                            ),
                            color = palette.marginHeading,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Subtle bottom page number medallion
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

                // LEFT: Authentic Warm Beige Side Margin Column (like the printed Mushaf photo!)
                if (showMargin && marginWidth > 0.dp) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .width(marginWidth)
                            .padding(vertical = 8.dp, horizontal = 2.dp)
                    ) {
                        Text(
                            text = "أحكام الكلمات",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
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
                                    .padding(vertical = 1.dp)
                            ) {
                                Text(
                                    text = "${ayah.numberInSurah.toArabicIndicDigits()}- ﴿$wordContext﴾",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 14.sp
                                    ),
                                    color = palette.marginHeading,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${rule.shortBadge} (${rule.countHint})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = CairoFontFamily,
                                        fontSize = 8.5.sp,
                                        lineHeight = 12.sp
                                    ),
                                    color = ruleTint,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Terracotta horizontal divider rule matching the printed photo
                        HorizontalDivider(
                            color = palette.marginDivider,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )

                        if (marginTafsirEntries.isNotEmpty()) {
                            Text(
                                text = "التفسير الميسر",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                ),
                                color = palette.marginHeading
                            )
                            marginTafsirEntries.forEach { (ayah, tafsirText) ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable { onOpenAyahDetails(ayah) }
                                        .padding(vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${ayah.numberInSurah.toArabicIndicDigits()}: $tafsirText",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = CairoFontFamily,
                                            fontSize = 8.8.sp,
                                            lineHeight = 12.5.sp
                                        ),
                                        color = palette.marginBody,
                                        maxLines = 6,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        } else {
                            // Authentic fallback rules glossary while Tafsir Muyassar loads or offline
                            Text(
                                text = "دليل الألوان",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                ),
                                color = palette.marginHeading
                            )
                            listOf(
                                TajweedRuleType.QALQALAH,
                                TajweedRuleType.IDGHAM_WITH_GHUNNAH,
                                TajweedRuleType.IKHFA,
                                TajweedRuleType.IQLAB,
                                TajweedRuleType.GHUNNAH,
                                TajweedRuleType.MADD_OBLIGATORY
                            ).forEach { rule ->
                                val tint = if (isCreamPaper) rule.paperColor else rule.darkColor
                                Text(
                                    text = "• ${rule.shortBadge}: ${rule.countHint}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = CairoFontFamily,
                                        fontSize = 8.5.sp,
                                        lineHeight = 12.sp
                                    ),
                                    color = tint,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildColorizedWord(
    token: TajweedWordToken,
    isCreamPaper: Boolean,
    filterGroup: TajweedFilterGroup,
    palette: PrintedMushafPalette
): AnnotatedString = buildAnnotatedString {
    append(token.word)
    val wordHasMatch = filterGroup == TajweedFilterGroup.ALL ||
        token.subSpans.any { it.rule.filterGroup == filterGroup } ||
        token.labels.any { it.filterGroup == filterGroup }

    addStyle(
        style = SpanStyle(
            color = if (filterGroup == TajweedFilterGroup.ALL || wordHasMatch) palette.inkMain else palette.inkDimmed
        ),
        start = 0,
        end = token.word.length
    )

    for (span in token.subSpans) {
        val s = span.start.coerceIn(0, token.word.length)
        val e = span.end.coerceIn(s, token.word.length)
        if (e <= s) continue
        val matches = filterGroup == TajweedFilterGroup.ALL || span.rule.filterGroup == filterGroup
        val rawColor = if (isCreamPaper) printedLetterColor(span.rule) else span.rule.darkColor
        val washBg = when {
            !matches -> Color.Transparent
            isCreamPaper && !span.rule.isSecondaryVisual -> Color(0x55FFFFFF)
            !isCreamPaper && !span.rule.isSecondaryVisual -> rawColor.copy(alpha = 0.22f)
            else -> Color.Transparent
        }
        addStyle(
            style = SpanStyle(
                color = if (matches) rawColor else palette.inkDimmed,
                background = washBg
            ),
            start = s,
            end = e
        )
    }
}

private fun printedLetterColor(rule: TajweedRuleType): Color = when (rule) {
    TajweedRuleType.QALQALAH -> Color(0xFF0E7467)
    TajweedRuleType.IDGHAM_WITH_GHUNNAH,
    TajweedRuleType.IDGHAM_WITHOUT_GHUNNAH,
    TajweedRuleType.IDGHAM_SHAFAWI,
    TajweedRuleType.IDGHAM_MUTAJANISAYN -> Color(0xFF8C5327)
    TajweedRuleType.IKHFA,
    TajweedRuleType.IKHFA_SHAFAWI -> Color(0xFF285E9B)
    TajweedRuleType.IQLAB -> Color(0xFF0077A8)
    TajweedRuleType.GHUNNAH -> Color(0xFF9C2C6E)
    TajweedRuleType.MADD_NORMAL,
    TajweedRuleType.MADD_PERMISSIBLE,
    TajweedRuleType.MADD_OBLIGATORY,
    TajweedRuleType.MADD_LAZIM -> Color(0xFF1A589E)
    TajweedRuleType.LAM_SHAMSIYYAH,
    TajweedRuleType.HAMZAT_WASL,
    TajweedRuleType.SILENT -> Color(0xFF6B7780)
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
                // Main cartouche fill
                drawRoundRect(
                    color = palette.cartoucheBg,
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                // Outer teal frame
                drawRoundRect(
                    color = palette.cartoucheBorder,
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                // Inner gold frame
                val inset = 3.dp.toPx()
                drawRoundRect(
                    color = palette.tileGold,
                    topLeft = Offset(inset, inset),
                    size = Size(w - inset * 2, h - inset * 2),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = Stroke(width = 0.8.dp.toPx())
                )
                // Ornate diamond finials on left and right edges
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

@Composable
private fun AyahRosetteMedallion(
    ayahNumber: Int,
    palette: PrintedMushafPalette,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(25.dp)
            .drawBehind {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerR = size.minDimension / 2f
                val innerR = outerR * 0.78f
                val points = 8
                val star = Path().apply {
                    for (i in 0 until points * 2) {
                        val angle = (i * PI / points).toFloat()
                        val rad = if (i % 2 == 0) outerR else innerR
                        val x = cx + rad * cos(angle)
                        val y = cy + rad * sin(angle)
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
                drawPath(star, palette.rosetteTeal)
                drawPath(star, palette.rosetteGold, style = Stroke(width = 0.8.dp.toPx()))
                drawCircle(palette.rosetteCenter, radius = outerR * 0.62f, center = Offset(cx, cy))
                drawCircle(
                    palette.rosetteGold,
                    radius = outerR * 0.62f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 0.7.dp.toPx())
                )
            }
    ) {
        Text(
            text = ayahNumber.toArabicIndicDigits(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = AmiriFontFamily,
                fontSize = if (ayahNumber >= 100) 8.5.sp else 10.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 10.sp
            ),
            color = palette.inkMain,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Draws the authentic repeating arabesque tile border (teal, terracotta, cream, gold diamonds)
 * framing the calm sky-blue Mushaf text field, modeled after classic printed Tajweed Mushafs.
 */
private fun DrawScope.drawOrnateMushafFrame(palette: PrintedMushafPalette) {
    val w = size.width
    val h = size.height
    val band = 10.dp.toPx()
    val step = 11.dp.toPx()

    // Outer cream edge around border
    drawRect(color = palette.tileCream)
    // Outer teal hairline
    drawRect(
        color = palette.tileTeal,
        style = Stroke(width = 1.4.dp.toPx())
    )

    // Repeat geometric diamond-and-rosette tile motif along all 4 edges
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
        drawCircle(
            color = palette.tileCream,
            radius = half * 0.36f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = palette.tileGold,
            radius = half * 0.16f,
            center = Offset(cx, cy)
        )
    }

    // Top & bottom border bands
    val hCount = (w / step).toInt().coerceAtLeast(1)
    for (i in 0..hCount) {
        val cx = (i * step + band / 2f).coerceIn(band / 2f, w - band / 2f)
        val alt = i % 2 == 0
        drawTile(cx, band / 2f, band * 0.88f, alt)
        drawTile(cx, h - band / 2f, band * 0.88f, !alt)
    }

    // Left & right border bands
    val vCount = (h / step).toInt().coerceAtLeast(1)
    for (j in 0..vCount) {
        val cy = (j * step + band / 2f).coerceIn(band / 2f, h - band / 2f)
        val alt = j % 2 == 0
        drawTile(band / 2f, cy, band * 0.88f, alt)
        drawTile(w - band / 2f, cy, band * 0.88f, !alt)
    }

    // Sky-blue interior parchment fill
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
    // Inner teal & gold double hairline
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
