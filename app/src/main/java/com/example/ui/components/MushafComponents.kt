package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.FindingSeverity
import com.example.data.model.RecitationFinding
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.LocalTajweedColors

fun Int.toArabicIndicDigits(): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}

@Composable
fun AyahNumberMedallion(
    number: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalTajweedColors.current.goldContainer,
    contentColor: Color = MaterialTheme.colorScheme.secondary
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(1.2.dp, contentColor.copy(alpha = 0.7f), CircleShape)
    ) {
        Text(
            text = number.toArabicIndicDigits(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = AmiriFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            ),
            color = contentColor
        )
    }
}

@Composable
fun BismillahOrnament(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
            )
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = AmiriQuranFontFamily,
                fontSize = 22.sp,
                lineHeight = 42.sp
            ),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun LiveWaveformBar(
    amplitude: Float,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val barWeights = listOf(0.35f, 0.55f, 0.85f, 1.0f, 0.72f, 0.95f, 0.6f, 0.8f, 0.48f, 0.35f)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        modifier = modifier.height(34.dp)
    ) {
        barWeights.forEachIndexed { idx, w ->
            val targetFraction = if (isActive) {
                (0.22f + amplitude * w * if (idx % 2 == 0) 0.95f else 0.75f).coerceIn(0.18f, 1f)
            } else {
                0.18f
            }
            val animated by animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                label = "wave_$idx"
            )
            val color = if (isActive) {
                if (idx == 3 || idx == 5) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline
            }
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height((animated * 32).dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

@Composable
fun TajweedAlertCard(
    finding: RecitationFinding,
    isPlayingAudio: Boolean,
    onListenCorrect: () -> Unit,
    onRetryWord: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tajweedColors = LocalTajweedColors.current
    val isConfirmed = finding.severity == FindingSeverity.CONFIRMED_ERROR
    val accentColor = if (isConfirmed) tajweedColors.errorStrong else tajweedColors.warning
    val containerColor = if (isConfirmed) tajweedColors.errorContainerSoft else tajweedColors.warningContainer

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tajweed_alert_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = containerColor
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (isConfirmed) Icons.Rounded.ErrorOutline else Icons.Rounded.Hearing,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isConfirmed) {
                                stringResource(R.string.alert_confirmed_error)
                            } else {
                                stringResource(R.string.alert_needs_sheikh)
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = accentColor
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = finding.ruleCategory.arabicTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Word highlight block
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = containerColor.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Column {
                        Text(
                            text = "${stringResource(R.string.alert_word_label)} (آية ${finding.ayahNumber.toArabicIndicDigits()})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (finding.letterOrHarakah.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${stringResource(R.string.alert_letter_label)}: ${finding.letterOrHarakah}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = accentColor
                            )
                        }
                    }
                    Text(
                        text = finding.wordUthmani,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AmiriQuranFontFamily,
                            fontSize = 28.sp,
                            lineHeight = 52.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = finding.explanationArabic,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (finding.correctPronunciationGuide.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = tajweedColors.successContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = stringResource(R.string.alert_correct_pronunciation),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = tajweedColors.success
                        )
                        Text(
                            text = finding.correctPronunciationGuide,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onListenCorrect,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("alert_listen_correct_button")
                ) {
                    Icon(
                        imageVector = if (isPlayingAudio) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPlayingAudio) stringResource(R.string.btn_stop_audio)
                        else stringResource(R.string.btn_listen_correct),
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onRetryWord,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("alert_retry_word_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_retry_word),
                        maxLines = 1
                    )
                }
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 4.dp)
                    .testTag("alert_dismiss_button")
            ) {
                Text(stringResource(R.string.btn_dismiss_alert))
            }
        }
    }
}

@Composable
fun PrivacyShieldBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = Color(0xFFE6C973),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.status_privacy_note),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFF6F1E4),
                maxLines = 1
            )
        }
    }
}
