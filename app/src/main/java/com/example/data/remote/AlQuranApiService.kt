package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SurahListResponse(
    val code: Int,
    val status: String,
    val data: List<SurahDto>
)

@JsonClass(generateAdapter = true)
data class SurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val revelationType: String,
    val numberOfAyahs: Int
)

@JsonClass(generateAdapter = true)
data class SurahDetailResponse(
    val code: Int,
    val status: String,
    val data: SurahDetailDto
)

@JsonClass(generateAdapter = true)
data class SurahDetailDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val ayahs: List<AyahDto>
)

@JsonClass(generateAdapter = true)
data class AyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int
)

interface AlQuranApiService {
    @GET("surah")
    suspend fun getAllSurahs(): SurahListResponse

    @GET("surah/{surahNumber}/quran-uthmani")
    suspend fun getSurahUthmani(@Path("surahNumber") surahNumber: Int): SurahDetailResponse

    @GET("surah/{surahNumber}/quran-tajweed")
    suspend fun getSurahTajweed(@Path("surahNumber") surahNumber: Int): SurahDetailResponse

    @GET("surah/{surahNumber}/ar.muyassar")
    suspend fun getSurahMuyassar(@Path("surahNumber") surahNumber: Int): SurahDetailResponse

    companion object {
        private const val BASE_URL = "https://api.alquran.cloud/v1/"

        fun buildReciterAudioUrl(reciterId: String, globalAyahNumber: Int): String =
            "https://cdn.islamic.network/quran/audio/128/$reciterId/$globalAyahNumber.mp3"

        fun create(): AlQuranApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(AlQuranApiService::class.java)
        }
    }
}
