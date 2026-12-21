package com.example.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sqrt

private const val TAG = "AudioChunkRecorder"
const val SAMPLE_RATE_HZ = 16_000
private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
private const val BYTES_PER_SAMPLE = 2

// Short segments kept strictly in RAM for low-latency Tajweed analysis and privacy
private const val MIN_VOICE_RMS = 0.022f
private const val SILENCE_TRIGGER_MS = 1_100L
private const val MAX_CHUNK_MS = 5_500L
private const val MIN_CHUNK_MS = 900L

class AudioChunkRecorder {

    private var audioRecord: AudioRecord? = null

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    @Volatile
    private var isPausedFlag: Boolean = false

    @Volatile
    private var forceFlushFlag: Boolean = false

    @Volatile
    private var stopRequested: Boolean = false

    fun setPaused(paused: Boolean) {
        isPausedFlag = paused
        if (paused) {
            _amplitude.value = 0f
        }
    }

    fun requestFlush() {
        forceFlushFlag = true
    }

    fun requestStop() {
        stopRequested = true
    }

    /**
     * Streams live audio from the microphone in memory only (no files saved to disk).
     * Emits WAV-encoded short recitation segments on natural pauses or max chunk duration.
     */
    @SuppressLint("MissingPermission")
    suspend fun recordLoop(
        onChunkReady: suspend (wavBytes: ByteArray) -> Unit,
        onError: (String) -> Unit
    ) = withContext(Dispatchers.IO) {
        val minBuf = AudioRecord.getMinBufferSize(SAMPLE_RATE_HZ, CHANNEL_CONFIG, AUDIO_FORMAT)
        if (minBuf <= 0) {
            onError("تعذر تهيئة الميكروفون على هذا الجهاز.")
            return@withContext
        }

        val bufferSize = maxOf(minBuf * 2, SAMPLE_RATE_HZ / 2 * BYTES_PER_SAMPLE)
        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE_HZ,
                CHANNEL_CONFIG,
                AUDIO_FORMAT,
                bufferSize
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create AudioRecord", e)
            onError("تعذر فتح الميكروفون: ${e.localizedMessage ?: ""}")
            return@withContext
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            onError("الميكروفون غير جاهز حالياً. يرجى التأكد من عدم استخدامه في تطبيق آخر.")
            return@withContext
        }

        audioRecord = recorder
        stopRequested = false
        forceFlushFlag = false
        isPausedFlag = false

        val readBuffer = ShortArray(SAMPLE_RATE_HZ / 10) // 100ms frames
        val pcmStream = ByteArrayOutputStream()
        var speechDetectedInChunk = false
        var silenceAccumMs = 0L
        var chunkDurationMs = 0L

        try {
            recorder.startRecording()
            while (currentCoroutineContext().isActive && !stopRequested) {
                val readCount = recorder.read(readBuffer, 0, readBuffer.size)
                if (readCount <= 0) continue

                if (isPausedFlag) {
                    _amplitude.value = 0f
                    pcmStream.reset()
                    speechDetectedInChunk = false
                    silenceAccumMs = 0L
                    chunkDurationMs = 0L
                    forceFlushFlag = false
                    continue
                }

                // Compute normalized RMS amplitude for live visual feedback & VAD
                var sumSquares = 0.0
                val byteBuf = ByteBuffer.allocate(readCount * BYTES_PER_SAMPLE).order(ByteOrder.LITTLE_ENDIAN)
                for (i in 0 until readCount) {
                    val sample = readBuffer[i]
                    byteBuf.putShort(sample)
                    val normalized = sample / 32768.0
                    sumSquares += normalized * normalized
                }
                val rms = sqrt(sumSquares / readCount).toFloat()
                _amplitude.value = (rms * 5.5f).coerceIn(0f, 1f)

                val frameMs = (readCount * 1000L) / SAMPLE_RATE_HZ
                if (rms >= MIN_VOICE_RMS) {
                    speechDetectedInChunk = true
                    silenceAccumMs = 0L
                } else if (speechDetectedInChunk) {
                    silenceAccumMs += frameMs
                }

                if (speechDetectedInChunk) {
                    pcmStream.write(byteBuf.array())
                    chunkDurationMs += frameMs
                }

                val shouldFlushOnPause = speechDetectedInChunk &&
                    silenceAccumMs >= SILENCE_TRIGGER_MS &&
                    chunkDurationMs >= MIN_CHUNK_MS
                val shouldFlushOnMax = speechDetectedInChunk && chunkDurationMs >= MAX_CHUNK_MS
                val shouldFlushManual = forceFlushFlag && chunkDurationMs >= 350L

                if (shouldFlushOnPause || shouldFlushOnMax || shouldFlushManual) {
                    val pcmBytes = pcmStream.toByteArray()
                    pcmStream.reset()
                    speechDetectedInChunk = false
                    silenceAccumMs = 0L
                    chunkDurationMs = 0L
                    forceFlushFlag = false

                    val wavBytes = encodePcmToWav(pcmBytes, SAMPLE_RATE_HZ, 1, 16)
                    onChunkReady(wavBytes)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during microphone recording loop", e)
            onError("حدث خطأ أثناء الاستماع: ${e.localizedMessage ?: ""}")
        } finally {
            _amplitude.value = 0f
            try {
                recorder.stop()
            } catch (_: Exception) {
            }
            recorder.release()
            audioRecord = null
            pcmStream.reset()
        }
    }

    private fun encodePcmToWav(
        pcmData: ByteArray,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val totalDataLen = pcmData.size + 36
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)

        header.put("RIFF".toByteArray(Charsets.US_ASCII))
        header.putInt(totalDataLen)
        header.put("WAVE".toByteArray(Charsets.US_ASCII))
        header.put("fmt ".toByteArray(Charsets.US_ASCII))
        header.putInt(16) // PCM chunk size
        header.putShort(1.toShort()) // PCM format
        header.putShort(channels.toShort())
        header.putInt(sampleRate)
        header.putInt(byteRate)
        header.putShort(blockAlign.toShort())
        header.putShort(bitsPerSample.toShort())
        header.put("data".toByteArray(Charsets.US_ASCII))
        header.putInt(pcmData.size)

        val out = ByteArrayOutputStream(44 + pcmData.size)
        out.write(header.array())
        out.write(pcmData)
        return out.toByteArray()
    }
}
