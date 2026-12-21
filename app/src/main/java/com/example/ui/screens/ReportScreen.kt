package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.model.FindingSeverity
import com.example.data.model.RecitationFinding
import com.example.data.model.RecitationReport
import com.example.data.model.TajweedRuleCategory
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.LocalTajweedColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportScreen(
    report: RecitationReport?,
    audioState: AudioPlaybackState,
    onPlayQariAyah: (Int) -> Unit,
    onSaveReportLocally: () -> Unit,
    onStartNewSession: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val tajweedColors = LocalTajweedColors.current
    val scrollState = rememberScrollState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (report == null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .padding(28.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mushaf_emblem),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(28.dp))
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.report_empty_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.report_empty_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onStartNewSession,
                    modifier = Modifier.testTag("empty_report_start_button")
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_start_recitation))
                }
            }
            return@Column
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = stringResource(R.string.report_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.report_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Summary Header Card (Strictly no fake percentage scores!)
            val confirmedErrors = report.findings.filter { it.severity == FindingSeverity.CONFIRMED_ERROR }
            val uncertainSpots = report.findings.filter { it.severity == FindingSeverity.NEEDS_SHEIKH }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${report.surahNameArabic} • الآيات ${report.startAyah.toArabicIndicDigits()} - ${report.endAyah.toArabicIndicDigits()}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = report.generalFeedbackArabic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SummaryCountTile(
                            label = "كلمات صحيحة",
                            count = report.correctWords.size,
                            color = tajweedColors.success,
                            container = tajweedColors.successContainer,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCountTile(
                            label = "أخطاء مؤكدة",
                            count = confirmedErrors.size,
                            color = tajweedColors.errorStrong,
                            container = tajweedColors.errorContainerSoft,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCountTile(
                            label = "مراجعة شيخ",
                            count = uncertainSpots.size,
                            color = tajweedColors.warning,
                            container = tajweedColors.warningContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Per-dimension qualitative evaluation
            Text(
                text = stringResource(R.string.report_dimensions_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            report.dimensions.forEach { dim ->
                val accent = when {
                    dim.confirmedIssuesCount > 0 -> tajweedColors.errorStrong
                    dim.uncertainIssuesCount > 0 -> tajweedColors.warning
                    else -> tajweedColors.success
                }
                val badgeBg = when {
                    dim.confirmedIssuesCount > 0 -> tajweedColors.errorContainerSoft
                    dim.uncertainIssuesCount > 0 -> tajweedColors.warningContainer
                    else -> tajweedColors.successContainer
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = dim.category.arabicTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = badgeBg
                            ) {
                                Text(
                                    text = dim.statusLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = dim.notesArabic,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Correctly recited words
            if (report.correctWords.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.report_correct_words),
                    style = MaterialTheme.typography.titleMedium,
                    color = tajweedColors.success
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    report.correctWords.forEach { word ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = tajweedColors.successContainer
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = tajweedColors.success,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = word,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = AmiriQuranFontFamily,
                                        fontSize = 18.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Harakat / Letter errors
            val harakatErrors = confirmedErrors.filter {
                it.ruleCategory == TajweedRuleCategory.HARAKAT ||
                    it.ruleCategory == TajweedRuleCategory.WORD_ACCURACY ||
                    it.ruleCategory == TajweedRuleCategory.MAKHARIJ
            }
            if (harakatErrors.isNotEmpty()) {
                FindingSectionList(
                    title = stringResource(R.string.report_harakat_errors),
                    findings = harakatErrors,
                    audioState = audioState,
                    onPlayQariAyah = onPlayQariAyah
                )
            }

            // Qalqalah, Ghunnah, Madd, Noon/Meem, Tafkhim errors
            val tajweedErrors = confirmedErrors.filter {
                it.ruleCategory in listOf(
                    TajweedRuleCategory.QALQALAH,
                    TajweedRuleCategory.GHUNNAH,
                    TajweedRuleCategory.MADD,
                    TajweedRuleCategory.NOON_MEEM,
                    TajweedRuleCategory.TAFKHIM_TARQIQ,
                    TajweedRuleCategory.OTHER
                )
            }
            if (tajweedErrors.isNotEmpty()) {
                FindingSectionList(
                    title = stringResource(R.string.report_qalqalah_ghunnah_madd),
                    findings = tajweedErrors,
                    audioState = audioState,
                    onPlayQariAyah = onPlayQariAyah
                )
            }

            // Spots needing a human Sheikh
            if (uncertainSpots.isNotEmpty()) {
                FindingSectionList(
                    title = stringResource(R.string.report_needs_sheikh),
                    findings = uncertainSpots,
                    audioState = audioState,
                    onPlayQariAyah = onPlayQariAyah
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onSaveReportLocally,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_report_button")
                ) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_save_report), maxLines = 1)
                }

                Button(
                    onClick = onStartNewSession,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("new_session_button")
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_new_session), maxLines = 1)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SummaryCountTile(
    label: String,
    count: Int,
    color: androidx.compose.ui.graphics.Color,
    container: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = container,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
        ) {
            Text(
                text = count.toArabicIndicDigits(),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FindingSectionList(
    title: String,
    findings: List<RecitationFinding>,
    audioState: AudioPlaybackState,
    onPlayQariAyah: (Int) -> Unit
) {
    val tajweedColors = LocalTajweedColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        findings.forEach { f ->
            val isConfirmed = f.severity == FindingSeverity.CONFIRMED_ERROR
            val accent = if (isConfirmed) tajweedColors.errorStrong else tajweedColors.warning
            val bg = if (isConfirmed) tajweedColors.errorContainerSoft else tajweedColors.warningContainer
            val isPlayingThis = audioState.isPlaying && audioState.playingGlobalAyah == f.globalAyahNumber

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isConfirmed) Icons.Rounded.ErrorOutline else Icons.Rounded.Hearing,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = f.wordUthmani,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = AmiriQuranFontFamily,
                                    fontSize = 22.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(shape = RoundedCornerShape(50), color = bg) {
                            Text(
                                text = f.ruleCategory.arabicTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = f.explanationArabic,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (f.correctPronunciationGuide.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "النطق الصحيح: ${f.correctPronunciationGuide}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = tajweedColors.success
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        OutlinedButton(
                            onClick = { onPlayQariAyah(f.globalAyahNumber) }
                        ) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPlayingThis) stringResource(R.string.btn_stop_audio)
                                else stringResource(R.string.btn_listen_correct)
                            )
                        }
                    }
                }
            }
        }
    }
}
