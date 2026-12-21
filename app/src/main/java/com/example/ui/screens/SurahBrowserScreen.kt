package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.SurahInfo
import com.example.ui.components.AyahNumberMedallion
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily

@Composable
fun SurahBrowserScreen(
    surahs: List<SurahInfo>,
    currentSurahNumber: Int?,
    onSelectSurahAyah: (surahNumber: Int, startAyah: Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var searchQuery by remember { mutableStateOf("") }
    var revelationFilter by remember { mutableStateOf("ALL") } // ALL, Meccan, Medinan
    var pendingSurah by remember { mutableStateOf<SurahInfo?>(null) }
    var ayahInputText by remember { mutableStateOf("1") }

    val filteredSurahs by remember(surahs, searchQuery, revelationFilter) {
        derivedStateOf {
            surahs.filter { s ->
                val matchesFilter = revelationFilter == "ALL" || s.revelationType == revelationFilter
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    s.nameArabic.contains(q, ignoreCase = true) ||
                    s.nameEnglish.contains(q, ignoreCase = true) ||
                    s.number.toString() == q
                matchesFilter && matchesQuery
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.surahs_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.search_surah_hint)) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_surah_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = revelationFilter == "ALL",
                    onClick = { revelationFilter = "ALL" },
                    label = { Text("الكل (${surahs.size.toArabicIndicDigits()})") },
                    modifier = Modifier.testTag("filter_all_surahs")
                )
                FilterChip(
                    selected = revelationFilter == "Meccan",
                    onClick = { revelationFilter = "Meccan" },
                    label = { Text(stringResource(R.string.revelation_meccan)) },
                    modifier = Modifier.testTag("filter_meccan_surahs")
                )
                FilterChip(
                    selected = revelationFilter == "Medinan",
                    onClick = { revelationFilter = "Medinan" },
                    label = { Text(stringResource(R.string.revelation_medinan)) },
                    modifier = Modifier.testTag("filter_medinan_surahs")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val isSelected = surah.number == currentSurahNumber
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                pendingSurah = surah
                                ayahInputText = "1"
                            }
                            .testTag("surah_item_${surah.number}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            AyahNumberMedallion(number = surah.number)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = surah.nameArabic,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 22.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = surah.nameEnglish,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = if (surah.revelationType == "Medinan")
                                            stringResource(R.string.revelation_medinan)
                                        else stringResource(R.string.revelation_meccan),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${surah.ayahCount.toArabicIndicDigits()} آية",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingSurah?.let { surah ->
        val parsedAyah = ayahInputText.toIntOrNull()?.coerceIn(1, surah.ayahCount) ?: 1
        AlertDialog(
            onDismissRequest = { pendingSurah = null },
            title = {
                Text(
                    text = surah.nameArabic,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = AmiriFontFamily)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.jump_to_ayah_title),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = ayahInputText,
                        onValueChange = { input ->
                            ayahInputText = input.filter { it.isDigit() }
                        },
                        label = { Text(stringResource(R.string.ayah_number_hint, surah.ayahCount)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("jump_ayah_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSelectSurahAyah(surah.number, parsedAyah)
                        pendingSurah = null
                    },
                    modifier = Modifier.testTag("confirm_jump_ayah_button")
                ) {
                    Text(stringResource(R.string.btn_go_to_ayah))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingSurah = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
