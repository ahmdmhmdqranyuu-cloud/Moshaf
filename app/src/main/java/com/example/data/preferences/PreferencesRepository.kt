package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CoachMode
import com.example.data.model.QariOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "smart_sheikh_prefs")

data class UserPreferences(
    val selectedQari: QariOption = QariOption.HUSARY,
    val selectedCoachMode: CoachMode = CoachMode.STRICT_TAJWEED,
    val soundAlertEnabled: Boolean = true,
    val vibrationAlertEnabled: Boolean = true,
    val consentSaveReportsLocally: Boolean = false,
    val userName: String = "",
    val quranFontSizeSp: Int = 30,
    val lastBookmarkSurah: Int = 0,
    val lastBookmarkAyah: Int = 1,
    val mushafCreamPaper: Boolean = true,
    val mushafShowInlineLabels: Boolean = true,
    val lastMushafSurah: Int = 1,
    val lastMushafAyah: Int = 1
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_QARI = stringPreferencesKey("selected_qari")
        val SELECTED_COACH_MODE = stringPreferencesKey("selected_coach_mode")
        val SOUND_ALERT = booleanPreferencesKey("sound_alert")
        val VIBRATION_ALERT = booleanPreferencesKey("vibration_alert")
        val CONSENT_SAVE_REPORTS = booleanPreferencesKey("consent_save_reports")
        val USER_NAME = stringPreferencesKey("user_name")
        val QURAN_FONT_SIZE_SP = intPreferencesKey("quran_font_size_sp")
        val LAST_BOOKMARK_SURAH = intPreferencesKey("last_bookmark_surah")
        val LAST_BOOKMARK_AYAH = intPreferencesKey("last_bookmark_ayah")
        val MUSHAF_CREAM_PAPER = booleanPreferencesKey("mushaf_cream_paper")
        val MUSHAF_SHOW_INLINE_LABELS = booleanPreferencesKey("mushaf_show_inline_labels")
        val LAST_MUSHAF_SURAH = intPreferencesKey("last_mushaf_surah")
        val LAST_MUSHAF_AYAH = intPreferencesKey("last_mushaf_ayah")
    }

    val userName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.USER_NAME].orEmpty()
    }

    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val qariId = prefs[Keys.SELECTED_QARI] ?: QariOption.HUSARY.id
        val qari = QariOption.entries.firstOrNull { it.id == qariId } ?: QariOption.HUSARY
        val modeId = prefs[Keys.SELECTED_COACH_MODE] ?: CoachMode.STRICT_TAJWEED.id
        val mode = CoachMode.entries.firstOrNull { it.id == modeId } ?: CoachMode.STRICT_TAJWEED
        UserPreferences(
            selectedQari = qari,
            selectedCoachMode = mode,
            soundAlertEnabled = prefs[Keys.SOUND_ALERT] ?: true,
            vibrationAlertEnabled = prefs[Keys.VIBRATION_ALERT] ?: true,
            consentSaveReportsLocally = prefs[Keys.CONSENT_SAVE_REPORTS] ?: false,
            userName = prefs[Keys.USER_NAME].orEmpty(),
            quranFontSizeSp = (prefs[Keys.QURAN_FONT_SIZE_SP] ?: 30).coerceIn(22, 42),
            lastBookmarkSurah = prefs[Keys.LAST_BOOKMARK_SURAH] ?: 0,
            lastBookmarkAyah = (prefs[Keys.LAST_BOOKMARK_AYAH] ?: 1).coerceAtLeast(1),
            mushafCreamPaper = prefs[Keys.MUSHAF_CREAM_PAPER] ?: true,
            mushafShowInlineLabels = prefs[Keys.MUSHAF_SHOW_INLINE_LABELS] ?: true,
            lastMushafSurah = (prefs[Keys.LAST_MUSHAF_SURAH] ?: 1).coerceIn(1, 114),
            lastMushafAyah = (prefs[Keys.LAST_MUSHAF_AYAH] ?: 1).coerceAtLeast(1)
        )
    }

    suspend fun setSelectedQari(qari: QariOption) {
        context.dataStore.edit { it[Keys.SELECTED_QARI] = qari.id }
    }

    suspend fun setCoachMode(mode: CoachMode) {
        context.dataStore.edit { it[Keys.SELECTED_COACH_MODE] = mode.id }
    }

    suspend fun setSoundAlertEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ALERT] = enabled }
    }

    suspend fun setVibrationAlertEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ALERT] = enabled }
    }

    suspend fun setConsentSaveReports(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CONSENT_SAVE_REPORTS] = enabled }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim() }
    }

    suspend fun clearUserName() {
        context.dataStore.edit { it.remove(Keys.USER_NAME) }
    }

    suspend fun setQuranFontSizeSp(sizeSp: Int) {
        context.dataStore.edit { it[Keys.QURAN_FONT_SIZE_SP] = sizeSp.coerceIn(22, 42) }
    }

    suspend fun setLastBookmark(surahNumber: Int, ayahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_BOOKMARK_SURAH] = surahNumber
            it[Keys.LAST_BOOKMARK_AYAH] = ayahNumber.coerceAtLeast(1)
        }
    }

    suspend fun setMushafCreamPaper(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUSHAF_CREAM_PAPER] = enabled }
    }

    suspend fun setMushafShowInlineLabels(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUSHAF_SHOW_INLINE_LABELS] = enabled }
    }

    suspend fun setLastMushafBookmark(surahNumber: Int, ayahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_MUSHAF_SURAH] = surahNumber.coerceIn(1, 114)
            it[Keys.LAST_MUSHAF_AYAH] = ayahNumber.coerceAtLeast(1)
        }
    }
}
