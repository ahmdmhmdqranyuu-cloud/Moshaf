package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CoachMode
import com.example.data.model.FindingSeverity
import com.example.data.model.QariOption
import com.example.data.model.RecitationFinding
import com.example.data.model.RecitationReport
import com.example.data.model.SurahInfo
import com.example.ui.LiveCoachUiState
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SheetBg = Color(0xFFF7EFE0)
private val SheetCard = Color(0xFFFFFCF3)
private val SheetBorder = Color(0xFFD6C39B)
private val SheetIvory = Color(0xFF1D241E)
private val SheetEmerald = Color(0xFF0E6B48)
private val SheetGold = Color(0xFF9E7418)
private val SheetCrimson = Color(0xFFC02A2A)
private val SheetAmber = Color(0xFFAE6907)

private val QUICK_SURAH_NUMBERS = listOf(1, 112, 113, 114, 108, 103, 110, 67, 36, 18)

private data class TajweedGuideItem(
    val title: String,
    val letters: String,
    val description: String,
    val example: String
)

private val TAJWEED_GUIDE = listOf(
    TajweedGuideItem(
        title = "القلقلة",
        letters = "ق ط ب ج د (قطب جد)",
        description = "اضطراب الحرف الساكن عند خروجه من مخرجه، صغرى وسط الكلمة وكبرى عند الوقف.",
        example = "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ"
    ),
    TajweedGuideItem(
        title = "الغنة",
        letters = "نّ — مّ",
        description = "صوت لذيذ يخرج من الخيشوم بمقدار حركتين في النون والميم المشددتين والإدغام بغنة والإخفاء.",
        example = "إِنَّا أَعْطَيْنَاكَ ٱلْكَوْثَرَ"
    ),
    TajweedGuideItem(
        title = "المدود",
        letters = "ا و ي",
        description = "الطبيعي حركتان، المتصل والمنفصل ٤-٥ حركات، واللازم ٦ حركات، والعارض للسكون ٢-٤-٦.",
        example = "وَلَا ٱلضَّآلِّينَ"
    ),
    TajweedGuideItem(
        title = "أحكام النون الساكنة والتنوين",
        letters = "إظهار • إدغام • إقلاب • إخفاء",
        description = "تتغير صفة النون الساكنة والتنوين بحسب الحرف التالي لها (حلقية، يرملون، ب، باقي الحروف).",
        example = "مِن شَرِّ مَا خَلَقَ"
    ),
    TajweedGuideItem(
        title = "التفخيم والترقيق",
        letters = "خص ضغط قظ • ر • ل",
        description = "حروف الاستعلاء مفخمة دائماً، والراء واللام تُفخم وتُرقق بحسب حركتها وما قبلها.",
        example = "ٱللَّهُ ٱلصَّمَدُ"
    ),
    TajweedGuideItem(
        title = "التشكيل والحركات",
        letters = "َ  ُ  ِ  ْ  ّ",
        description = "إتمام الفتحة والضمة والكسرة وإعطاء السكون والشدة حقهما دون إمالة أو اختلاس.",
        example = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
    ),
    TajweedGuideItem(
        title = "مخارج الحروف وصفاتها",
        letters = "الحروف المتقاربة",
        description = "التمييز الواضح بين (ص/س، ط/ت، ض/د، ظ/ذ، ق/ك، ح/هـ، ع/أ) لئلا يتغير المعنى.",
        example = "ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoachStudioSheet(
    uiState: LiveCoachUiState,
    initialTab: Int = 0, // 0 = Surahs, 1 = Sheikhs & Settings, 2 = Tajweed Guide
    onDismiss: () -> Unit,
    onSelectMode: (CoachMode) -> Unit,
    onSelectQari: (QariOption) -> Unit,
    onAdjustFontSize: (Int) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onSelectTargetSurah: (SurahInfo?, Int) -> Unit,
    onResumeBookmark: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }

    val quickSurahs = remember(uiState.allSurahs) {
        QUICK_SURAH_NUMBERS.mapNotNull { num -> uiState.allSurahs.firstOrNull { it.number == num } }
    }

    val filteredSurahs = remember(uiState.allSurahs, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) uiState.allSurahs
        else uiState.allSurahs.filter {
            it.nameArabic.contains(q, ignoreCase = true) ||
                it.nameEnglish.contains(q, ignoreCase = true) ||
                it.number.toString() == q
        }
    }

    val bookmarkSurah = remember(uiState.allSurahs, uiState.lastBookmarkSurah) {
        if (uiState.lastBookmarkSurah > 0) uiState.allSurahs.firstOrNull { it.number == uiState.lastBookmarkSurah } else null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SheetBg,
        contentColor = SheetIvory,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(SheetBorder)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 650.dp)
                .padding(horizontal = 18.dp)
        ) {
            // Segmented Tabs: السور | المشايخ والإعدادات | دليل التجويد
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(0 to "السور", 1 to "المشايخ والإعدادات", 2 to "دليل التجويد").forEach { (idx, label) ->
                    val active = selectedTab == idx
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) SheetGold.copy(alpha = 0.20f) else SheetCard,
                        border = BorderStroke(1.dp, if (active) SheetGold else SheetBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable { selectedTab = idx }
                            .testTag("studio_tab_$idx")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (active) SheetGold else SheetIvory.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedTab) {
                0 -> {
                    // TAB 0: 114-Surah Picker + Quick Surahs + Resume Bookmark
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (bookmarkSurah != null) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SheetEmerald.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, SheetEmerald.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onResumeBookmark()
                                            onDismiss()
                                        }
                                        .testTag("resume_bookmark_card")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                    ) {
                                        Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = SheetEmerald)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.resume_bookmark_label),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SheetEmerald
                                            )
                                            Text(
                                                text = "${bookmarkSurah.nameArabic} • آية ${uiState.lastBookmarkAyah.toArabicIndicDigits()}",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = 18.sp
                                                ),
                                                color = SheetIvory
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (quickSurahs.isNotEmpty()) {
                            item {
                                SectionLabel(stringResource(R.string.studio_quick_surahs_title))
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.horizontalScroll(rememberScrollState())
                                ) {
                                    quickSurahs.forEach { surah ->
                                        val clean = surah.nameArabic.removePrefix("سُورَةُ ").removePrefix("سورة ").trim()
                                        val selected = uiState.targetSurahNumber == surah.number
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) SheetGold.copy(alpha = 0.22f) else SheetCard,
                                            border = BorderStroke(1.dp, if (selected) SheetGold else SheetBorder),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable {
                                                    onSelectTargetSurah(surah, 1)
                                                    onDismiss()
                                                }
                                        ) {
                                            Text(
                                                text = clean,
                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmiriFontFamily),
                                                color = if (selected) SheetGold else SheetIvory,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (uiState.targetSurahNumber == null) SheetEmerald.copy(alpha = 0.16f) else SheetCard,
                                border = BorderStroke(
                                    1.dp,
                                    if (uiState.targetSurahNumber == null) SheetEmerald.copy(alpha = 0.7f) else SheetBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectTargetSurah(null, 1)
                                        onDismiss()
                                    }
                                    .testTag("surah_auto_detect_option")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SheetEmerald, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = stringResource(R.string.studio_auto_detect),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = SheetIvory
                                    )
                                }
                            }
                        }

                        item {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.studio_search_surah),
                                        color = SheetIvory.copy(alpha = 0.55f)
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Search, contentDescription = null, tint = SheetGold)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(50),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = SheetIvory,
                                    unfocusedTextColor = SheetIvory,
                                    focusedBorderColor = SheetGold,
                                    unfocusedBorderColor = SheetBorder,
                                    focusedContainerColor = SheetCard,
                                    unfocusedContainerColor = SheetCard
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        items(filteredSurahs, key = { it.number }) { surah ->
                            val isSelected = uiState.targetSurahNumber == surah.number
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) SheetGold.copy(alpha = 0.14f) else Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) SheetGold.copy(alpha = 0.6f) else SheetBorder.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectTargetSurah(surah, 1)
                                        onDismiss()
                                    }
                                    .testTag("surah_item_${surah.number}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(SheetGold.copy(alpha = 0.14f))
                                                .border(1.dp, SheetGold.copy(alpha = 0.45f), CircleShape)
                                        ) {
                                            Text(
                                                text = surah.number.toArabicIndicDigits(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SheetGold
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = surah.nameArabic,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = 19.sp
                                                ),
                                                color = SheetIvory
                                            )
                                            Text(
                                                text = "${if (surah.revelationType == "Medinan") "مدنية" else "مكية"} • ${surah.ayahCount.toArabicIndicDigits()} آية",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SheetIvory.copy(alpha = 0.65f)
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SheetGold, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: Coaching Modes, 7 Master Sheikhs, Font Size, Haptics
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            SectionLabel(stringResource(R.string.studio_mode_title))
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                CoachMode.entries.forEach { mode ->
                                    val selected = uiState.selectedCoachMode == mode
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) SheetEmerald.copy(alpha = 0.16f) else SheetCard,
                                        border = BorderStroke(1.dp, if (selected) SheetEmerald.copy(alpha = 0.7f) else SheetBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectMode(mode) }
                                            .testTag("mode_${mode.id}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = mode.arabicTitle,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = if (selected) SheetEmerald else SheetIvory
                                                )
                                                Text(
                                                    text = mode.arabicDesc,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = SheetIvory.copy(alpha = 0.76f)
                                                )
                                            }
                                            if (selected) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SheetEmerald, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Adjustable Quran Font Size with live sample
                        item {
                            SectionLabel(stringResource(R.string.studio_font_size_title))
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SheetCard,
                                border = BorderStroke(1.dp, SheetBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = AmiriQuranFontFamily,
                                            fontSize = uiState.quranFontSizeSp.sp
                                        ),
                                        color = SheetGold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        IconButton(onClick = { onAdjustFontSize(-2) }) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخط", tint = SheetIvory)
                                        }
                                        Text(
                                            text = uiState.quranFontSizeSp.toArabicIndicDigits(),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SheetIvory
                                        )
                                        IconButton(onClick = { onAdjustFontSize(+2) }) {
                                            Icon(Icons.Rounded.Add, contentDescription = "تكبير الخط", tint = SheetIvory)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            SectionLabel("${stringResource(R.string.studio_qari_title)} (${QariOption.entries.size.toArabicIndicDigits()})")
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                QariOption.entries.forEach { qari ->
                                    val selected = uiState.selectedQari == qari
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) SheetGold.copy(alpha = 0.14f) else SheetCard,
                                        border = BorderStroke(1.dp, if (selected) SheetGold.copy(alpha = 0.7f) else SheetBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectQari(qari) }
                                            .testTag("qari_${qari.name.lowercase()}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = qari.arabicName,
                                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                                    color = if (selected) SheetGold else SheetIvory
                                                )
                                                Text(
                                                    text = qari.styleLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SheetIvory.copy(alpha = 0.72f)
                                                )
                                            }
                                            if (selected) {
                                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = SheetGold, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SheetCard,
                                border = BorderStroke(1.dp, SheetBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.studio_haptic_label),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SheetIvory
                                    )
                                    Switch(
                                        checked = uiState.vibrationEnabled,
                                        onCheckedChange = onToggleVibration,
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFFFFBF2), checkedTrackColor = SheetEmerald)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = SheetEmerald, modifier = Modifier.size(16.dp))
                                Text(
                                    text = stringResource(R.string.studio_privacy_short),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SheetIvory.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }

                else -> {
                    // TAB 2: Quick Reference Tajweed Guide (7 Rules + Authentic Examples)
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(TAJWEED_GUIDE, key = { it.title }) { rule ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SheetCard,
                                border = BorderStroke(1.dp, SheetBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = rule.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SheetGold
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = SheetEmerald.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = rule.letters,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SheetEmerald,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = rule.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SheetIvory.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = rule.example,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = AmiriQuranFontFamily,
                                            fontSize = 21.sp
                                        ),
                                        color = SheetIvory,
                                        modifier = Modifier.padding(top = 2.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveMasteryReportSheet(
    uiState: LiveCoachUiState,
    report: RecitationReport,
    onDismiss: () -> Unit,
    onSaveReport: () -> Unit,
    onDeleteReport: (Long) -> Unit,
    onPlayQariAyah: (surahNumber: Int, ayahNumber: Int, globalNumber: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    val confirmedCount = report.findings.count { it.severity == FindingSeverity.CONFIRMED_ERROR }
    val sheikhCount = report.findings.count { it.severity == FindingSeverity.NEEDS_SHEIKH }
    val revealedTotal = maxOf(uiState.revealedAyahs.size, uiState.revealedAyahNumbers.size)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SheetBg,
        contentColor = SheetIvory,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(SheetBorder)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .padding(horizontal = 20.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    0 to stringResource(R.string.report_tab_live),
                    1 to "${stringResource(R.string.report_tab_saved)} (${uiState.savedReports.size.toArabicIndicDigits()})"
                ).forEach { (tabIdx, title) ->
                    val active = selectedTab == tabIdx
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) SheetEmerald.copy(alpha = 0.2f) else SheetCard,
                        border = BorderStroke(1.dp, if (active) SheetEmerald else SheetBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable { selectedTab = tabIdx }
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) SheetEmerald else SheetIvory.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            StatTile(stringResource(R.string.report_ayahs_label), revealedTotal.toArabicIndicDigits(), SheetEmerald, Modifier.weight(1f))
                            StatTile(stringResource(R.string.report_streak_label), uiState.bestStreak.toArabicIndicDigits(), SheetGold, Modifier.weight(1f))
                            StatTile(stringResource(R.string.report_confirmed_label), confirmedCount.toArabicIndicDigits(), SheetCrimson, Modifier.weight(1f))
                            StatTile(stringResource(R.string.report_sheikh_label), sheikhCount.toArabicIndicDigits(), SheetAmber, Modifier.weight(1f))
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SheetCard,
                            border = BorderStroke(1.dp, SheetBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = report.generalFeedbackArabic,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SheetIvory,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    if (revealedTotal == 0 && report.findings.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.report_empty_live),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SheetIvory.copy(alpha = 0.65f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                            )
                        }
                    } else {
                        item {
                            Button(
                                onClick = onSaveReport,
                                enabled = !uiState.reportSavedRecently,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = SheetEmerald.copy(alpha = 0.22f), contentColor = SheetEmerald),
                                border = BorderStroke(1.dp, SheetEmerald.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("save_report_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.reportSavedRecently) Icons.Rounded.CheckCircle else Icons.Rounded.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (uiState.reportSavedRecently) stringResource(R.string.report_saved_done) else stringResource(R.string.report_save_button)
                                )
                            }
                        }

                        item { SectionLabel(stringResource(R.string.report_dimensions_title)) }
                        items(report.dimensions, key = { it.category.name }) { dim ->
                            val badgeColor = when {
                                dim.confirmedIssuesCount > 0 -> SheetCrimson
                                dim.uncertainIssuesCount > 0 -> SheetAmber
                                dim.statusLabel == "متقن" -> SheetEmerald
                                else -> SheetIvory.copy(alpha = 0.5f)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SheetCard,
                                border = BorderStroke(1.dp, SheetBorder.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dim.category.arabicTitle, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = SheetIvory)
                                        Text(dim.notesArabic, style = MaterialTheme.typography.labelSmall, color = SheetIvory.copy(alpha = 0.68f))
                                    }
                                    Surface(shape = RoundedCornerShape(50), color = badgeColor.copy(alpha = 0.16f)) {
                                        Text(
                                            text = dim.statusLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = badgeColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (report.findings.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                SectionLabel("الملاحظات التفصيلية (${report.findings.size.toArabicIndicDigits()})")
                            }
                            items(report.findings, key = { it.id }) { finding ->
                                FindingDetailCard(finding, uiState, onPlayQariAyah)
                            }
                        }
                    }
                }
            } else {
                if (uiState.savedReports.isEmpty()) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp)) {
                        Text(stringResource(R.string.settings_history_empty), style = MaterialTheme.typography.bodyMedium, color = SheetIvory.copy(alpha = 0.65f))
                    }
                } else {
                    val dateFormat = remember { SimpleDateFormat("dd MMM • HH:mm", Locale.forLanguageTag("ar")) }
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(uiState.savedReports, key = { it.id }) { saved ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SheetCard,
                                border = BorderStroke(1.dp, SheetBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "سورة ${saved.surahNameArabic} (${saved.startAyah.toArabicIndicDigits()}-${saved.endAyah.toArabicIndicDigits()})",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SheetGold
                                        )
                                        Text(
                                            text = saved.generalFeedbackArabic,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SheetIvory.copy(alpha = 0.85f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = dateFormat.format(Date(saved.timestampMillis)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SheetIvory.copy(alpha = 0.55f)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteReport(saved.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف التقرير", tint = SheetCrimson.copy(alpha = 0.85f))
                                    }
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
private fun FindingDetailCard(
    finding: RecitationFinding,
    uiState: LiveCoachUiState,
    onPlayQariAyah: (Int, Int, Int) -> Unit
) {
    val isConfirmed = finding.severity == FindingSeverity.CONFIRMED_ERROR
    val accent = if (isConfirmed) SheetCrimson else SheetAmber
    val isThisPlaying = uiState.audioPlayback.playingGlobalAyah == finding.globalAyahNumber &&
        finding.globalAyahNumber > 0 &&
        (uiState.audioPlayback.isPlaying || uiState.audioPlayback.isPreparing)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    Text(
                        text = finding.wordUthmani,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriQuranFontFamily, fontSize = 22.sp),
                        color = SheetIvory
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.2f)) {
                    Text(
                        text = finding.severity.arabicLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = buildString {
                    append(finding.ruleCategory.arabicTitle)
                    if (finding.letterOrHarakah.isNotBlank()) append(" • ").append(finding.letterOrHarakah)
                },
                style = MaterialTheme.typography.labelMedium,
                color = SheetGold
            )
            if (finding.explanationArabic.isNotBlank()) {
                Text(finding.explanationArabic, style = MaterialTheme.typography.bodySmall, color = SheetIvory.copy(alpha = 0.9f))
            }
            if (finding.correctPronunciationGuide.isNotBlank()) {
                Text("النطق الصحيح: ${finding.correctPronunciationGuide}", style = MaterialTheme.typography.labelSmall, color = SheetEmerald)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = SheetCard,
                border = BorderStroke(1.dp, SheetGold.copy(alpha = 0.4f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onPlayQariAyah(finding.surahNumber, finding.ayahNumber, finding.globalAyahNumber) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    if (isThisPlaying && uiState.audioPlayback.isPreparing) {
                        CircularProgressIndicator(color = SheetGold, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                    } else {
                        Icon(
                            imageVector = if (isThisPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = SheetGold,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = if (isThisPlaying) stringResource(R.string.action_stop_qari) else stringResource(R.string.action_listen_qari),
                        style = MaterialTheme.typography.labelSmall,
                        color = SheetIvory
                    )
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = SheetIvory.copy(alpha = 0.8f), textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text = text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = SheetGold)
}
