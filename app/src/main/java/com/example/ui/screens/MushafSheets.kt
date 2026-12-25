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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.QariOption
import com.example.data.model.SurahInfo
import com.example.data.tajweed.ParsedTajweedAyah
import com.example.data.tajweed.TajweedFilterGroup
import com.example.data.tajweed.TajweedRuleType
import com.example.ui.MushafUiState
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.IbmPlexArabicFontFamily

private val MsBg = Color(0xFFF7EFE0)
private val MsCard = Color(0xFFFFFCF3)
private val MsBorder = Color(0xFFD6C39B)
private val MsIvory = Color(0xFF1D241E)
private val MsEmerald = Color(0xFF0E6B48)
private val MsGold = Color(0xFF9E7418)

private val MUSHAF_QUICK_SURAHS = listOf(1, 112, 113, 114, 18, 36, 55, 67, 56, 108)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TajweedAyahDetailSheet(
    ayah: ParsedTajweedAyah,
    surahNameArabic: String,
    isPlaying: Boolean,
    isPreparing: Boolean,
    onDismiss: () -> Unit,
    onPlayAyah: () -> Unit,
    onCopyText: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val badges = remember(ayah) { ayah.primaryRuleBadges }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MsBg,
        contentColor = MsIvory,
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .padding(horizontal = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${stringResource(R.string.mushaf_ayah_rules_title)} • $surahNameArabic (${ayah.numberInSurah.toArabicIndicDigits()})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MsGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { onCopyText(ayah.plainText) }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ الآية", tint = MsIvory)
                    }
                    IconButton(onClick = onPlayAyah) {
                        if (isPreparing) {
                            CircularProgressIndicator(color = MsGold, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.action_listen_qari),
                                tint = MsGold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Highlighted color-coded ayah preview
            val coloredText = remember(ayah) {
                buildTajweedAnnotatedString(
                    ayah = ayah,
                    isCreamPaper = true,
                    filterGroup = TajweedFilterGroup.ALL
                )
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MsCard,
                border = BorderStroke(1.dp, MsBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = coloredText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = AmiriQuranFontFamily,
                        fontSize = 27.sp,
                        lineHeight = 52.sp
                    ),
                    textAlign = TextAlign.Center,
                    color = MsIvory,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (badges.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.mushaf_no_rules_in_ayah),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MsIvory.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp)
                        )
                    }
                } else {
                    items(badges, key = { "${it.start}_${it.rule.name}" }) { span ->
                        val accent = span.rule.paperColor
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = accent.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.50f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(accent)
                                        )
                                        Text(
                                            text = span.rule.arabicName,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = IbmPlexArabicFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = accent
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = accent.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = span.rule.countHint,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = IbmPlexArabicFontFamily,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = MsIvory,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = span.wordContext,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = AmiriQuranFontFamily,
                                        fontSize = 23.sp
                                    ),
                                    color = MsIvory
                                )
                                Text(
                                    text = span.rule.explanationArabic,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = IbmPlexArabicFontFamily,
                                        fontSize = 12.5.sp,
                                        lineHeight = 19.sp
                                    ),
                                    color = MsIvory.copy(alpha = 0.86f)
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
fun TajweedLegendSheet(
    isCreamPaper: Boolean,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MsBg,
        contentColor = MsIvory,
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 650.dp)
                .padding(horizontal = 18.dp)
        ) {
            Text(
                text = stringResource(R.string.mushaf_legend_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MsGold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(TajweedRuleType.primaryLegendRules, key = { it.name }) { rule ->
                    val swatchColor = if (isCreamPaper) rule.paperColor else rule.darkColor
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MsCard,
                        border = BorderStroke(1.dp, swatchColor.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(1.dp, MsIvory.copy(alpha = 0.4f), CircleShape)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = rule.arabicName,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = IbmPlexArabicFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = swatchColor
                                    )
                                    Text(
                                        text = rule.countHint,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = IbmPlexArabicFontFamily
                                        ),
                                        color = MsGold.copy(alpha = 0.9f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = rule.explanationArabic,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = IbmPlexArabicFontFamily,
                                        fontSize = 12.5.sp,
                                        lineHeight = 19.sp
                                    ),
                                    color = MsIvory.copy(alpha = 0.86f)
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
fun MushafSurahPickerSheet(
    uiState: MushafUiState,
    initialTab: Int = 0, // 0 = Surahs + Jump, 1 = Sheikhs & Font
    onDismiss: () -> Unit,
    onSelectSurah: (SurahInfo, Int) -> Unit,
    onSelectQari: (QariOption) -> Unit,
    onAdjustFontSize: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var jumpAyahText by remember { mutableStateOf("") }

    val quickSurahs = remember(uiState.allSurahs) {
        MUSHAF_QUICK_SURAHS.mapNotNull { num -> uiState.allSurahs.firstOrNull { it.number == num } }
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MsBg,
        contentColor = MsIvory,
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 650.dp)
                .padding(horizontal = 18.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(0 to "فهرس السور", 1 to "القارئ والخط").forEach { (idx, label) ->
                    val active = selectedTab == idx
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) MsGold.copy(alpha = 0.20f) else MsCard,
                        border = BorderStroke(1.dp, if (active) MsGold else MsBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable { selectedTab = idx }
                            .testTag("mushaf_picker_tab_$idx")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (active) MsGold else MsIvory.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Quick Jump to Ayah inside current Surah
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = jumpAyahText,
                                onValueChange = { if (it.length <= 3) jumpAyahText = it.filter(Char::isDigit) },
                                placeholder = {
                                    Text(
                                        text = "${stringResource(R.string.mushaf_jump_ayah)} (١-${uiState.selectedSurahAyahCount.toArabicIndicDigits()})",
                                        color = MsIvory.copy(alpha = 0.5f),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(50),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MsIvory,
                                    unfocusedTextColor = MsIvory,
                                    focusedBorderColor = MsEmerald,
                                    unfocusedBorderColor = MsBorder,
                                    focusedContainerColor = MsCard,
                                    unfocusedContainerColor = MsCard
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val ayahNum = jumpAyahText.toIntOrNull() ?: return@Button
                                    val current = uiState.allSurahs.firstOrNull { it.number == uiState.selectedSurahNumber }
                                        ?: return@Button
                                    onSelectSurah(current, ayahNum.coerceIn(1, current.ayahCount))
                                    onDismiss()
                                },
                                enabled = jumpAyahText.isNotBlank(),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MsEmerald.copy(alpha = 0.24f),
                                    contentColor = MsEmerald
                                ),
                                border = BorderStroke(1.dp, MsEmerald.copy(alpha = 0.65f)),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("انتقال")
                            }
                        }
                    }

                    if (quickSurahs.isNotEmpty()) {
                        item {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                quickSurahs.forEach { surah ->
                                    val clean = surah.nameArabic.removePrefix("سُورَةُ ").removePrefix("سورة ").trim()
                                    val active = uiState.selectedSurahNumber == surah.number
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (active) MsGold.copy(alpha = 0.22f) else MsCard,
                                        border = BorderStroke(1.dp, if (active) MsGold else MsBorder),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable {
                                                onSelectSurah(surah, 1)
                                                onDismiss()
                                            }
                                    ) {
                                        Text(
                                            text = clean,
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmiriFontFamily),
                                            color = if (active) MsGold else MsIvory,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(stringResource(R.string.studio_search_surah), color = MsIvory.copy(alpha = 0.55f)) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MsGold) },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MsIvory,
                                unfocusedTextColor = MsIvory,
                                focusedBorderColor = MsGold,
                                unfocusedBorderColor = MsBorder,
                                focusedContainerColor = MsCard,
                                unfocusedContainerColor = MsCard
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    items(filteredSurahs, key = { it.number }) { surah ->
                        val active = uiState.selectedSurahNumber == surah.number
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) MsGold.copy(alpha = 0.14f) else Color.Transparent,
                            border = BorderStroke(1.dp, if (active) MsGold.copy(alpha = 0.6f) else MsBorder.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectSurah(surah, 1)
                                    onDismiss()
                                }
                                .testTag("mushaf_surah_${surah.number}")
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
                                            .background(MsGold.copy(alpha = 0.14f))
                                            .border(1.dp, MsGold.copy(alpha = 0.45f), CircleShape)
                                    ) {
                                        Text(
                                            text = surah.number.toArabicIndicDigits(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MsGold
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = surah.nameArabic,
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, fontSize = 19.sp),
                                            color = MsIvory
                                        )
                                        Text(
                                            text = "${if (surah.revelationType == "Medinan") "مدنية" else "مكية"} • ${surah.ayahCount.toArabicIndicDigits()} آية",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MsIvory.copy(alpha = 0.65f)
                                        )
                                    }
                                }
                                if (active) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MsGold, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MsCard,
                            border = BorderStroke(1.dp, MsBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.studio_font_size_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MsGold
                                )
                                Text(
                                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = AmiriQuranFontFamily,
                                        fontSize = uiState.fontSizeSp.sp
                                    ),
                                    color = MsIvory
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    IconButton(onClick = { onAdjustFontSize(-2) }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخط", tint = MsIvory)
                                    }
                                    Text(
                                        text = uiState.fontSizeSp.toArabicIndicDigits(),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MsIvory
                                    )
                                    IconButton(onClick = { onAdjustFontSize(+2) }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "تكبير الخط", tint = MsIvory)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "${stringResource(R.string.studio_qari_title)} (${QariOption.entries.size.toArabicIndicDigits()})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MsGold
                        )
                    }

                    items(QariOption.entries, key = { it.id }) { qari ->
                        val active = uiState.selectedQari == qari
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) MsGold.copy(alpha = 0.14f) else MsCard,
                            border = BorderStroke(1.dp, if (active) MsGold.copy(alpha = 0.7f) else MsBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectQari(qari) }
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
                                        color = if (active) MsGold else MsIvory
                                    )
                                    Text(
                                        text = qari.styleLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MsIvory.copy(alpha = 0.7f)
                                    )
                                }
                                if (active) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = MsGold, modifier = Modifier.size(20.dp))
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
private fun SheetDragHandle() {
    Box(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .size(width = 40.dp, height = 4.dp)
            .clip(RoundedCornerShape(50))
            .background(MsBorder)
    )
}

fun buildTajweedAnnotatedString(
    ayah: ParsedTajweedAyah,
    isCreamPaper: Boolean,
    filterGroup: TajweedFilterGroup
) = buildAnnotatedString {
    val baseInk = if (isCreamPaper) Color(0xFF1E1A13) else Color(0xFFF6F1E4)
    val dimmedInk = if (isCreamPaper) Color(0x451E1A13) else Color(0x48F6F1E4)

    append(ayah.plainText)
    addStyle(SpanStyle(color = if (filterGroup == TajweedFilterGroup.ALL) baseInk else dimmedInk), 0, ayah.plainText.length)

    for (span in ayah.spans) {
        val safeStart = span.start.coerceIn(0, ayah.plainText.length)
        val safeEnd = span.end.coerceIn(safeStart, ayah.plainText.length)
        if (safeEnd <= safeStart) continue

        val matchesFilter = filterGroup == TajweedFilterGroup.ALL || span.rule.filterGroup == filterGroup
        val pigment = if (isCreamPaper) span.rule.paperColor else span.rule.darkColor

        addStyle(
            style = SpanStyle(
                color = if (matchesFilter) pigment else dimmedInk,
                background = if (filterGroup != TajweedFilterGroup.ALL && matchesFilter) {
                    pigment.copy(alpha = if (isCreamPaper) 0.16f else 0.22f)
                } else {
                    Color.Transparent
                }
            ),
            start = safeStart,
            end = safeEnd
        )
    }
}
