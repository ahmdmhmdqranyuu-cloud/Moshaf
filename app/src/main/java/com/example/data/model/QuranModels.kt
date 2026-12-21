package com.example.data.model

enum class TajweedRuleCategory(val arabicTitle: String) {
    HARAKAT("التشكيل والحركات"),
    QALQALAH("القلقلة"),
    GHUNNAH("الغنة"),
    MADD("المدود"),
    NOON_MEEM("أحكام النون والميم الساكنتين"),
    TAFKHIM_TARQIQ("التفخيم والترقيق"),
    MAKHARIJ("مخارج الحروف وصفاتها"),
    WORD_ACCURACY("ضبط الكلمة القرآنية"),
    OTHER("أحكام أخرى")
}

enum class FindingSeverity(val arabicLabel: String) {
    CONFIRMED_ERROR("خطأ مؤكد"),
    NEEDS_SHEIKH("يحتاج مراجعة شيخ متخصص")
}

enum class QariOption(val id: String, val arabicName: String, val shortName: String, val styleLabel: String) {
    HUSARY("ar.husary", "محمود خليل الحصري", "الحصري", "مرتل واضح للتعليم والتجويد"),
    MINSHAWI("ar.minshawi", "محمد صديق المنشاوي", "المنشاوي", "مرتل متقن"),
    ABDUL_BASIT("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد", "عبد الباسط", "مرتل رصين"),
    ALAFASY("ar.alafasy", "مشاري راشد العفاسي", "العفاسي", "مرتل عذب"),
    MAHER("ar.mahermuaiqly", "ماهر المعيقلي", "المعيقلي", "إمام الحرم المكي"),
    SUDAIS("ar.abdurrahmaansudais", "عبد الرحمن السديس", "السديس", "تلاوة الحرم"),
    SHATRI("ar.shaatree", "أبو بكر الشاطري", "الشاطري", "تلاوة خاشعة")
}

enum class AyahRepeatMode(val count: Int, val labelArabic: String) {
    ONCE(1, "×١"),
    THREE(3, "×٣"),
    FIVE(5, "×٥"),
    INFINITE(-1, "∞");

    fun next(): AyahRepeatMode = when (this) {
        ONCE -> THREE
        THREE -> FIVE
        FIVE -> INFINITE
        INFINITE -> ONCE
    }
}

enum class CoachMode(val id: String, val arabicTitle: String, val arabicDesc: String) {
    STRICT_TAJWEED(
        id = "strict",
        arabicTitle = "تجويد متقن",
        arabicDesc = "تدقيق صارم في الحركات، القلقلة، الغنة، المدود، الإدغام، التفخيم والمخارج"
    ),
    BEGINNER_GENTLE(
        id = "gentle",
        arabicTitle = "ميسّر للمتعلمين",
        arabicDesc = "التركيز على سلامة الكلمات والحركات والمدود والغنة الأساسية بأسلوب مشجع"
    ),
    MEMORIZATION(
        id = "hifz",
        arabicTitle = "حفظ وتسميع",
        arabicDesc = "اختبار دقيق للإتقان اللفظي والتشكيل وتثبيت الحفظ دون إظهار أي آية مسبقاً"
    )
}

data class SurahInfo(
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val revelationType: String, // "Meccan" or "Medinan"
    val ayahCount: Int
)

data class AyahInfo(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val textUthmani: String
) {
    val words: List<String>
        get() = textUthmani.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
}

data class RecitationFinding(
    val id: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val wordIndex: Int,
    val wordUthmani: String,
    val letterOrHarakah: String,
    val ruleCategory: TajweedRuleCategory,
    val severity: FindingSeverity,
    val explanationArabic: String,
    val correctPronunciationGuide: String,
    val globalAyahNumber: Int
)

data class DimensionEvaluation(
    val category: TajweedRuleCategory,
    val statusLabel: String, // e.g., "متقن", "يحتاج تركيزاً", "يحتاج مراجعة شيخ", "لم يُرصد موضع"
    val notesArabic: String,
    val confirmedIssuesCount: Int,
    val uncertainIssuesCount: Int
)

data class RecitationReport(
    val id: Long = 0L,
    val timestampMillis: Long = System.currentTimeMillis(),
    val surahNumber: Int,
    val surahNameArabic: String,
    val startAyah: Int,
    val endAyah: Int,
    val correctWords: List<String>,
    val findings: List<RecitationFinding>,
    val dimensions: List<DimensionEvaluation>,
    val generalFeedbackArabic: String
)

enum class TutorSessionState {
    IDLE,
    LISTENING,
    PAUSED,
    ANALYZING
}

enum class AppTab(val route: String) {
    RECITE("recite"),
    SURAHS("surahs"),
    REPORT("report"),
    SETTINGS("settings")
}
