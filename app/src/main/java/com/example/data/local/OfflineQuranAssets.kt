package com.example.data.local

import android.content.Context
import android.util.Log
import com.example.data.model.AyahInfo
import com.example.data.tajweed.ParsedTajweedAyah
import com.example.data.tajweed.TajweedMarkupParser
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream

private const val TAG = "OfflineQuranAssets"

/**
 * Instant, 100% offline access to the complete verified Quran (all 114 Surahs, 6,236 ayahs)
 * bundled as compact gzipped JSON assets inside `app/src/main/assets/`:
 * - `quran_uthmani.json.gz` (~299 KB)
 * - `quran_tajweed.json.gz` (~405 KB)
 * - `tafsir_muyassar.json.gz` (~564 KB)
 */
object OfflineQuranAssets {

    private const val UTHMANI_ASSET = "quran_uthmani.json.gz"
    private const val TAJWEED_ASSET = "quran_tajweed.json.gz"
    private const val TAFSIR_ASSET = "tafsir_muyassar.json.gz"

    @Volatile
    private var uthmaniRoot: JSONObject? = null

    @Volatile
    private var tajweedRoot: JSONObject? = null

    @Volatile
    private var tafsirRoot: JSONObject? = null

    private fun readGzipJson(context: Context, assetName: String): JSONObject? = try {
        context.applicationContext.assets.open(assetName).use { raw ->
            GZIPInputStream(raw).use { gz ->
                BufferedReader(InputStreamReader(gz, Charsets.UTF_8)).use { reader ->
                    JSONObject(reader.readText())
                }
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to load offline asset $assetName", e)
        null
    }

    private fun getUthmaniRoot(context: Context): JSONObject? {
        uthmaniRoot?.let { return it }
        return synchronized(this) {
            uthmaniRoot ?: readGzipJson(context, UTHMANI_ASSET).also { uthmaniRoot = it }
        }
    }

    private fun getTajweedRoot(context: Context): JSONObject? {
        tajweedRoot?.let { return it }
        return synchronized(this) {
            tajweedRoot ?: readGzipJson(context, TAJWEED_ASSET).also { tajweedRoot = it }
        }
    }

    private fun getTafsirRoot(context: Context): JSONObject? {
        tafsirRoot?.let { return it }
        return synchronized(this) {
            tafsirRoot ?: readGzipJson(context, TAFSIR_ASSET).also { tafsirRoot = it }
        }
    }

    fun getUthmaniSurah(context: Context, surahNumber: Int): List<AyahInfo> {
        val arr = getUthmaniRoot(context)?.optJSONArray(surahNumber.toString()) ?: return emptyList()
        val result = ArrayList<AyahInfo>(arr.length())
        for (i in 0 until arr.length()) {
            val row = arr.optJSONArray(i) ?: continue
            val ayahNum = row.optInt(0)
            val globalNum = row.optInt(1)
            val text = row.optString(2).trim()
            if (text.isNotEmpty()) {
                result.add(AyahInfo(surahNumber, ayahNum, globalNum, text))
            }
        }
        return result
    }

    fun getTajweedSurah(context: Context, surahNumber: Int): List<ParsedTajweedAyah> {
        val arr = getTajweedRoot(context)?.optJSONArray(surahNumber.toString()) ?: return emptyList()
        val result = ArrayList<ParsedTajweedAyah>(arr.length())
        for (i in 0 until arr.length()) {
            val row = arr.optJSONArray(i) ?: continue
            val ayahNum = row.optInt(0)
            val globalNum = row.optInt(1)
            val markup = row.optString(2).trim()
            if (markup.isNotEmpty()) {
                result.add(
                    TajweedMarkupParser.parse(
                        surahNumber = surahNumber,
                        numberInSurah = ayahNum,
                        globalNumber = globalNum,
                        markup = markup
                    )
                )
            }
        }
        return result
    }

    fun getTafsirMuyassarSurah(context: Context, surahNumber: Int): Map<Int, String> {
        val arr = getTafsirRoot(context)?.optJSONArray(surahNumber.toString()) ?: return emptyMap()
        val result = LinkedHashMap<Int, String>(arr.length())
        for (i in 0 until arr.length()) {
            val row = arr.optJSONArray(i) ?: continue
            val ayahNum = row.optInt(0)
            val text = row.optString(2).trim()
            if (ayahNum > 0 && text.isNotEmpty()) {
                result[ayahNum] = text
            }
        }
        return result
    }
}
