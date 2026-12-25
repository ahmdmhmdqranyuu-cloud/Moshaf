package com.example.data.tajweed

import androidx.compose.ui.graphics.Color

enum class TajweedFilterGroup(val arabicLabel: String) {
    ALL("الكل"),
    IDGHAM("إدغام"),
    QALQALAH("قلقلة"),
    IKHFA("إخفاء"),
    IQLAB("إقلاب"),
    GHUNNAH("غنة"),
    MADD("المدود")
}

enum class TajweedRuleType(
    val code: Char,
    val arabicName: String,
    val shortBadge: String,
    val countHint: String,
    val explanationArabic: String,
    val filterGroup: TajweedFilterGroup?,
    val darkColor: Color,
    val paperColor: Color,
    val isSecondaryVisual: Boolean = false
) {
    QALQALAH(
        code = 'q',
        arabicName = "قلقلة",
        shortBadge = "قلقلة",
        countHint = "اضطراب عند السكون",
        explanationArabic = "اهتزاز الحرف الساكن من حروف (ق ط ب ج د) عند نطقه؛ صغرى وسط الكلمة وكبرى عند الوقف.",
        filterGroup = TajweedFilterGroup.QALQALAH,
        darkColor = Color(0xFFFF6464),
        paperColor = Color(0xFFC81E1E)
    ),
    IDGHAM_WITH_GHUNNAH(
        code = 'a',
        arabicName = "إدغام بغنة",
        shortBadge = "إدغام بغنة",
        countHint = "حركتان",
        explanationArabic = "إدخال النون الساكنة أو التنوين في أحد حروف (ي ن م و) مع إخراج غنة من الخيشوم مقدار حركتين.",
        filterGroup = TajweedFilterGroup.IDGHAM,
        darkColor = Color(0xFF39D99B),
        paperColor = Color(0xFF0E7A56)
    ),
    IDGHAM_WITHOUT_GHUNNAH(
        code = 'u',
        arabicName = "إدغام بغير غنة",
        shortBadge = "إدغام بلا غنة",
        countHint = "إدغام كامل",
        explanationArabic = "إدخال النون الساكنة أو التنوين في اللام أو الراء إدغاماً كاملاً دون غنة.",
        filterGroup = TajweedFilterGroup.IDGHAM,
        darkColor = Color(0xFF7BE0C3),
        paperColor = Color(0xFF1F6E6E)
    ),
    IDGHAM_SHAFAWI(
        code = 'w',
        arabicName = "إدغام شفوي",
        shortBadge = "إدغام شفوي",
        countHint = "حركتان",
        explanationArabic = "إدغام الميم الساكنة في ميم متحركة بعدها بحيث تصيران ميماً واحدة مشددة مع غنة حركتين.",
        filterGroup = TajweedFilterGroup.IDGHAM,
        darkColor = Color(0xFF52E0B2),
        paperColor = Color(0xFF157A6E)
    ),
    IDGHAM_MUTAJANISAYN(
        code = 'd',
        arabicName = "إدغام متجانسين/متقاربين",
        shortBadge = "إدغام",
        countHint = "إدغام كامل",
        explanationArabic = "إدغام حرف ساكن في حرف مجانس أو مقارب له في المخرج ليُنطقا حرفاً واحداً مشدداً.",
        filterGroup = TajweedFilterGroup.IDGHAM,
        darkColor = Color(0xFF83D4A8),
        paperColor = Color(0xFF28724B)
    ),
    IKHFA(
        code = 'f',
        arabicName = "إخفاء حقيقي",
        shortBadge = "إخفاء",
        countHint = "حركتان",
        explanationArabic = "نطق النون الساكنة أو التنوين بصفة بين الإظهار والإدغام مع بقاء الغنة مقدار حركتين قبل حروف الإخفاء الخمسة عشر.",
        filterGroup = TajweedFilterGroup.IKHFA,
        darkColor = Color(0xFFC48CFF),
        paperColor = Color(0xFF7B1FA2)
    ),
    IKHFA_SHAFAWI(
        code = 'c',
        arabicName = "إخفاء شفوي",
        shortBadge = "إخفاء شفوي",
        countHint = "حركتان",
        explanationArabic = "إخفاء الميم الساكنة عند ملاقاتها حرف الباء مع غنة مقدار حركتين وتلامس لطيف للشفتين.",
        filterGroup = TajweedFilterGroup.IKHFA,
        darkColor = Color(0xFFEB8AE6),
        paperColor = Color(0xFF9C1D7F)
    ),
    IQLAB(
        code = 'i',
        arabicName = "إقلاب",
        shortBadge = "إقلاب",
        countHint = "حركتان",
        explanationArabic = "قلب النون الساكنة أو التنوين ميماً مخفاة مع غنة مقدار حركتين عند مجيء حرف الباء بعدها.",
        filterGroup = TajweedFilterGroup.IQLAB,
        darkColor = Color(0xFF4AD9FF),
        paperColor = Color(0xFF0077A8)
    ),
    GHUNNAH(
        code = 'g',
        arabicName = "غنة مشددة",
        shortBadge = "غنة",
        countHint = "حركتان",
        explanationArabic = "إظهار صوت الغنة من الخيشوم بمقدار حركتين في النون والميم المشددتين (نّ، مّ).",
        filterGroup = TajweedFilterGroup.GHUNNAH,
        darkColor = Color(0xFFFFAE42),
        paperColor = Color(0xFFD96400)
    ),
    MADD_NORMAL(
        code = 'n',
        arabicName = "مد طبيعي",
        shortBadge = "مد طبيعي",
        countHint = "حركتان",
        explanationArabic = "مد حرف المد (ا و ي) بمقدار حركتين عندما لا يأتي بعده همز أو سكون.",
        filterGroup = TajweedFilterGroup.MADD,
        darkColor = Color(0xFF7CA7FF),
        paperColor = Color(0xFF2B5FD9)
    ),
    MADD_PERMISSIBLE(
        code = 'p',
        arabicName = "مد جائز / عارض للسكون",
        shortBadge = "مد جائز",
        countHint = "٢ أو ٤ أو ٦ حركات",
        explanationArabic = "مد جائز منفصل أو عارض للسكون عند الوقف، يُمد بمقدار حركتين أو أربع أو ست حركات.",
        filterGroup = TajweedFilterGroup.MADD,
        darkColor = Color(0xFF6B84FF),
        paperColor = Color(0xFF2940B8)
    ),
    MADD_OBLIGATORY(
        code = 'o',
        arabicName = "مد واجب متصل",
        shortBadge = "مد واجب",
        countHint = "٤ - ٥ حركات",
        explanationArabic = "أن يأتي حرف المد والهمزة في كلمة واحدة، فيجب مده أربع أو خمس حركات (وفي الوقف ستاً).",
        filterGroup = TajweedFilterGroup.MADD,
        darkColor = Color(0xFF8C7DFF),
        paperColor = Color(0xFF3E1FAA)
    ),
    MADD_LAZIM(
        code = 'm',
        arabicName = "مد لازم",
        shortBadge = "مد لازم",
        countHint = "٦ حركات",
        explanationArabic = "أن يأتي بعد حرف المد سكون أصلي لازم (مشدد أو مخفف)، فيُمد ست حركات لزوماً.",
        filterGroup = TajweedFilterGroup.MADD,
        darkColor = Color(0xFF56C2FF),
        paperColor = Color(0xFF0A3D91)
    ),
    LAM_SHAMSIYYAH(
        code = 'l',
        arabicName = "لام شمسية",
        shortBadge = "لام شمسية",
        countHint = "لا تُنطق",
        explanationArabic = "لام التعريف المدغمة في الحرف الشمسي التالي لها، فتُكتب ولا تُلفظ.",
        filterGroup = null,
        darkColor = Color(0xFF9BA8A2),
        paperColor = Color(0xFF888277),
        isSecondaryVisual = true
    ),
    HAMZAT_WASL(
        code = 'h',
        arabicName = "همزة وصل",
        shortBadge = "همزة وصل",
        countHint = "تسقط وصلاً",
        explanationArabic = "همزة يُنطق بها عند البدء بالكلمة وتسقط عند الوصل بما قبلها.",
        filterGroup = null,
        darkColor = Color(0xFF8F9C96),
        paperColor = Color(0xFF918A7E),
        isSecondaryVisual = true
    ),
    SILENT(
        code = 's',
        arabicName = "حرف صامت",
        shortBadge = "صامت",
        countHint = "لا يُلفظ",
        explanationArabic = "حرف مرسوم في الرسم العثماني لا يُنطق به في الوصل.",
        filterGroup = null,
        darkColor = Color(0xFF8A9490),
        paperColor = Color(0xFF999286),
        isSecondaryVisual = true
    );

    companion object {
        fun fromCode(code: Char): TajweedRuleType? = when (code.lowercaseChar()) {
            'q' -> QALQALAH
            'a' -> IDGHAM_WITH_GHUNNAH
            'u' -> IDGHAM_WITHOUT_GHUNNAH
            'w' -> IDGHAM_SHAFAWI
            'd', 'b' -> IDGHAM_MUTAJANISAYN
            'f' -> IKHFA
            'c' -> IKHFA_SHAFAWI
            'i' -> IQLAB
            'g' -> GHUNNAH
            'n' -> MADD_NORMAL
            'p' -> MADD_PERMISSIBLE
            'o' -> MADD_OBLIGATORY
            'm' -> MADD_LAZIM
            'l' -> LAM_SHAMSIYYAH
            'h' -> HAMZAT_WASL
            's' -> SILENT
            else -> null
        }

        val primaryLegendRules: List<TajweedRuleType> = listOf(
            QALQALAH,
            IDGHAM_WITH_GHUNNAH,
            IDGHAM_WITHOUT_GHUNNAH,
            IDGHAM_SHAFAWI,
            IKHFA,
            IKHFA_SHAFAWI,
            IQLAB,
            GHUNNAH,
            MADD_LAZIM,
            MADD_OBLIGATORY,
            MADD_PERMISSIBLE,
            MADD_NORMAL,
            LAM_SHAMSIYYAH,
            HAMZAT_WASL
        )
    }
}

data class TajweedSpan(
    val start: Int,
    val end: Int,
    val rule: TajweedRuleType,
    val fragment: String,
    val wordContext: String
)

data class ParsedTajweedAyah(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val plainText: String,
    val spans: List<TajweedSpan>,
    val isEstimatedFallback: Boolean = false
) {
    /** Unique rule badges prioritized for display beneath the ayah (e.g. قلقلة، إدغام، إخفاء، غنة، إقلاب، مد). */
    val primaryRuleBadges: List<TajweedSpan>
        get() = spans
            .filter { !it.rule.isSecondaryVisual }
            .distinctBy { "${it.rule.name}:${it.wordContext}" }

    val primaryRuleTypes: List<TajweedRuleType>
        get() = spans
            .map { it.rule }
            .filter { !it.isSecondaryVisual }
            .distinct()
}

data class TajweedWordLabel(
    val text: String,
    val filterGroup: TajweedFilterGroup?,
    val darkColor: Color,
    val paperColor: Color,
    val ruleType: TajweedRuleType? = null
)

data class TajweedWordSubSpan(
    val start: Int,
    val end: Int,
    val rule: TajweedRuleType
)

data class TajweedWordToken(
    val word: String,
    val ayahNumber: Int,
    val globalNumber: Int,
    val subSpans: List<TajweedWordSubSpan>,
    val labels: List<TajweedWordLabel>,
    val isAyahEnd: Boolean = false
)

private val WORD_REGEX = Regex("\\S+")
private val THROAT_LETTERS = setOf('ء', 'أ', 'إ', 'آ', 'ؤ', 'ئ', 'ه', 'ع', 'ح', 'غ', 'خ')
private val TAFKHEEM_RAA_MARKS = setOf('\u064E', '\u064B', '\u064F', '\u064C') // fathah, tanween fath, dammah, tanween damm
private val SUKUN_CHARS = setOf('\u0652', '\u06E1')
private val KASRAH_CHARS = setOf('\u0650', '\u064D')
private val ARABIC_LETTER_RANGE = '\u0621'..'\u064A'

private fun isBaseArabicLetter(ch: Char): Boolean = ch in ARABIC_LETTER_RANGE || ch == 'ٱ'

private fun stripTashkeelForWordMatch(word: String): String =
    word.filter { isBaseArabicLetter(it) }.replace('ٱ', 'ا')

private fun lastVowelBefore(text: String, index: Int): Char? {
    var i = index - 1
    while (i >= 0) {
        val c = text[i]
        if (c in listOf('\u064E', '\u064B', '\u064F', '\u064C', '\u0650', '\u064D')) return c
        if (isBaseArabicLetter(c)) return null
        i--
    }
    return null
}

private fun shortPrintedLabel(rule: TajweedRuleType): String = when (rule) {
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
    TajweedRuleType.MADD_PERMISSIBLE -> "مد ٢-٦"
    TajweedRuleType.MADD_OBLIGATORY -> "مد ٤-٥"
    TajweedRuleType.MADD_LAZIM -> "مد ٦"
    else -> ""
}

private fun printedPaperColor(rule: TajweedRuleType): Color = when (rule) {
    TajweedRuleType.QALQALAH -> Color(0xFF0A6457)
    TajweedRuleType.IDGHAM_WITH_GHUNNAH,
    TajweedRuleType.IDGHAM_WITHOUT_GHUNNAH,
    TajweedRuleType.IDGHAM_SHAFAWI,
    TajweedRuleType.IDGHAM_MUTAJANISAYN -> Color(0xFF7A3E10)
    TajweedRuleType.IKHFA,
    TajweedRuleType.IKHFA_SHAFAWI -> Color(0xFF1D4B8F)
    TajweedRuleType.IQLAB -> Color(0xFF005E8A)
    TajweedRuleType.GHUNNAH -> Color(0xFF841958)
    TajweedRuleType.MADD_NORMAL,
    TajweedRuleType.MADD_PERMISSIBLE,
    TajweedRuleType.MADD_OBLIGATORY,
    TajweedRuleType.MADD_LAZIM -> Color(0xFF11408A)
    else -> rule.paperColor
}

/**
 * Splits a parsed Tajweed ayah into individual word tokens with:
 * - exact intra-word Tajweed letter spans
 * - concise interlinear micro-labels placed directly above the word (printed-Mushaf style)
 * including تفخيم اللام، تفخيم الراء، إظهار، مد عوض، إدغام، قلقلة، إخفاء، إقلاب، غنة، ومدود.
 */
fun ParsedTajweedAyah.toWordTokens(): List<TajweedWordToken> {
    val matches = WORD_REGEX.findAll(plainText).toList()
    if (matches.isEmpty()) return emptyList()

    val tokens = mutableListOf<TajweedWordToken>()
    matches.forEachIndexed { idx, match ->
        val wStart = match.range.first
        val wEnd = match.range.last + 1
        val word = match.value
        val isLastWord = idx == matches.lastIndex
        val nextWord = matches.getOrNull(idx + 1)?.value

        val subSpans = mutableListOf<TajweedWordSubSpan>()
        val labels = mutableListOf<TajweedWordLabel>()

        fun addLabel(label: TajweedWordLabel) {
            if (labels.none { it.text == label.text }) {
                labels.add(label)
            }
        }

        // 1. Map official Tajweed spans overlapping this word
        for (span in spans) {
            val overlapStart = maxOf(wStart, span.start)
            val overlapEnd = minOf(wEnd, span.end)
            if (overlapEnd <= overlapStart) continue

            val localStart = overlapStart - wStart
            val localEnd = overlapEnd - wStart
            subSpans.add(TajweedWordSubSpan(localStart, localEnd, span.rule))

            if (!span.rule.isSecondaryVisual) {
                val labelText = shortPrintedLabel(span.rule)
                if (labelText.isNotEmpty()) {
                    // For madd iwad (tanween fathah at end of ayah with trailing alef)
                    val finalLabel = if (isLastWord && span.rule == TajweedRuleType.MADD_NORMAL &&
                        word.contains('\u064B') && (word.endsWith('ا') || word.endsWith('ى'))
                    ) {
                        "مد عوض"
                    } else {
                        labelText
                    }
                    addLabel(
                        TajweedWordLabel(
                            text = finalLabel,
                            filterGroup = span.rule.filterGroup,
                            darkColor = span.rule.darkColor,
                            paperColor = printedPaperColor(span.rule),
                            ruleType = span.rule
                        )
                    )
                }
            }
        }

        // 2. Printed-Mushaf bonus micro-labels (تفخيم اللام، تفخيم الراء، إظهار، مد عوض)
        val skeleton = stripTashkeelForWordMatch(word)
        if (labels.size < 2 && (skeleton == "الله" || skeleton == "والله" || skeleton == "بالله" || skeleton == "تالله" || skeleton == "فالله" || skeleton == "لله")) {
            val prevWord = matches.getOrNull(idx - 1)?.value
            val prevChar = if (skeleton == "لله" || skeleton == "بالله") '\u0650' else {
                prevWord?.let { lastVowelBefore(it, it.length) }
            }
            val isMuraqqaq = prevChar in KASRAH_CHARS || skeleton == "بالله" || skeleton == "لله"
            if (!isMuraqqaq) {
                addLabel(
                    TajweedWordLabel(
                        text = "تفخيم اللام",
                        filterGroup = null,
                        darkColor = Color(0xFFFF8AA1),
                        paperColor = Color(0xFFA3324D)
                    )
                )
            }
        }

        if (labels.size < 2 && isLastWord && word.contains('\u064B') &&
            (word.endsWith('ا') || word.endsWith('ى') || word.endsWith("\u064Bا"))
        ) {
            addLabel(
                TajweedWordLabel(
                    text = "مد عوض",
                    filterGroup = TajweedFilterGroup.MADD,
                    darkColor = TajweedRuleType.MADD_NORMAL.darkColor,
                    paperColor = Color(0xFF1A589E),
                    ruleType = TajweedRuleType.MADD_NORMAL
                )
            )
        }

        // Izhar (noon sakinah or tanween followed by a throat letter)
        if (labels.size < 2 && nextWord != null) {
            val nextFirstLetter = nextWord.firstOrNull { isBaseArabicLetter(it) }
            val endsWithTanween = word.any { it == '\u064B' || it == '\u064C' || it == '\u064D' }
            val hasNoonSakinahEnd = word.contains("نْ") || word.contains("نۡ") ||
                (skeleton.endsWith('ن') && !word.takeLast(2).any { it in listOf('\u064E', '\u064F', '\u0650', '\u0651') })
            if ((endsWithTanween || hasNoonSakinahEnd) && nextFirstLetter != null &&
                nextFirstLetter in THROAT_LETTERS &&
                labels.none { it.filterGroup == TajweedFilterGroup.IDGHAM || it.filterGroup == TajweedFilterGroup.IKHFA || it.filterGroup == TajweedFilterGroup.IQLAB }
            ) {
                addLabel(
                    TajweedWordLabel(
                        text = "إظهار",
                        filterGroup = null,
                        darkColor = Color(0xFFB6C7A9),
                        paperColor = Color(0xFF4F5E48)
                    )
                )
            }
        }

        // Tafkheem al-Raa (only when space permits so labels stay clean and readable)
        if (labels.isEmpty()) {
            val rIdx = word.indexOf('ر')
            if (rIdx >= 0) {
                val rTail = word.substring(rIdx + 1).takeWhile { !isBaseArabicLetter(it) }
                val hasFathahOrDammah = rTail.any { it in TAFKHEEM_RAA_MARKS }
                val hasSukunAfterThick = rTail.any { it in SUKUN_CHARS } && lastVowelBefore(word, rIdx) in TAFKHEEM_RAA_MARKS
                if (hasFathahOrDammah || hasSukunAfterThick) {
                    addLabel(
                        TajweedWordLabel(
                            text = "تفخيم الراء",
                            filterGroup = null,
                            darkColor = Color(0xFFFF8AA1),
                            paperColor = Color(0xFFA3324D)
                        )
                    )
                }
            }
        }

        // Keep at most 2 concise labels per word so lines align like a printed Mushaf
        val prioritizedLabels = labels
            .sortedByDescending { if (it.ruleType != null) 1 else 0 }
            .take(2)

        tokens.add(
            TajweedWordToken(
                word = word,
                ayahNumber = numberInSurah,
                globalNumber = globalNumber,
                subSpans = subSpans,
                labels = prioritizedLabels,
                isAyahEnd = isLastWord
            )
        )
    }

    return tokens
}

object TajweedMarkupParser {

    // Official AlQuran Cloud `quran-tajweed` tag format: [code:optNum[text] OR [code[text]
    private val TOKEN_REGEX = Regex("\\[([a-zA-Z])(?::\\d+)?\\[([^\\]]*)]")
    private val STRAY_TAG_OPEN = Regex("\\[[a-zA-Z](?::\\d+)?\\[")

    fun parse(
        surahNumber: Int,
        numberInSurah: Int,
        globalNumber: Int,
        markup: String
    ): ParsedTajweedAyah {
        val builder = StringBuilder()
        val rawRanges = mutableListOf<Triple<Int, Int, TajweedRuleType>>()

        var cursor = 0
        for (match in TOKEN_REGEX.findAll(markup)) {
            if (match.range.first > cursor) {
                val gap = markup.substring(cursor, match.range.first)
                    .replace(STRAY_TAG_OPEN, "")
                    .replace("]", "")
                builder.append(gap)
            }

            val codeChar = match.groupValues[1].firstOrNull()
            val innerText = match.groupValues[2]
            val rule = codeChar?.let { TajweedRuleType.fromCode(it) }

            val start = builder.length
            builder.append(innerText)
            val end = builder.length

            if (rule != null && end > start) {
                rawRanges.add(Triple(start, end, rule))
            }

            cursor = match.range.last + 1
        }

        if (cursor < markup.length) {
            val tail = markup.substring(cursor)
                .replace(STRAY_TAG_OPEN, "")
                .replace("]", "")
            builder.append(tail)
        }

        val plainText = builder.toString().trim()
        // Re-align offsets if leading whitespace was trimmed
        val leadingTrim = builder.indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
        val spans = rawRanges.mapNotNull { (rawStart, rawEnd, rule) ->
            val s = (rawStart - leadingTrim).coerceIn(0, plainText.length)
            val e = (rawEnd - leadingTrim).coerceIn(0, plainText.length)
            if (e <= s) return@mapNotNull null
            TajweedSpan(
                start = s,
                end = e,
                rule = rule,
                fragment = plainText.substring(s, e),
                wordContext = extractWordContext(plainText, s, e)
            )
        }

        return ParsedTajweedAyah(
            surahNumber = surahNumber,
            numberInSurah = numberInSurah,
            globalNumber = globalNumber,
            plainText = plainText,
            spans = spans,
            isEstimatedFallback = false
        )
    }

    /**
     * Lightweight offline fallback analyzer when `quran-tajweed` markup hasn't been cached yet.
     * Detects core visible rules (Ghunnah, Qalqalah, Iqlab, Idgham, Ikhfa, Madd, Lam Shamsiyah)
     * directly from Uthmani diacritics.
     */
    fun analyzeUthmaniFallback(
        surahNumber: Int,
        numberInSurah: Int,
        globalNumber: Int,
        uthmaniText: String
    ): ParsedTajweedAyah {
        val text = uthmaniText.trim()
        val spans = mutableListOf<TajweedSpan>()
        val used = BooleanArray(text.length)

        fun tryAdd(start: Int, end: Int, rule: TajweedRuleType) {
            if (start < 0 || end > text.length || end <= start) return
            for (i in start until end) {
                if (used[i]) return
            }
            for (i in start until end) used[i] = true
            spans.add(
                TajweedSpan(
                    start = start,
                    end = end,
                    rule = rule,
                    fragment = text.substring(start, end),
                    wordContext = extractWordContext(text, start, end)
                )
            )
        }

        val qalqalahLetters = setOf('ق', 'ط', 'ب', 'ج', 'د')
        val idghamWithGhunnah = setOf('ي', 'ن', 'م', 'و')
        val idghamWithoutGhunnah = setOf('ل', 'ر')
        val ikhfaLetters = setOf('ت', 'ث', 'ج', 'د', 'ذ', 'ز', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ف', 'ق', 'ك')
        val sukunMarks = setOf('\u0652', '\u06E1')
        val tanweenMarks = setOf('\u064B', '\u064C', '\u064D')
        val shaddah = '\u0651'
        val maddTilde = '\u0653'
        val iqlabMeem = '\u06E2'

        fun isArabicLetter(ch: Char): Boolean = ch in '\u0621'..'\u064A' || ch == 'ٱ'
        fun nextBaseLetterIndex(fromIdx: Int): Int {
            var idx = fromIdx
            while (idx < text.length && !isArabicLetter(text[idx])) idx++
            return if (idx < text.length) idx else -1
        }
        fun clusterEnd(startIdx: Int): Int {
            var idx = startIdx + 1
            while (idx < text.length && !isArabicLetter(text[idx]) && !text[idx].isWhitespace()) idx++
            return idx
        }

        var i = 0
        while (i < text.length) {
            val ch = text[i]
            if (!isArabicLetter(ch)) {
                i++
                continue
            }
            val cEnd = clusterEnd(i)
            val cluster = text.substring(i, cEnd)
            val hasSukun = cluster.any { it in sukunMarks }
            val hasShaddah = cluster.contains(shaddah)
            val hasTanween = cluster.any { it in tanweenMarks }
            val hasIqlabMeem = cluster.contains(iqlabMeem)
            val hasMaddTilde = cluster.contains(maddTilde)
            val nextIdx = nextBaseLetterIndex(cEnd)
            val nextChar = if (nextIdx >= 0) text[nextIdx] else null

            when {
                // Iqlab (small high meem or noon/tanween before ba)
                hasIqlabMeem || ((ch == 'ن' && !cluster.any { it in listOf('\u064E', '\u064F', '\u0650') } || hasTanween) && nextChar == 'ب') -> {
                    tryAdd(i, cEnd, TajweedRuleType.IQLAB)
                }

                // Ghunnah on Noon / Meem Mushaddadah
                (ch == 'ن' || ch == 'م') && hasShaddah -> {
                    tryAdd(i, cEnd, TajweedRuleType.GHUNNAH)
                }

                // Noon Sakinah / Tanween rules
                (ch == 'ن' && (hasSukun || (cluster.length == 1 && nextIdx >= 0))) || hasTanween -> {
                    val spanEnd = if (nextIdx >= 0 && nextChar != null &&
                        (nextChar in idghamWithGhunnah || nextChar in idghamWithoutGhunnah || nextChar in ikhfaLetters)
                    ) {
                        clusterEnd(nextIdx)
                    } else cEnd

                    when {
                        nextChar in idghamWithGhunnah -> tryAdd(i, spanEnd, TajweedRuleType.IDGHAM_WITH_GHUNNAH)
                        nextChar in idghamWithoutGhunnah -> tryAdd(i, spanEnd, TajweedRuleType.IDGHAM_WITHOUT_GHUNNAH)
                        nextChar in ikhfaLetters -> tryAdd(i, spanEnd, TajweedRuleType.IKHFA)
                    }
                }

                // Meem Sakinah rules
                ch == 'م' && hasSukun && nextChar != null -> {
                    when (nextChar) {
                        'ب' -> tryAdd(i, clusterEnd(nextIdx), TajweedRuleType.IKHFA_SHAFAWI)
                        'م' -> tryAdd(i, clusterEnd(nextIdx), TajweedRuleType.IDGHAM_SHAFAWI)
                    }
                }

                // Madd Obligatory / Lazim (maddah sign U+0653)
                hasMaddTilde -> {
                    val isLazim = nextIdx >= 0 && clusterEnd(nextIdx).let { text.substring(nextIdx, it).contains(shaddah) }
                    tryAdd(i, cEnd, if (isLazim) TajweedRuleType.MADD_LAZIM else TajweedRuleType.MADD_OBLIGATORY)
                }

                // Qalqalah (sukun inside ayah OR final base letter of ayah)
                ch in qalqalahLetters && (hasSukun || (nextIdx == -1 && !hasShaddah)) -> {
                    tryAdd(i, cEnd, TajweedRuleType.QALQALAH)
                }
            }
            i = cEnd
        }

        return ParsedTajweedAyah(
            surahNumber = surahNumber,
            numberInSurah = numberInSurah,
            globalNumber = globalNumber,
            plainText = text,
            spans = spans.sortedBy { it.start },
            isEstimatedFallback = true
        )
    }

    private fun extractWordContext(text: String, start: Int, end: Int): String {
        var left = start
        while (left > 0 && !text[left - 1].isWhitespace()) left--
        var right = end
        while (right < text.length && !text[right].isWhitespace()) right++
        // If span crosses a space (like idgham/ikhfa across 2 words), keep both words cleanly!
        return text.substring(left, right).trim()
    }
}

/**
 * Verified Tajweed-annotated Uthmani text pre-bundled for offline first launch
 * (Surahs 1, 112, 113, 114). All other Surahs (2–111) fetch `quran-tajweed` from
 * api.alquran.cloud and cache permanently in Room.
 */
object BundledTajweedData {
    val bundledMarkup: Map<Int, List<Triple<Int, Int, String>>> = mapOf(
        // Surah 1: Al-Fatihah
        1 to listOf(
            Triple(1, 1, "بِسْمِ [h:1[ٱ]للَّهِ [h:2[ٱ][l[ل]رَّحْمَ[n[ـٰ]نِ [h:3[ٱ][l[ل]رَّح[p[ِي]مِ"),
            Triple(2, 2, "ٱلْحَمْدُ لِلَّهِ رَبِّ [h:4[ٱ]لْعَ[n[ـٰ]لَم[p[ِي]نَ"),
            Triple(3, 3, "ٱ[l[ل]رَّحْمَ[n[ـٰ]نِ [h:3[ٱ][l[ل]رَّح[p[ِي]مِ"),
            Triple(4, 4, "مَ[n[ـٰ]لِكِ يَوْمِ [h:5[ٱ][l[ل]دّ[p[ِي]نِ"),
            Triple(5, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَع[p[ِي]نُ"),
            Triple(6, 6, "ٱهْدِنَا [h:6[ٱ][l[ل]صِّرَ[n[ٰ]طَ [h:7[ٱ]لْمُسْتَق[p[ِي]مَ"),
            Triple(7, 7, "صِرَ[n[ٰ]طَ [h:8[ٱ]لَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ [h:9[ٱ]لْمَغْضُوبِ عَلَيْهِمْ وَلَا [h:10[ٱ][l[ل]ضّ[m[َا]ٓلّ[p[ِي]نَ")
        ),
        // Surah 112: Al-Ikhlas
        112 to listOf(
            Triple(1, 6222, "قُلْ هُوَ [h:14612[ٱ]للَّهُ أَحَ[q[د]ٌ"),
            Triple(2, 6223, "ٱللَّهُ [h:14613[ٱ][l[ل]صَّمَ[q[د]ُ"),
            Triple(3, 6224, "لَمْ يَلِ[q[دْ] وَلَمْ يُولَ[q[دْ]"),
            Triple(4, 6225, "وَلَمْ يَك[u[ن لَّ]هُ[n[ۥ] كُفُوًا أَحَ[q[د]ٌۢ")
        ),
        // Surah 113: Al-Falaq
        113 to listOf(
            Triple(1, 6226, "قُلْ أَعُوذُ بِرَبِّ [h:14614[ٱ]لْفَلَ[q[ق]ِ"),
            Triple(2, 6227, "م[f[ِن شَ]رِّ مَا خَلَ[q[ق]َ"),
            Triple(3, 6228, "وَم[f[ِن شَ]رِّ غَاسِقٍ إِذَا وَقَ[q[ب]َ"),
            Triple(4, 6229, "وَم[f[ِن شَ]رِّ [h:14615[ٱ][l[ل][g[نّ]َفَّ[n[ـٰ]ثَ[n[ـٰ]تِ فِى [h:14616[ٱ]لْعُقَ[q[د]ِ"),
            Triple(5, 6230, "وَم[f[ِن شَ]رِّ حَاسِدٍ إِذَا حَسَ[q[د]َ")
        ),
        // Surah 114: An-Nas
        114 to listOf(
            Triple(1, 6231, "قُلْ أَعُوذُ بِرَبِّ [h:14617[ٱ][l[ل][g[نّ][p[َا]سِ"),
            Triple(2, 6232, "مَلِكِ [h:14618[ٱ][l[ل][g[نّ][p[َا]سِ"),
            Triple(3, 6233, "إِلَ[n[ـٰ]هِ [h:14619[ٱ][l[ل][g[نّ][p[َا]سِ"),
            Triple(4, 6234, "م[f[ِن شَ]رِّ [h:14620[ٱ]لْوَسْوَاسِ [h:14621[ٱ]لْخَ[g[نّ][p[َا]سِ"),
            Triple(5, 6235, "ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ [h:14622[ٱ][l[ل][g[نّ][p[َا]سِ"),
            Triple(6, 6236, "مِنَ [h:14623[ٱ]لْجِ[g[نّ]َةِ وَ[h:14624[ٱ][l[ل][g[نّ][p[َا]سِ")
        )
    )
}
