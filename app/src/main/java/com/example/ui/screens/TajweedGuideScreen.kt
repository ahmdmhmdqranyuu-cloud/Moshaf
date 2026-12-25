package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.tajweed.TajweedFilterGroup
import com.example.data.tajweed.TajweedRuleType
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.IbmPlexArabicFontFamily
import com.example.ui.theme.NotoNaskhArabicFontFamily
import kotlin.math.roundToInt

private val GuideEmeraldDeep = Color(0xFF073A28)
private val GuideEmeraldRich = Color(0xFF0B5138)
private val GuideEmeraldMid = Color(0xFF106A4A)
private val GuideCreamCanvas = Color(0xFFF6EFE2)
private val GuideCreamCard = Color(0xFFFCF8F0)
private val GuideBorderBeige = Color(0xFFDCCBA5)
private val GuideGoldLight = Color(0xFFE7C878)
private val GuideGoldMain = Color(0xFFD1A447)
private val GuideInkDark = Color(0xFF16271F)
private val GuideInkMuted = Color(0xFF535D56)

private enum class GuideCategory(val arabicLabel: String) {
    ALL("الكل"),
    QALQALAH("قلقلة"),
    IDGHAM("إدغام"),
    IKHFA("إخفاء"),
    IQLAB("إقلاب"),
    GHUNNAH("غنة"),
    MADD("المدود"),
    OTHERS("علامات عثمانية")
}

private data class TajweedExampleHighlight(
    val start: Int,
    val end: Int,
    val anchorIndex: Int,
    val label: String,
    val color: Color
)

private data class TajweedLesson(
    val id: String,
    val category: GuideCategory,
    val title: String,
    val timingHint: String,
    val color: Color,
    val simpleExplanation: String,
    val lettersLabel: String,
    val letters: List<String>,
    val uthmaniExample: String,
    val exampleRef: String,
    val exampleHighlights: List<TajweedExampleHighlight>,
    val tip: String,
    val practiceSurahNumber: Int,
    val practiceFilter: TajweedFilterGroup
)

private fun buildHighlight(
    text: String,
    needle: String,
    anchorChar: Char?,
    label: String,
    color: Color
): TajweedExampleHighlight? {
    val start = text.indexOf(needle)
    if (start < 0) return null
    val end = start + needle.length
    val anchor = if (anchorChar != null) {
        val local = needle.indexOf(anchorChar)
        if (local >= 0) start + local else start
    } else start
    return TajweedExampleHighlight(start, end, anchor, label, color)
}

private val TAJWEED_LESSONS: List<TajweedLesson> = listOf(
    TajweedLesson(
        id = "qalqalah",
        category = GuideCategory.QALQALAH,
        title = "القلقلة",
        timingHint = "اهتزاز عند السكون",
        color = TajweedRuleType.QALQALAH.paperColor,
        simpleExplanation = "اضطراب واهتزاز لطيف يظهر في صوت الحرف الساكن من حروف (قُطْبُ جَدّ) حتى يُسمع بوضوح، وتكون أقوى عند الوقف.",
        lettersLabel = "حروف القلقلة (٥):",
        letters = listOf("ق", "ط", "ب", "ج", "د"),
        uthmaniExample = "لَمْ يَلِدْ وَلَمْ يُولَدْ",
        exampleRef = "سورة الإخلاص • الآية ٣",
        exampleHighlights = listOfNotNull(
            buildHighlight("لَمْ يَلِدْ وَلَمْ يُولَدْ", "دْ", 'د', "قلقلة", TajweedRuleType.QALQALAH.paperColor),
            run {
                val t = "لَمْ يَلِدْ وَلَمْ يُولَدْ"
                val idx = t.lastIndexOf("دْ")
                if (idx >= 0) TajweedExampleHighlight(idx, idx + 2, idx, "قلقلة", TajweedRuleType.QALQALAH.paperColor) else null
            }
        ),
        tip = "تذكّر جمع الحروف في كلمتي: (قُطْبُ جَدّ).",
        practiceSurahNumber = 112,
        practiceFilter = TajweedFilterGroup.QALQALAH
    ),
    TajweedLesson(
        id = "idgham_ghunnah",
        category = GuideCategory.IDGHAM,
        title = "الإدغام بغنة",
        timingHint = "غنة حركتين",
        color = TajweedRuleType.IDGHAM_WITH_GHUNNAH.paperColor,
        simpleExplanation = "إدخال النون الساكنة أو التنوين في أحد حروف (يَنْمُو) بحيث يختفي صوت النون ويُسمع صوت غنة لطيف من الأنف (الخيشوم) مقدار حركتين.",
        lettersLabel = "حروفه (٤):",
        letters = listOf("ي", "ن", "م", "و"),
        uthmaniExample = "مِن نَّفْسٍ وَٰحِدَةٍ",
        exampleRef = "سورة النساء • الآية ١",
        exampleHighlights = listOfNotNull(
            buildHighlight("مِن نَّفْسٍ وَٰحِدَةٍ", "ن نَّ", 'ن', "إدغام بغنة", TajweedRuleType.IDGHAM_WITH_GHUNNAH.paperColor),
            buildHighlight("مِن نَّفْسٍ وَٰحِدَةٍ", "سٍ وَ", 'س', "إدغام بغنة", TajweedRuleType.IDGHAM_WITH_GHUNNAH.paperColor)
        ),
        tip = "الحرف الملوّن بالأخضر يدل على موضع دمج النون أو التنوين.",
        practiceSurahNumber = 4,
        practiceFilter = TajweedFilterGroup.IDGHAM
    ),
    TajweedLesson(
        id = "idgham_no_ghunnah",
        category = GuideCategory.IDGHAM,
        title = "الإدغام بغير غنة",
        timingHint = "إدغام كامل بلا غنة",
        color = TajweedRuleType.IDGHAM_WITHOUT_GHUNNAH.paperColor,
        simpleExplanation = "إدخال النون الساكنة أو التنوين في حرف اللام أو الراء إدغاماً كاملاً بحيث لا يبقى للنون ولا للغنة أي أثر.",
        lettersLabel = "حروفه (٢):",
        letters = listOf("ل", "ر"),
        uthmaniExample = "وَلَمْ يَكُن لَّهُۥ كُفُوًا",
        exampleRef = "سورة الإخلاص • الآية ٤",
        exampleHighlights = listOfNotNull(
            buildHighlight("وَلَمْ يَكُن لَّهُۥ كُفُوًا", "ن لَّ", 'ن', "إدغام بلا غنة", TajweedRuleType.IDGHAM_WITHOUT_GHUNNAH.paperColor)
        ),
        tip = "انطقها كأنها: (يَكُلَّهُ) دون صوت من الأنف.",
        practiceSurahNumber = 112,
        practiceFilter = TajweedFilterGroup.IDGHAM
    ),
    TajweedLesson(
        id = "idgham_shafawi",
        category = GuideCategory.IDGHAM,
        title = "الإدغام الشفوي",
        timingHint = "غنة حركتين",
        color = TajweedRuleType.IDGHAM_SHAFAWI.paperColor,
        simpleExplanation = "عندما تأتي ميم ساكنة وبعدها ميم متحركة تُدمجان معاً لتصيرا ميماً واحدة مشددة مع غنة مقدار حركتين.",
        lettersLabel = "الحرف:",
        letters = listOf("مْ + م"),
        uthmaniExample = "خَلَقَكُم مِّن نَّفْسٍ",
        exampleRef = "سورة النساء • الآية ١",
        exampleHighlights = listOfNotNull(
            buildHighlight("خَلَقَكُم مِّن نَّفْسٍ", "م مِّ", 'م', "إدغام شفوي", TajweedRuleType.IDGHAM_SHAFAWI.paperColor),
            buildHighlight("خَلَقَكُم مِّن نَّفْسٍ", "ن نَّ", 'ن', "إدغام بغنة", TajweedRuleType.IDGHAM_WITH_GHUNNAH.paperColor)
        ),
        tip = "تبقى الشفتان مطبقتين برفق أثناء الغنة.",
        practiceSurahNumber = 4,
        practiceFilter = TajweedFilterGroup.IDGHAM
    ),
    TajweedLesson(
        id = "ikhfa",
        category = GuideCategory.IKHFA,
        title = "الإخفاء الحقيقي",
        timingHint = "غنة حركتين",
        color = TajweedRuleType.IKHFA.paperColor,
        simpleExplanation = "نطق النون الساكنة أو التنوين بحالة وسط بين الإظهار والإدغام مع بقاء غنة مقدار حركتين، وتهيئة اللسان عند مخرج الحرف التالي.",
        lettersLabel = "حروفه (١٥ حرفاً):",
        letters = listOf("ت", "ث", "ج", "د", "ذ", "ز", "س", "ش", "ص", "ض", "ط", "ظ", "ف", "ق", "ك"),
        uthmaniExample = "مِن شَرِّ مَا خَلَقَ",
        exampleRef = "سورة الفلق • الآية ٢",
        exampleHighlights = listOfNotNull(
            buildHighlight("مِن شَرِّ مَا خَلَقَ", "ن شَ", 'ن', "إخفاء", TajweedRuleType.IKHFA.paperColor),
            buildHighlight("مِن شَرِّ مَا خَلَقَ", "قَ", 'ق', "قلقلة", TajweedRuleType.QALQALAH.paperColor)
        ),
        tip = "لا تضغط اللسان على مخرج النون، بل أخرج الغنة قبل الحرف التالي.",
        practiceSurahNumber = 113,
        practiceFilter = TajweedFilterGroup.IKHFA
    ),
    TajweedLesson(
        id = "ikhfa_shafawi",
        category = GuideCategory.IKHFA,
        title = "الإخفاء الشفوي",
        timingHint = "غنة حركتين",
        color = TajweedRuleType.IKHFA_SHAFAWI.paperColor,
        simpleExplanation = "إخفاء الميم الساكنة إذا جاء بعدها حرف الباء مع غنة لطيفة مقدار حركتين وتلامس خفيف للشفتين.",
        lettersLabel = "الحرف:",
        letters = listOf("مْ + ب"),
        uthmaniExample = "تَرْمِيهِم بِحِجَارَةٍ",
        exampleRef = "سورة الفيل • الآية ٤",
        exampleHighlights = listOfNotNull(
            buildHighlight("تَرْمِيهِم بِحِجَارَةٍ", "م بِ", 'م', "إخفاء شفوي", TajweedRuleType.IKHFA_SHAFAWI.paperColor)
        ),
        tip = "تجنب إطباق الشفتين بقوة عند النطق بالميم قبل الباء.",
        practiceSurahNumber = 105,
        practiceFilter = TajweedFilterGroup.IKHFA
    ),
    TajweedLesson(
        id = "iqlab",
        category = GuideCategory.IQLAB,
        title = "الإقلاب",
        timingHint = "غنة حركتين",
        color = TajweedRuleType.IQLAB.paperColor,
        simpleExplanation = "قلب النون الساكنة أو التنوين إلى ميم مخفاة مع غنة مقدار حركتين عند مجيء حرف الباء بعدها، وتُوضع فوقها في الرسم العثماني ميم صغيرة (ۢ).",
        lettersLabel = "حرف الإقلاب (١):",
        letters = listOf("ب"),
        uthmaniExample = "لَيُنبَذَنَّ فِى ٱلْحُطَمَةِ",
        exampleRef = "سورة الهمزة • الآية ٤",
        exampleHighlights = listOfNotNull(
            buildHighlight("لَيُنبَذَنَّ فِى ٱلْحُطَمَةِ", "نبَ", 'ن', "إقلاب", TajweedRuleType.IQLAB.paperColor),
            buildHighlight("لَيُنبَذَنَّ فِى ٱلْحُطَمَةِ", "نَّ", 'ن', "غنة", TajweedRuleType.GHUNNAH.paperColor)
        ),
        tip = "علامة الميم الصغيرة (ۢ) فوق النون أو التنوين تدل على الإقلاب فوراً.",
        practiceSurahNumber = 104,
        practiceFilter = TajweedFilterGroup.IQLAB
    ),
    TajweedLesson(
        id = "ghunnah",
        category = GuideCategory.GHUNNAH,
        title = "الغنة المشددة",
        timingHint = "حركتان وجوباً",
        color = TajweedRuleType.GHUNNAH.paperColor,
        simpleExplanation = "صوت جميل يخرج من الخيشوم (أعلى الأنف) عند نطق النون المشددة (نّ) أو الميم المشددة (مّ)، ويجب تطويله مقدار حركتين.",
        lettersLabel = "حروفها (٢):",
        letters = listOf("نّ", "مّ"),
        uthmaniExample = "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ",
        exampleRef = "سورة الناس • الآية ١",
        exampleHighlights = listOfNotNull(
            buildHighlight("قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ", "نّ", 'ن', "غنة", TajweedRuleType.GHUNNAH.paperColor),
            buildHighlight("قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ", "َا", 'ا', "مد جائز", TajweedRuleType.MADD_PERMISSIBLE.paperColor)
        ),
        tip = "كل نون أو ميم عليها شدّة في المصحف تُقرأ بغنة واضحة حركتين.",
        practiceSurahNumber = 114,
        practiceFilter = TajweedFilterGroup.GHUNNAH
    ),
    TajweedLesson(
        id = "madd_normal",
        category = GuideCategory.MADD,
        title = "المد الطبيعي والجائز",
        timingHint = "٢ إلى ٦ حركات",
        color = TajweedRuleType.MADD_NORMAL.paperColor,
        simpleExplanation = "إطالة الصوت بأحد حروف المد (ا، و، ي) أو الألف الخنجرية (ـٰ): يُمد الطبيعي حركتين، والجائز العارض للسكون ٢ أو ٤ أو ٦ حركات.",
        lettersLabel = "حروف المد (٣):",
        letters = listOf("ا", "و", "ي", "ـٰ"),
        uthmaniExample = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
        exampleRef = "سورة الفاتحة • الآية ٢",
        exampleHighlights = listOfNotNull(
            buildHighlight("ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ", "ٰ", 'ٰ', "مد طبيعي", TajweedRuleType.MADD_NORMAL.paperColor),
            buildHighlight("ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ", "ِي", 'ي', "مد جائز", TajweedRuleType.MADD_PERMISSIBLE.paperColor)
        ),
        tip = "الحركة تعادل تقريباً زمن قبض الإصبع أو بسطه باعتدال.",
        practiceSurahNumber = 1,
        practiceFilter = TajweedFilterGroup.MADD
    ),
    TajweedLesson(
        id = "madd_obligatory_lazim",
        category = GuideCategory.MADD,
        title = "المد الواجب واللازم",
        timingHint = "٤ - ٦ حركات",
        color = TajweedRuleType.MADD_LAZIM.paperColor,
        simpleExplanation = "إذا جاءت علامة المد (ٓ) فوق حرف المد: يُمد ٤-٥ حركات قبل الهمز (مد متصل)، ويُمد ٦ حركات لزوماً قبل الشدة (مد لازم).",
        lettersLabel = "علامته بالرسم العثماني:",
        letters = listOf("آ", "وٓ", "يٓ"),
        uthmaniExample = "وَلَا ٱلضَّآلِّينَ",
        exampleRef = "سورة الفاتحة • الآية ٧",
        exampleHighlights = listOfNotNull(
            buildHighlight("وَلَا ٱلضَّآلِّينَ", "آ", 'ا', "مد لازم", TajweedRuleType.MADD_LAZIM.paperColor),
            buildHighlight("وَلَا ٱلضَّآلِّينَ", "ِي", 'ي', "مد جائز", TajweedRuleType.MADD_PERMISSIBLE.paperColor)
        ),
        tip = "احرص على إشباع المد قبل الشدّة في (ٱلضَّآلِّينَ) ست حركات كاملة.",
        practiceSurahNumber = 1,
        practiceFilter = TajweedFilterGroup.MADD
    ),
    TajweedLesson(
        id = "uthmani_marks",
        category = GuideCategory.OTHERS,
        title = "علامات الرسم العثماني المساعدة",
        timingHint = "تسقط وصلاً أو لا تُلفظ",
        color = Color(0xFF5D6B75),
        simpleExplanation = "الحروف الرمادية في مصحف التجويد لا تُنطق في وصل الكلام، وتشمل همزة الوصل (ٱ) واللام الشمسية والحروف الصامتة، لتيسير القراءة الصحيحة دون توقف خاطئ.",
        lettersLabel = "العلامات:",
        letters = listOf("ٱ وصل", "ل شمسية", "اْ صامت"),
        uthmaniExample = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
        exampleRef = "سورة الفاتحة • الآية ١",
        exampleHighlights = listOfNotNull(
            buildHighlight("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "ٱلرَّ", 'ٱ', "لا يُنطق", Color(0xFF6B7780)),
            buildHighlight("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "ٰ", 'ٰ', "مد", TajweedRuleType.MADD_NORMAL.paperColor)
        ),
        tip = "كل حرف باللون الرمادي في مصحف التجويد يُكتب تبركاً بالرسم العثماني ولا يُلفظ وصلاً.",
        practiceSurahNumber = 1,
        practiceFilter = TajweedFilterGroup.ALL
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TajweedGuideScreen(
    onBack: () -> Unit,
    onPracticeInMushaf: (surahNumber: Int, filterGroup: TajweedFilterGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(GuideCategory.ALL) }
    val filteredLessons = remember(selectedCategory) {
        if (selectedCategory == GuideCategory.ALL) TAJWEED_LESSONS
        else TAJWEED_LESSONS.filter { it.category == selectedCategory }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(GuideCreamCanvas, Color(0xFFF2E8D5), GuideCreamCanvas)))
        ) {
            // Emerald & Gold Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(Brush.verticalGradient(listOf(GuideEmeraldDeep, GuideEmeraldRich, GuideEmeraldMid)))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val step = 38.dp.toPx()
                    val strokeColor = GuideGoldLight.copy(alpha = 0.08f)
                    for (r in 0..((size.height / step).toInt() + 1)) {
                        for (c in 0..((size.width / step).toInt() + 1)) {
                            val cx = c * step
                            val cy = r * step
                            val half = step * 0.40f
                            val p = Path().apply {
                                moveTo(cx, cy - half)
                                lineTo(cx + half, cy)
                                lineTo(cx, cy + half)
                                lineTo(cx - half, cy)
                                close()
                            }
                            drawPath(p, strokeColor, style = Stroke(width = 1.dp.toPx()))
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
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
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0x24FFFFFF))
                                .border(1.dp, GuideGoldLight.copy(alpha = 0.50f), CircleShape)
                                .clickable(onClick = onBack)
                                .testTag("tajweed_guide_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "رجوع",
                                tint = Color(0xFFFFF8E8),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(
                                text = "دليل أحكام التجويد",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFFFFF8E8)
                            )
                            Text(
                                text = "شرح مبسط لأحكام التلاوة وألوانها بالرسم العثماني",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = IbmPlexArabicFontFamily,
                                    fontSize = 11.sp
                                ),
                                color = GuideGoldLight.copy(alpha = 0.92f),
                                textAlign = TextAlign.Center
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0x24E7C878))
                                .border(1.dp, GuideGoldMain, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = GuideGoldLight,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Horizontal Filter Chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 2.dp)
                    ) {
                        GuideCategory.entries.forEach { cat ->
                            val selected = selectedCategory == cat
                            val dotColor = when (cat) {
                                GuideCategory.ALL -> GuideGoldLight
                                GuideCategory.QALQALAH -> TajweedRuleType.QALQALAH.darkColor
                                GuideCategory.IDGHAM -> TajweedRuleType.IDGHAM_WITH_GHUNNAH.darkColor
                                GuideCategory.IKHFA -> TajweedRuleType.IKHFA.darkColor
                                GuideCategory.IQLAB -> TajweedRuleType.IQLAB.darkColor
                                GuideCategory.GHUNNAH -> TajweedRuleType.GHUNNAH.darkColor
                                GuideCategory.MADD -> TajweedRuleType.MADD_NORMAL.darkColor
                                GuideCategory.OTHERS -> Color(0xFFC5CDD3)
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) GuideGoldLight else Color(0x26FFFFFF),
                                border = BorderStroke(1.dp, if (selected) GuideGoldLight else Color(0x45E7C878)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedCategory = cat }
                                    .testTag("guide_filter_${cat.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) GuideEmeraldDeep else dotColor)
                                    )
                                    Text(
                                        text = cat.arabicLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = IbmPlexArabicFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (selected) GuideEmeraldDeep else Color(0xFFFFF8E8),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (selectedCategory == GuideCategory.ALL) {
                    item {
                        QuickColorKeyCard()
                    }
                }

                items(filteredLessons, key = { it.id }) { lesson ->
                    TajweedLessonCard(
                        lesson = lesson,
                        onPracticeClick = { onPracticeInMushaf(lesson.practiceSurahNumber, lesson.practiceFilter) }
                    )
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = GuideEmeraldDeep,
                        border = BorderStroke(1.dp, GuideGoldMain.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x28E7C878))
                                    .border(1.dp, GuideGoldMain, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = GuideGoldLight,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "كيف تقرأ مصحف التجويد؟",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = IbmPlexArabicFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = GuideGoldLight
                                )
                                Text(
                                    text = "في مصحف التجويد يظهر اسم الحكم مباشرة فوق الحرف الملوّن، ومع الضغط على أي آية يظهر شرح أحكامها والتفسير الميسر وتلاوة القارئ.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = IbmPlexArabicFontFamily,
                                        lineHeight = 18.sp
                                    ),
                                    color = Color(0xEAF6F1E4)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickColorKeyCard() {
    val swatches = listOf(
        "قلقلة" to TajweedRuleType.QALQALAH.paperColor,
        "إدغام بغنة" to TajweedRuleType.IDGHAM_WITH_GHUNNAH.paperColor,
        "إدغام بلا غنة" to TajweedRuleType.IDGHAM_WITHOUT_GHUNNAH.paperColor,
        "إخفاء" to TajweedRuleType.IKHFA.paperColor,
        "إقلاب" to TajweedRuleType.IQLAB.paperColor,
        "غنة مشددة" to TajweedRuleType.GHUNNAH.paperColor,
        "المدود" to TajweedRuleType.MADD_NORMAL.paperColor,
        "صامت/وصل" to Color(0xFF6B7780)
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = GuideCreamCard,
        border = BorderStroke(1.dp, GuideBorderBeige),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = "دليل الألوان السريع",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = IbmPlexArabicFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = GuideEmeraldDeep
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                swatches.forEach { (name, color) ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = color.copy(alpha = 0.10f),
                        border = BorderStroke(0.9.dp, color.copy(alpha = 0.45f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = IbmPlexArabicFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                ),
                                color = color
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TajweedLessonCard(
    lesson: TajweedLesson,
    onPracticeClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = GuideCreamCard,
        border = BorderStroke(1.dp, lesson.color.copy(alpha = 0.45f)),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guide_lesson_${lesson.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            // Card Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(lesson.color)
                    )
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = IbmPlexArabicFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        ),
                        color = lesson.color
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = lesson.color.copy(alpha = 0.12f),
                    border = BorderStroke(0.8.dp, lesson.color.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = lesson.timingHint,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = IbmPlexArabicFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = lesson.color,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            // Simple Explanation
            Text(
                text = lesson.simpleExplanation,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = IbmPlexArabicFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 19.sp
                ),
                color = GuideInkDark
            )

            // Letters Row
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = lesson.lettersLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = IbmPlexArabicFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = GuideInkMuted
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    lesson.letters.forEach { letter ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(lesson.color.copy(alpha = 0.11f))
                                .border(0.8.dp, lesson.color.copy(alpha = 0.40f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = lesson.color
                            )
                        }
                    }
                }
            }

            // Live Uthmani Example with Colored Letter & Exact Rule Label Directly Above It
            AnnotatedUthmaniExampleBox(
                text = lesson.uthmaniExample,
                reference = lesson.exampleRef,
                highlights = lesson.exampleHighlights
            )

            // Quick Tip + Practice Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = GuideGoldMain,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = lesson.tip,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = IbmPlexArabicFontFamily,
                        fontSize = 11.sp
                    ),
                    color = GuideInkMuted,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = GuideEmeraldRich,
                modifier = Modifier
                    .align(Alignment.End)
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onPracticeClick)
                    .testTag("guide_practice_${lesson.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = GuideGoldLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "طبّق في مصحف التجويد",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = IbmPlexArabicFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun AnnotatedUthmaniExampleBox(
    text: String,
    reference: String,
    highlights: List<TajweedExampleHighlight>
) {
    val density = LocalDensity.current
    val annotated = remember(text, highlights) {
        buildAnnotatedString {
            append(text)
            addStyle(SpanStyle(color = Color(0xFF102026)), 0, text.length)
            highlights.forEach { h ->
                val s = h.start.coerceIn(0, text.length)
                val e = h.end.coerceIn(s, text.length)
                if (e > s) {
                    addStyle(
                        SpanStyle(
                            color = h.color,
                            background = h.color.copy(alpha = 0.14f)
                        ),
                        s,
                        e
                    )
                }
            }
        }
    }

    var textLayout by remember(annotated) { mutableStateOf<TextLayoutResult?>(null) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFDDEDF6))
            .border(1.dp, Color(0xFF9AC0D4), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = annotated,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = 26.sp,
                    lineHeight = 58.sp,
                    textAlign = TextAlign.Center,
                    textDirection = TextDirection.Rtl
                ),
                onTextLayout = { textLayout = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
            )

            val layout = textLayout
            if (layout != null && highlights.isNotEmpty()) {
                val topOffsetPx = with(density) { 16.dp.toPx() }
                val textMeasurer = rememberTextMeasurer()
                val labelStyle = remember {
                    TextStyle(
                        fontFamily = NotoNaskhArabicFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.8.sp,
                        lineHeight = 13.5.sp,
                        textDirection = TextDirection.Rtl,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                }
                val hPadPx = with(density) { 5.dp.toPx() }
                val badgeHeightPx = with(density) { 16.dp.toPx() }
                val placed = remember(layout, highlights, labelStyle) {
                    highlights.mapNotNull { h ->
                        val idx = h.anchorIndex.coerceIn(0, (text.length - 1).coerceAtLeast(0))
                        val bbox = runCatching { layout.getBoundingBox(idx) }.getOrNull() ?: return@mapNotNull null
                        val line = runCatching { layout.getLineForOffset(idx) }.getOrNull() ?: return@mapNotNull null
                        val baseline = layout.getLineBaseline(line)
                        val anchorX = if (bbox.width > 0.5f) (bbox.left + bbox.right) / 2f else bbox.left
                        val badgeW = textMeasurer.measure(text = h.label, style = labelStyle, maxLines = 1).size.width + hPadPx * 2f
                        val glyphTop = (baseline - with(density) { 21.dp.toPx() }).coerceAtLeast(layout.getLineTop(line))
                        val y = (topOffsetPx + glyphTop - badgeHeightPx - with(density) { 4.dp.toPx() })
                            .coerceAtLeast(with(density) { 1.dp.toPx() })
                        Triple(anchorX, y, Triple(badgeW, topOffsetPx + glyphTop, h))
                    }
                }

                // Physical LTR overlay so coordinates match TextLayoutResult.getBoundingBox accurately
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(modifier = Modifier.matchParentSize()) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            placed.forEach { (anchorX, y, info) ->
                                val (_, dotY, h) = info
                                val startY = y + badgeHeightPx - 1f
                                val endY = dotY.coerceAtLeast(startY + 2f)
                                drawLine(
                                    color = h.color.copy(alpha = 0.60f),
                                    start = Offset(anchorX, startY),
                                    end = Offset(anchorX, endY),
                                    strokeWidth = 0.9.dp.toPx()
                                )
                                drawCircle(
                                    color = h.color.copy(alpha = 0.92f),
                                    radius = 1.7.dp.toPx(),
                                    center = Offset(anchorX, endY)
                                )
                            }
                        }

                        placed.forEach { (anchorX, y, info) ->
                            val (badgeW, _, h) = info
                            val x = (anchorX - badgeW / 2f).coerceAtLeast(0f)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xD8E8F3F9))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = h.label,
                                    style = labelStyle.copy(color = h.color),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = reference,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = IbmPlexArabicFontFamily,
                fontSize = 10.5.sp
            ),
            color = Color(0xFF2E5C6E)
        )
    }
}
