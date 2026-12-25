package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
        BoxWithConstraints(
            contentAlignment = Alignment.TopCenter,
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(CreamCanvas, Color(0xFFF3E9D7), CreamCanvas))
                )
        ) {
            val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            // Reserve clearance for CurvedBottomNavBar (66.dp) + elevated gold Quran orb (24.dp) + small breathing space
            val bottomDockClearance = navBottom + 94.dp
            val usableHeight = (maxHeight - statusTop - bottomDockClearance).coerceAtLeast(480.dp)
            val isCompact = usableHeight < 610.dp
            val isSpacious = usableHeight >= 710.dp

            val hPad = if (isCompact) 12.dp else 14.dp
            val sectionGap = when {
                isCompact -> 5.dp
                isSpacious -> 10.dp
                else -> 7.dp
            }
            val cardGap = when {
                isCompact -> 6.dp
                isSpacious -> 10.dp
                else -> 8.dp
            }
            val searchHeight = if (isCompact) 42.dp else 46.dp
            val searchOverlap = searchHeight / 2f
            val headerIconSize = if (isCompact) 36.dp else 40.dp
            val brandLogoSize = if (isCompact) 34.dp else 38.dp
            val quickCircleSize = if (isCompact) 36.dp else 42.dp
            val ayahBannerHeight = when {
                isCompact -> 54.dp
                isSpacious -> 66.dp
                else -> 58.dp
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp)
                    .padding(bottom = bottomDockClearance)
            ) {
                // 1. Compact Curved Deep Emerald Header Banner + Overlapping Pill Search Bar
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = searchOverlap)
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                            .background(Brush.verticalGradient(listOf(EmeraldDeep, EmeraldRich, EmeraldMid)))
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val step = 36.dp.toPx()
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
                                    drawPath(path, strokeColor, style = Stroke(width = 0.9.dp.toPx()))
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .padding(
                                    start = hPad,
                                    end = hPad,
                                    top = if (isCompact) 4.dp else 8.dp,
                                    bottom = searchOverlap + (if (isCompact) 6.dp else 10.dp)
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(headerIconSize)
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
                                        modifier = Modifier.size(if (isCompact) 18.dp else 19.dp)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 6.dp)
                                ) {
                                    Spacer(modifier = Modifier.weight(1f))
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(brandLogoSize)
                                            .clip(CircleShape)
                                            .background(EmeraldDeep)
                                            .border(1.5.dp, GoldMain, CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = GoldLight,
                                            modifier = Modifier.size(if (isCompact) 18.dp else 20.dp)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.Start) {
                                        Text(
                                            text = "الشيخ الذكي",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = AmiriFontFamily,
                                                fontSize = if (isCompact) 19.sp else 21.sp,
                                                fontWeight = FontWeight.Bold,
                                                lineHeight = if (isCompact) 21.sp else 23.sp
                                            ),
                                            color = Color(0xFFFFF8E8),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "نورٌ يهدي خطوك إلى القرآن",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = CairoFontFamily,
                                                fontSize = if (isCompact) 9.sp else 10.sp,
                                                lineHeight = 12.sp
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
                                        .size(headerIconSize)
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
                                        modifier = Modifier.size(if (isCompact) 18.dp else 19.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(if (isCompact) 4.dp else 8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "السلام عليكم ورحمة الله",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = if (isCompact) 15.5.sp else 17.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color(0xFFFFF8E8),
                                    maxLines = 1
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(24.dp)
                                            .height(1.dp)
                                            .background(GoldMain.copy(alpha = 0.7f))
                                    )
                                    Text(
                                        text = "واصل تلاوتك اليومية",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = CairoFontFamily,
                                            fontSize = if (isCompact) 10.sp else 11.sp
                                        ),
                                        color = Color(0xDDE8E2D0),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Floating Pill Search Bar straddling the curve
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CreamCard,
                        border = BorderStroke(1.1.dp, BorderBeige),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = hPad)
                            .height(searchHeight)
                            .clickable { showSearchSheet = true }
                            .testTag("home_search_bar")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(if (isCompact) 30.dp else 34.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldRich)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "بحث",
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Text(
                                    text = "ابحث عن سورة، آية، أو موضوع...",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = CairoFontFamily,
                                        fontSize = if (isCompact) 11.8.sp else 12.8.sp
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
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { onOpenLiveCoach() }
                                    .testTag("home_search_mic")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "بدء التسميع الصوتي",
                                    tint = GoldDeep,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(sectionGap))

                // 2. Compact Hijri Date Pill + Last Bookmark Resume Pill
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CreamCard,
                        border = BorderStroke(1.dp, BorderBeige),
                        shadowElevation = 1.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = if (isCompact) 5.dp else 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = GoldDeep,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = hijriLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isCompact) 10.sp else 10.8.sp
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
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onResumeBookmark() }
                            .testTag("home_resume_bookmark_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = if (isCompact) 5.dp else 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = EmeraldRich,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$bookmarkSurahName | آية ${bookmarkAyahNumber.toArabicIndicDigits()}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isCompact) 10.sp else 10.8.sp
                                ),
                                color = EmeraldDeep,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(sectionGap))

                // 3. Compact Section Header: الأقسام الرئيسية
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad + 2.dp)
                ) {
                    Text(
                        text = "الأقسام الرئيسية",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompact) 14.5.sp else 16.sp
                        ),
                        color = EmeraldDeep
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showSearchSheet = true }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "عرض الكل",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isCompact) 10.5.sp else 11.5.sp
                            ),
                            color = EmeraldRich
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = EmeraldRich,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompact) 4.dp else 6.dp))

                // 4-6. Proportionally Weighted 3 Hero Cards (fit remaining vertical height with ZERO scroll)
                Column(
                    verticalArrangement = Arrangement.spacedBy(cardGap),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                ) {
                    HeroSmartSheikhCard(
                        isCompact = isCompact,
                        onClick = onOpenLiveCoach,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )

                    HeroTajweedMushafCard(
                        isCompact = isCompact,
                        onClick = onOpenTajweedMushaf,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )

                    HeroUthmaniMushafCard(
                        isCompact = isCompact,
                        onClick = onOpenUthmaniMushaf,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(sectionGap))

                // 7. Compact Quick Circular Shortcut Icons Row
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CreamCard,
                    border = BorderStroke(1.dp, BorderBeige.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = if (isCompact) 6.dp else 8.dp, horizontal = 4.dp)
                    ) {
                        QuickActionCircle(
                            label = "الأذكار",
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            bgColor = EmeraldRich,
                            circleSize = quickCircleSize,
                            isCompact = isCompact,
                            onClick = { showAdhkarSheet = true },
                            testTag = "quick_adhkar"
                        )
                        QuickActionCircle(
                            label = "المحفوظات",
                            icon = Icons.Rounded.Bookmark,
                            bgColor = GoldMain,
                            circleSize = quickCircleSize,
                            isCompact = isCompact,
                            onClick = onResumeBookmark,
                            testTag = "quick_bookmarks"
                        )
                        QuickActionCircle(
                            label = "التسميع",
                            icon = Icons.Rounded.Timer,
                            bgColor = Color(0xFF0E6852),
                            circleSize = quickCircleSize,
                            isCompact = isCompact,
                            onClick = onOpenLiveCoach,
                            testTag = "quick_recite"
                        )
                        QuickActionCircle(
                            label = "التجويد",
                            icon = Icons.Rounded.Palette,
                            bgColor = EmeraldDeep,
                            circleSize = quickCircleSize,
                            isCompact = isCompact,
                            onClick = onOpenTajweedGuide,
                            testTag = "quick_tajweed_guide"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(sectionGap))

                // 8. Compact «آية اليوم» Deep Emerald Feature Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldDeep,
                    border = BorderStroke(1.1.dp, GoldMain.copy(alpha = 0.65f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .height(ayahBannerHeight)
                        .testTag("home_ayah_of_day_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(listOf(EmeraldRich, EmeraldDeep, Color(0xFF052B1E)))
                            )
                            .padding(horizontal = 10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x28E7C878))
                                .border(0.9.dp, GoldMain, RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = if (isCompact) 4.dp else 5.dp)
                        ) {
                            Text(
                                text = "آية اليوم",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isCompact) 11.5.sp else 12.5.sp
                                ),
                                color = GoldLight,
                                maxLines = 1
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = "﴿ وَرَتِّلِ ٱلْقُرْءَانَ تَرْتِيلًا ﴾",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = AmiriQuranFontFamily,
                                    fontSize = if (isCompact) 14.sp else 15.5.sp,
                                    lineHeight = if (isCompact) 20.sp else 23.sp
                                ),
                                color = Color(0xFFFFF8E8),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "سورة المزمل - الآية ٤",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CairoFontFamily,
                                    fontSize = if (isCompact) 9.sp else 10.sp
                                ),
                                color = GoldLight.copy(alpha = 0.88f),
                                maxLines = 1
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(if (isCompact) 36.dp else 40.dp)
                                .clip(CircleShape)
                                .background(if (isAyahOfDayPlaying) Color(0xFFB33939) else GoldMain)
                                .border(1.2.dp, GoldLight, CircleShape)
                                .clickable { onPlayAyahOfDay(AYAH_OF_THE_DAY_GLOBAL) }
                                .testTag("home_play_ayah_of_day")
                        ) {
                            Icon(
                                imageVector = if (isAyahOfDayPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = "الاستماع لآية اليوم",
                                tint = if (isAyahOfDayPlaying) Color.White else EmeraldDeep,
                                modifier = Modifier.size(if (isCompact) 20.dp else 22.dp)
                            )
                        }
                    }
                }
            }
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
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = EmeraldRich,
        border = BorderStroke(1.1.dp, GoldMain.copy(alpha = 0.55f)),
        shadowElevation = 3.dp,
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("hero_card_smart_sheikh")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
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
                    .fillMaxSize()
                    .padding(horizontal = if (isCompact) 11.dp else 14.dp, vertical = if (isCompact) 6.dp else 8.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp, Alignment.CenterVertically),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "قسم الشيخ الذكي",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompact) 15.sp else 17.sp
                        ),
                        color = Color(0xFFFFF8E8),
                        maxLines = 1
                    )
                    Text(
                        text = "اسأل، استمع، وتعلّم أحكام التلاوة والتفسير",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = CairoFontFamily,
                            fontSize = if (isCompact) 10.sp else 11.sp,
                            lineHeight = if (isCompact) 13.sp else 14.sp
                        ),
                        color = Color(0xE0EAE4D5),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldLight,
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(
                                start = if (isCompact) 10.dp else 12.dp,
                                end = 4.dp,
                                top = if (isCompact) 2.dp else 3.dp,
                                bottom = if (isCompact) 2.dp else 3.dp
                            )
                        ) {
                            Text(
                                text = "ابدأ المحادثة",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isCompact) 10.sp else 11.sp
                                ),
                                color = EmeraldDeep,
                                maxLines = 1
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(if (isCompact) 18.dp else 20.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldDeep)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                val avatarSize = if (isCompact) 66.dp else 78.dp
                Box(modifier = Modifier.size(avatarSize + 6.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_sheikh_1797855296829),
                        contentDescription = "صورة الشيخ المعلم",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(avatarSize)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .border(2.dp, GoldLight, CircleShape)
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(if (isCompact) 20.dp else 23.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(GoldLight)
                            .border(1.dp, EmeraldDeep.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = EmeraldDeep,
                            modifier = Modifier.size(if (isCompact) 12.dp else 14.dp)
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-2).dp, y = (-2).dp)
                            .size(if (isCompact) 18.dp else 20.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF19A96A))
                            .border(1.5.dp, Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroTajweedMushafCard(
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, BorderBeige),
        shadowElevation = 3.dp,
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("hero_card_tajweed_mushaf")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp, Alignment.CenterVertically),
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = if (isCompact) 11.dp else 13.dp,
                        end = 4.dp,
                        top = if (isCompact) 5.dp else 7.dp,
                        bottom = if (isCompact) 5.dp else 7.dp
                    )
            ) {
                Text(
                    text = "قسم مصحف التجويد",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isCompact) 14.5.sp else 16.sp
                    ),
                    color = EmeraldDeep,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0F4FA8), Color(0xFFB91C1C), Color(0xFFD9951F), Color(0xFF0A6457))
                            )
                        )
                )
                Text(
                    text = "رسم عثماني تقليدي بأحكام التجويد فوق الحروف",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = CairoFontFamily,
                        fontSize = if (isCompact) 9.8.sp else 10.6.sp,
                        lineHeight = if (isCompact) 12.5.sp else 13.5.sp
                    ),
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldRich,
                    shadowElevation = 1.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(
                            start = if (isCompact) 10.dp else 12.dp,
                            end = 4.dp,
                            top = if (isCompact) 2.dp else 3.dp,
                            bottom = if (isCompact) 2.dp else 3.dp
                        )
                    ) {
                        Text(
                            text = "افتح المصحف",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isCompact) 10.sp else 11.sp
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(if (isCompact) 18.dp else 20.dp)
                                .clip(CircleShape)
                                .background(GoldLight)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = EmeraldDeep,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendMiniDot("الحرف أزرق", Color(0xFF0F4FA8))
                    LegendMiniDot("الحكم أحمر", Color(0xFFB91C1C))
                }
            }

            Box(
                modifier = Modifier
                    .width(if (isCompact) 104.dp else 120.dp)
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
                                0.58f to Color.Transparent,
                                1.0f to CreamCard
                            )
                        )
                )
                Surface(
                    shape = CircleShape,
                    color = CreamCard,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, BorderBeige),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 6.dp, start = 4.dp)
                        .size(if (isCompact) 40.dp else 46.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(2.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            listOf(Color(0xFF0F4FA8), Color(0xFFB91C1C)).forEach { c ->
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                )
                            }
                        }
                        Text(
                            text = "أحكام\nالتجويد",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontSize = if (isCompact) 7.sp else 7.8.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 8.5.sp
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
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CreamSand,
        border = BorderStroke(1.dp, GoldMain.copy(alpha = 0.55f)),
        shadowElevation = 3.dp,
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("hero_card_uthmani_mushaf")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(Color(0xFFF0E1C2), Color(0xFFF9F1E2))))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp, Alignment.CenterVertically),
                    modifier = Modifier
                        .weight(1f)
                        .padding(
                            start = if (isCompact) 11.dp else 13.dp,
                            end = 4.dp,
                            top = if (isCompact) 5.dp else 7.dp,
                            bottom = if (isCompact) 5.dp else 7.dp
                        )
                ) {
                    Text(
                        text = "قسم المصحف العثماني",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompact) 14.5.sp else 16.sp
                        ),
                        color = Color(0xFF3E2D12),
                        maxLines = 1
                    )
                    Text(
                        text = "المصحف بالرسم العثماني الأصيل كما في مصاحف المدينة",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = CairoFontFamily,
                            fontSize = if (isCompact) 9.8.sp else 10.6.sp,
                            lineHeight = if (isCompact) 12.5.sp else 14.sp
                        ),
                        color = Color(0xFF5D4B2F),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF7D5A1C),
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(
                                start = if (isCompact) 10.dp else 12.dp,
                                end = 4.dp,
                                top = if (isCompact) 2.dp else 3.dp,
                                bottom = if (isCompact) 2.dp else 3.dp
                            )
                        ) {
                            Text(
                                text = "تصفح المصحف",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isCompact) 10.sp else 11.sp
                                ),
                                color = Color(0xFFFFF8E8),
                                maxLines = 1
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(if (isCompact) 18.dp else 20.dp)
                                    .clip(CircleShape)
                                    .background(GoldLight)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = Color(0xFF3E2D12),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .width(if (isCompact) 104.dp else 120.dp)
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
                                    0.58f to Color.Transparent,
                                    1.0f to Color(0xFFF0E1C2)
                                )
                            )
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFBF3E2),
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, GoldMain),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 6.dp, start = 4.dp)
                            .size(if (isCompact) 40.dp else 46.dp)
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
                                modifier = Modifier.size(if (isCompact) 11.dp else 12.dp)
                            )
                            Text(
                                text = "الخط\nالعثماني",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = if (isCompact) 7.sp else 7.8.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 8.5.sp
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
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = InkDark,
            maxLines = 1
        )
    }
}

@Composable
private fun QuickActionCircle(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: Color,
    circleSize: androidx.compose.ui.unit.Dp,
    isCompact: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 3.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(circleSize)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.2.dp, GoldLight.copy(alpha = 0.55f), CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFFFFF8E8),
                modifier = Modifier.size(if (isCompact) 18.dp else 20.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isCompact) 10.sp else 10.8.sp
            ),
            color = InkDark,
            maxLines = 1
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
