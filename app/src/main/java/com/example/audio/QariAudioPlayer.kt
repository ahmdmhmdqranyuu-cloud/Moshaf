package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.data.remote.AlQuranApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "QariAudioPlayer"

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val playingGlobalAyah: Int? = null,
    val isContinuousMode: Boolean = false,
    val errorMessage: String? = null
)

class QariAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun playAyah(
        reciterId: String,
        globalAyahNumber: Int,
        isContinuous: Boolean = false,
        onCompleted: (() -> Unit)? = null
    ) {
        stop()
        val url = AlQuranApiService.buildReciterAudioUrl(reciterId, globalAyahNumber)
        _state.value = AudioPlaybackState(
            isPreparing = true,
            playingGlobalAyah = globalAyahNumber,
            isContinuousMode = isContinuous
        )

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener {
                    it.start()
                    _state.value = AudioPlaybackState(
                        isPlaying = true,
                        isPreparing = false,
                        playingGlobalAyah = globalAyahNumber,
                        isContinuousMode = isContinuous
                    )
                }
                setOnCompletionListener {
                    releasePlayer()
                    onCompleted?.invoke()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra url=$url")
                    _state.value = AudioPlaybackState(
                        errorMessage = "تعذر تشغيل تلاوة الشيخ. تأكد من الاتصال بالإنترنت."
                    )
                    releasePlayer(keepError = true)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start audio playback", e)
            _state.value = AudioPlaybackState(
                errorMessage = "تعذر تشغيل الصوت: ${e.localizedMessage ?: ""}"
            )
        }
    }

    fun stop() {
        releasePlayer(keepError = false)
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    private fun releasePlayer(keepError: Boolean = false) {
        val currentError = if (keepError) _state.value.errorMessage else null
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.reset()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            _state.value = AudioPlaybackState(errorMessage = currentError)
        }
    }
}
