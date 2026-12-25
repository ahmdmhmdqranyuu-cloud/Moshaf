package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.SurahInfo
import com.example.data.tajweed.TajweedRuleType
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoFontFamily
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

private val EmeraldDeep = Color(0xFF073A28)
private val EmeraldRich = Color(0xFF0B5138)
private val EmeraldMid = Color(0xFF106A4A)
private val CreamCanvas = Color(0xFFF6EFE2)
private val CreamCard = Color(0xFFFCF8F0)
private val CreamSand = Color(0xFFEFE3CC)
private val GoldLight = Color(0xFFE7C878)
private val GoldMain = Color(0xFFD1A447)
private val GoldDeep = Color(0xFF9F7520)
private val InkDark = Color(0xFF16271F)
private val InkMuted = Color(0xFF5D655E)
private val BorderBeige = Color(0xFFDCCBA5)

private const val AYAH_OF_THE_DAY_GLOBAL = 5479 // سورة المزمل - الآية 4

@Composable
fun HomeScreen(
    allSurahs: List<SurahInfo>,
    bookmarkSurahNumber: Int,
    bookmarkAyahNumber: Int,
    isCreamPaper: Boolean,
    isAyahOfDayPlaying: Boolean,
    onOpenLiveCoach: () -> Unit,
    onOpenTajweedMushaf: () -> Unit,
    onOpenUthmaniMushaf: () -> Unit,
    onOpenTajweedGuide: () -> Unit,
    onOpenSurahInMushaf: (SurahInfo, Int) -> Unit,
    onResumeBookmark: () -> Unit,
    onTogglePaperTheme: () -> Unit,
    onPlayAyahOfDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSearchSheet by remember { mutableStateOf(false) }
    var showAdhkarSheet by remember { mutableStateOf(false) }
    var showLegendSheet by remember { mutableStateOf(false) }

    val hijriLabel = remember { formatTodayHijriArabic() }
    val bookmarkSurahName = remember(allSurahs, bookmarkSurahNumber) {
        allSurahs.firstOrNull { it.number == bookmarkSurahNumber }
            ?.nameArabic?.removePrefix("سُورَةُ ")?.removePrefix("سورة ")?.trim()
            ?: "الفاتحة"
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(CreamCanvas, Color(0xFFF3E9D7), CreamCanvas))
                )
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Curved Deep Emerald Header Banner + Overlapping Search Bar
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 26.dp)
                        .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                        .background(Brush.verticalGradient(listOf(EmeraldDeep, EmeraldRich, EmeraldMid)))
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val step = 42.dp.toPx()
                        val cols = (size.width / step).toInt() + 1
                        val rows = (size.height / step).toInt() + 1
                        val strokeColor = GoldLight.copy(alpha = 0.08f)
                        for (r in 0..rows) {
                            for (c in 0..cols) {
                                val cx = c * step
                                val cy = r * step
                                val half = step * 0.42f
                                val path = Path().apply {
                                    moveTo(cx, cy - half)
                                    lineTo(cx + half, cy)
                                    lineTo(cx, cy + half)
                                    lineTo(cx - half, cy)
                                    close()
                                }
                                drawPath(path, strokeColor, style = Stroke(width = 1.dp.toPx()))
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        // Balanced Top Bar (no crowding on compact 360dp phones!)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x22FFFFFF))
                                    .border(1.dp, GoldLight.copy(alpha = 0.45f), CircleShape)
                                    .clickable { onTogglePaperTheme() }
                                    .testTag("home_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isCreamPaper) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    contentDescription = "تبديل وضع القراءة",
                                    tint = GoldLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                            ) {
                                Spacer(modifier = Modifier.weight(1f))
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldDeep)
                                        .border(1.8.dp, GoldMain, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = GoldLight,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.Start) {
                                    Text(
                                        text = "الشيخ الذكي",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 23.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 26.sp
                                        ),
                                        color = Color(0xFFFFF8E8),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "نورٌ يهدي خطوك إلى القرآن",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = CairoFontFamily,
                                            fontSize = 10.5.sp
                                        ),
                                        color = GoldLight.copy(alpha = 0.90f),
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x22FFFFFF))
                                    .border(1.dp, GoldLight.copy(alpha = 0.45f), CircleShape)
                                    .clickable { onResumeBookmark() }
                                    .testTag("home_bookmark_bell")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "علامة التوقف المحفوظة",
                                    tint = Color(0xFFFFF6DE),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "السلام عليكم ورحمة الله",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFFFFF8E8)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "واصل تلاوتك اليومية",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp
                                ),
                                color = Color(0xDDE8E2D0)
                            )
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(1.dp)
                                    .background(GoldMain.copy(alpha = 0.7f))
                            )
                        }

                        Spacer(modifier = Modifier.height(28.dp))
                    }
                }

                // Floating Pill Search Bar straddling the curve
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CreamCard,
                    border = BorderStroke(1.2.dp, BorderBeige),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(50.dp)
                        .clickable { showSearchSheet = true }
                        .testTag("home_search_bar")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldRich)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "بحث",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Text(
                                text = "ابحث عن سورة، آية، أو موضوع...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.5.sp
                                ),
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable { onOpenLiveCoach() }
                                .testTag("home_search_mic")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "بدء التسميع الصوتي",
                                tint = GoldDeep,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Real Hijri Date Pill + Last Bookmark Resume Pill
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CreamCard,
                    border = BorderStroke(1.dp, BorderBeige),
                    shadowElevation = 2.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = GoldDeep,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = hijriLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = InkDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = CreamCard,
                    border = BorderStroke(1.dp, BorderBeige),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable { onResumeBookmark() }
                        .testTag("home_resume_bookmark_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = EmeraldRich,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "$bookmarkSurahName | آية ${bookmarkAyahNumber.toArabicIndicDigits()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = EmeraldDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Section Header: الأقسام الرئيسية
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                Text(
                    text = "الأقسام الرئيسية",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    ),
                    color = EmeraldDeep
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { showSearchSheet = true }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "عرض الكل",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = EmeraldRich
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = EmeraldRich,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4. HERO CARD 1: قسم الشيخ الذكي
            HeroSmartSheikhCard(
                onClick = onOpenLiveCoach,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 5. HERO CARD 2: قسم مصحف التجويد
            HeroTajweedMushafCard(
                onClick = onOpenTajweedMushaf,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 6. HERO CARD 3: قسم المصحف العثماني
            HeroUthmaniMushafCard(
                onClick = onOpenUthmaniMushaf,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 7. Quick Circular Shortcut Icons Row
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, BorderBeige.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 8.dp)
                ) {
                    QuickActionCircle(
                        label = "الأذكار",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        bgColor = EmeraldRich,
                        onClick = { showAdhkarSheet = true },
                        testTag = "quick_adhkar"
                    )
                    QuickActionCircle(
                        label = "المحفوظات",
                        icon = Icons.Rounded.Bookmark,
                        bgColor = GoldMain,
                        onClick = onResumeBookmark,
                        testTag = "quick_bookmarks"
                    )
                    QuickActionCircle(
                        label = "التسميع",
                        icon = Icons.Rounded.Timer,
                        bgColor = Color(0xFF0E6852),
                        onClick = onOpenLiveCoach,
                        testTag = "quick_recite"
                    )
                    QuickActionCircle(
                        label = "التجويد",
                        icon = Icons.Rounded.Palette,
                        bgColor = EmeraldDeep,
                        onClick = onOpenTajweedGuide,
                        testTag = "quick_tajweed_guide"
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 8. «آية اليوم» Deep Emerald Feature Banner (un-truncated on all screen widths!)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmeraldDeep,
                border = BorderStroke(1.2.dp, GoldMain.copy(alpha = 0.65f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_ayah_of_day_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(EmeraldRich, EmeraldDeep, Color(0xFF052B1E)))
                        )
                        .padding(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x28E7C878))
                            .border(1.dp, GoldMain, RoundedCornerShape(12.dp))
                            .padding(horizontal = 9.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "آية اليوم",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = GoldLight,
                            maxLines = 1
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "﴿ وَرَتِّلِ ٱلْقُرْءَانَ تَرْتِيلًا ﴾",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AmiriQuranFontFamily,
                                fontSize = 16.5.sp,
                                lineHeight = 28.sp
                            ),
                            color = Color(0xFFFFF8E8),
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                        Text(
                            text = "سورة المزمل - الآية ٤",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontSize = 10.5.sp
                            ),
                            color = GoldLight.copy(alpha = 0.88f)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isAyahOfDayPlaying) Color(0xFFB33939) else GoldMain)
                            .border(1.4.dp, GoldLight, CircleShape)
                            .clickable { onPlayAyahOfDay(AYAH_OF_THE_DAY_GLOBAL) }
                            .testTag("home_play_ayah_of_day")
                    ) {
                        Icon(
                            imageVector = if (isAyahOfDayPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = "الاستماع لآية اليوم",
                            tint = if (isAyahOfDayPlaying) Color.White else EmeraldDeep,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(108.dp))
        }
    }

    if (showSearchSheet) {
        HomeSurahSearchSheet(
            allSurahs = allSurahs,
            onDismiss = { showSearchSheet = false },
            onSelectSurah = { surah ->
                showSearchSheet = false
                onOpenSurahInMushaf(surah, 1)
            }
        )
    }

    if (showAdhkarSheet) {
        AdhkarBottomSheet(onDismiss = { showAdhkarSheet = false })
    }

    if (showLegendSheet) {
        TajweedLegendSheet(
            isCreamPaper = true,
            onDismiss = { showLegendSheet = false }
        )
    }
}

@Composable
private fun HeroSmartSheikhCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmeraldRich,
        border = BorderStroke(1.2.dp, GoldMain.copy(alpha = 0.55f)),
        shadowElevation = 5.dp,
        modifier = modifier
            .heightIn(min = 148.dp)
            .clickable(onClick = onClick)
            .testTag("hero_card_smart_sheikh")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldRich, EmeraldMid)))
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val archPath = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, size.height * 0.45f)
                    quadraticTo(size.width * 0.12f, size.height * 0.25f, size.width * 0.22f, size.height)
                    close()
                }
                drawPath(archPath, GoldLight.copy(alpha = 0.06f))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "قسم الشيخ الذكي",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.5.sp
                        ),
                        color = Color(0xFFFFF8E8)
                    )
                    Text(
                        text = "اسأل، استمع، وتعلّم أحكام التلاوة والتفسير",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = CairoFontFamily,
                            fontSize = 11.8.sp,
                            lineHeight = 16.sp
                        ),
                        color = Color(0xE0EAE4D5)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldLight,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 5.dp, bottom = 5.dp)
                        ) {
                            Text(
                                text = "ابدأ المحادثة",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = EmeraldDeep
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldDeep)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(modifier = Modifier.size(102.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_sheikh_1797855296829),
                        contentDescription = "صورة الشيخ المعلم",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(96.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .border(2.5.dp, GoldLight, CircleShape)
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(27.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(GoldLight)
                            .border(1.dp, EmeraldDeep.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = EmeraldDeep,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-2).dp, y = (-2).dp)
                            .size(23.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF19A96A))
                            .border(2.dp, Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroTajweedMushafCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, BorderBeige),
        shadowElevation = 4.dp,
        modifier = modifier
            .heightIn(min = 158.dp)
            .clickable(onClick = onClick)
            .testTag("hero_card_tajweed_mushaf")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 14.dp)
            ) {
                Text(
                    text = "قسم مصحف التجويد",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = EmeraldDeep
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.90f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0A6457), Color(0xFF1D4B8F), Color(0xFFD9951F), Color(0xFFC81E1E))
                            )
                        )
                )
                Text(
                    text = "مصحف ملوّن بأحكام التجويد لتتعلم النطق الصحيح",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = CairoFontFamily,
                        fontSize = 11.2.sp,
                        lineHeight = 15.sp
                    ),
                    color = InkMuted
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldRich,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 5.dp, bottom = 5.dp)
                    ) {
                        Text(
                            text = "افتح المصحف",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(GoldLight)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = EmeraldDeep,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendMiniDot("قلقلة", TajweedRuleType.QALQALAH.paperColor)
                    LegendMiniDot("إدغام", TajweedRuleType.IDGHAM_WITH_GHUNNAH.paperColor)
                    LegendMiniDot("إخفاء", TajweedRuleType.IKHFA.paperColor)
                }
            }

            Box(
                modifier = Modifier
                    .width(136.dp)
                    .fillMaxHeight()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_tajweed_mushaf_1797855297751),
                    contentDescription = "مصحف التجويد الملون",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color.Transparent,
                                0.62f to Color.Transparent,
                                1.0f to CreamCard
                            )
                        )
                )
                // Inner bottom-right corner seal (BottomStart in RTL)
                Surface(
                    shape = CircleShape,
                    color = CreamCard,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, BorderBeige),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 8.dp, start = 6.dp)
                        .size(54.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            listOf(Color(0xFF1D4B8F), Color(0xFF0A6457), Color(0xFFC81E1E)).forEach { c ->
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "أحكام\nالتجويد",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 10.sp
                            ),
                            color = EmeraldDeep,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroUthmaniMushafCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CreamSand,
        border = BorderStroke(1.dp, GoldMain.copy(alpha = 0.55f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .heightIn(min = 152.dp)
            .clickable(onClick = onClick)
            .testTag("hero_card_uthmani_mushaf")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFFF0E1C2), Color(0xFFF9F1E2))))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 14.dp)
                ) {
                    Text(
                        text = "قسم المصحف العثماني",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = Color(0xFF3E2D12)
                    )
                    Text(
                        text = "المصحف بالرسم العثماني الأصيل كما في مصاحف المدينة",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = CairoFontFamily,
                            fontSize = 11.4.sp,
                            lineHeight = 15.5.sp
                        ),
                        color = Color(0xFF5D4B2F)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF7D5A1C),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 5.dp, bottom = 5.dp)
                        ) {
                            Text(
                                text = "تصفح المصحف",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFFFFF8E8)
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(GoldLight)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = Color(0xFF3E2D12),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .width(136.dp)
                        .fillMaxHeight()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_uthmani_mushaf_1797855297156),
                        contentDescription = "المصحف العثماني",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color.Transparent,
                                    0.62f to Color.Transparent,
                                    1.0f to Color(0xFFF0E1C2)
                                )
                            )
                    )
                    // Inner bottom-right gold seal (BottomStart in RTL)
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFBF3E2),
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.2.dp, GoldMain),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 8.dp, start = 6.dp)
                            .size(54.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = GoldDeep,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "الخط\nالعثماني",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 10.sp
                                ),
                                color = Color(0xFF4A3516),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendMiniDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = CairoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = InkDark
        )
    }
}

@Composable
private fun QuickActionCircle(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.4.dp, GoldLight.copy(alpha = 0.55f), CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFFFFF8E8),
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp
            ),
            color = InkDark
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeSurahSearchSheet(
    allSurahs: List<SurahInfo>,
    onDismiss: () -> Unit,
    onSelectSurah: (SurahInfo) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(allSurahs, query) {
        val q = query.trim()
        if (q.isEmpty()) allSurahs
        else allSurahs.filter {
            it.nameArabic.contains(q) || it.nameEnglish.contains(q, ignoreCase = true) || it.number.toString() == q
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CreamCanvas
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "اختر السورة للفتح في المصحف",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = EmeraldDeep
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث باسم السورة أو رقمها...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = EmeraldRich) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldRich,
                        unfocusedBorderColor = BorderBeige,
                        focusedContainerColor = CreamCard,
                        unfocusedContainerColor = CreamCard
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(filtered, key = { it.number }) { surah ->
                        val cleanName = surah.nameArabic.removePrefix("سُورَةُ ").removePrefix("سورة ").trim()
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CreamCard,
                            border = BorderStroke(1.dp, BorderBeige),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectSurah(surah) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldRich.copy(alpha = 0.12f))
                                    ) {
                                        Text(
                                            text = surah.number.toArabicIndicDigits(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = EmeraldRich
                                        )
                                    }
                                    Text(
                                        text = "سورة $cleanName",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        ),
                                        color = InkDark
                                    )
                                }
                                Text(
                                    text = "${surah.ayahCount.toArabicIndicDigits()} آيات",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdhkarBottomSheet(onDismiss: () -> Unit) {
    val adhkar = remember {
        listOf(
            "الاستعاذة قبل التلاوة" to "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ، بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ.",
            "آية الكرسي" to "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            "سيد الاستغفار" to "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            "دعاء تيسير الحفظ" to "اللَّهُمَّ افْتَحْ عَلَيْنَا حِكْمَتَكَ، وَانْشُرْ عَلَيْنَا رَحْمَتَكَ، وَذَكِّرْنَا مَا نَسِينَا.",
            "دعاء ختم التلاوة" to "اللَّهُمَّ ارْحَمْنِي بِالْقُرْآنِ، وَاجْعَلْهُ لِي إِمَاماً وَنُوراً وَهُدًى وَرَحْمَةً."
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CreamCanvas
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "أذكار التلاوة واليوم والليلة",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = EmeraldDeep
                )
                HorizontalDivider(color = BorderBeige)
                adhkar.forEach { (title, body) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CreamCard,
                        border = BorderStroke(1.dp, BorderBeige),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = EmeraldRich
                            )
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 17.sp,
                                    lineHeight = 27.sp
                                ),
                                color = InkDark
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatTodayHijriArabic(): String {
    return runCatching {
        val hijri = HijrahDate.from(LocalDate.now())
        val day = hijri.get(ChronoField.DAY_OF_MONTH)
        val month = hijri.get(ChronoField.MONTH_OF_YEAR)
        val year = hijri.get(ChronoField.YEAR)
        val months = arrayOf(
            "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
            "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
            "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
        )
        val mName = months.getOrElse(month - 1) { "" }
        "${day.toArabicIndicDigits()} $mName ${year.toArabicIndicDigits()} هـ"
    }.getOrDefault("تلاوة يومية")
}
