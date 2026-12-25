package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QariOption
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily

@Composable
fun ProfileScreen(
    bookmarkSurahName: String,
    bookmarkAyahNumber: Int,
    fontSizeSp: Int,
    isCreamPaper: Boolean,
    selectedQari: QariOption,
    onResumeBookmark: () -> Unit,
    onAdjustFontSize: (Int) -> Unit,
    onTogglePaperTheme: () -> Unit,
    onSelectQari: (QariOption) -> Unit,
    onOpenTajweedGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emeraldDeep = Color(0xFF073A28)
    val emeraldRich = Color(0xFF0B5138)
    val goldMain = Color(0xFFD1A447)
    val creamCanvas = Color(0xFFF6EFE2)
    val creamCard = Color(0xFFFCF8F0)
    val borderBeige = Color(0xFFDCCBA5)
    val inkDark = Color(0xFF16271F)
    val inkMuted = Color(0xFF5D655E)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(creamCanvas, Color(0xFFF1E6D2))))
                .verticalScroll(rememberScrollState())
        ) {
            // Header Banner (no sign-in / no logout)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(Brush.verticalGradient(listOf(emeraldDeep, emeraldRich)))
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color(0x28E7C878))
                            .border(2.dp, goldMain, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = Color(0xFFFFF8E8),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "إعدادات التلاوة",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            ),
                            color = Color(0xFFFFF8E8)
                        )
                        Text(
                            text = "خصّص تجربة المصحف والقارئ المفضل",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CairoFontFamily),
                            color = Color(0xFFE7C878)
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                // Saved Bookmark Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = creamCard,
                    border = BorderStroke(1.dp, borderBeige),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(emeraldRich.copy(alpha = 0.12f))
                            ) {
                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = emeraldRich)
                            }
                            Column {
                                Text(
                                    text = "آخر علامة توقف",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = inkMuted
                                )
                                Text(
                                    text = "سورة $bookmarkSurahName • آية ${bookmarkAyahNumber.toArabicIndicDigits()}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    ),
                                    color = emeraldDeep
                                )
                            }
                        }
                        Button(
                            onClick = onResumeBookmark,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = emeraldRich)
                        ) {
                            Text("متابعة", fontFamily = CairoFontFamily)
                        }
                    }
                }

                // Tajweed Educational Guide Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = creamCard,
                    border = BorderStroke(1.dp, goldMain.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenTajweedGuide)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(goldMain.copy(alpha = 0.16f))
                            ) {
                                Icon(Icons.Rounded.Palette, contentDescription = null, tint = emeraldDeep)
                            }
                            Column {
                                Text(
                                    text = "دليل أحكام التجويد وألوانها",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = emeraldDeep
                                )
                                Text(
                                    text = "شرح مبسط مع أمثلة بالرسم العثماني",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = inkMuted
                                )
                            }
                        }
                        Button(
                            onClick = onOpenTajweedGuide,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = emeraldRich)
                        ) {
                            Text("عرض", fontFamily = CairoFontFamily)
                        }
                    }
                }

                // Reading Preferences Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = creamCard,
                    border = BorderStroke(1.dp, borderBeige),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "إعدادات القراءة والمصحف",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = emeraldDeep
                        )
                        HorizontalDivider(color = borderBeige)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("حجم الخط القرآني", color = inkDark, fontFamily = CairoFontFamily)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(emeraldRich.copy(alpha = 0.12f))
                                        .clickable { onAdjustFontSize(-2) }
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخط", tint = emeraldRich)
                                }
                                Text(
                                    text = "${fontSizeSp.toArabicIndicDigits()}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = emeraldDeep
                                )
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(emeraldRich.copy(alpha = 0.12f))
                                        .clickable { onAdjustFontSize(+2) }
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "تكبير الخط", tint = emeraldRich)
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("خلفية المصحف", color = inkDark, fontFamily = CairoFontFamily)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = emeraldRich.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, borderBeige),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onTogglePaperTheme() }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCreamPaper) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                        contentDescription = null,
                                        tint = emeraldRich,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isCreamPaper) "نهاري (ورقي)" else "ليلي (داكن)",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = emeraldDeep
                                    )
                                }
                            }
                        }

                        Text(
                            text = "القارئ المفضل",
                            style = MaterialTheme.typography.labelLarge,
                            color = inkDark
                        )
                        QariOption.entries.forEach { qari ->
                            val selected = qari == selectedQari
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) emeraldRich.copy(alpha = 0.12f) else Color.Transparent,
                                border = BorderStroke(1.dp, if (selected) emeraldRich else borderBeige),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectQari(qari) }
                            ) {
                                Text(
                                    text = qari.arabicName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (selected) emeraldDeep else inkMuted,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(104.dp))
            }
        }
    }
}
