package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

private const val TAG = "FastArabicSpeech"

/**
 * Low-latency on-device Arabic speech recognizer using partial results for instant
 * ayah-by-ayah tracking. Never run concurrently with Gemini Live audio capture.
 */
class FastArabicSpeechRecognizer(
    private val context: Context,
    private val onPartialOrFinalText: (String) -> Unit,
    private val onListeningStateChanged: (Boolean) -> Unit,
    private val onFatalUnavailable: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var active = false
    private var restartRunnable: Runnable? = null

    fun start() {
        mainHandler.post {
            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                onFatalUnavailable("خدمة التعرف الصوتي غير متوفرة على هذا الجهاز.")
                return@post
            }
            active = true
            startInternal()
        }
    }

    fun stop() {
        mainHandler.post {
            active = false
            restartRunnable?.let { mainHandler.removeCallbacks(it) }
            restartRunnable = null
            try {
                recognizer?.stopListening()
                recognizer?.cancel()
                recognizer?.destroy()
            } catch (_: Exception) {
            }
            recognizer = null
            onListeningStateChanged(false)
        }
    }

    private fun startInternal() {
        if (!active) return
        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(listener)
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar-SA")
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "ar-SA")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
            }
            recognizer?.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Unable to start SpeechRecognizer", e)
            onFatalUnavailable("تعذر تشغيل الميكروفون الفوري: ${e.localizedMessage.orEmpty()}")
        }
    }

    private fun scheduleRestart(delayMs: Long) {
        if (!active) return
        restartRunnable?.let { mainHandler.removeCallbacks(it) }
        val r = Runnable { startInternal() }
        restartRunnable = r
        mainHandler.postDelayed(r, delayMs)
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            onListeningStateChanged(true)
        }

        override fun onBeginningOfSpeech() {
            onListeningStateChanged(true)
        }

        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit

        override fun onPartialResults(partialResults: Bundle?) {
            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val text = matches?.firstOrNull().orEmpty().trim()
            if (text.isNotEmpty()) {
                Log.d(TAG, "Partial: $text")
                onPartialOrFinalText(text)
            }
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val text = matches?.firstOrNull().orEmpty().trim()
            if (text.isNotEmpty()) {
                Log.d(TAG, "Final: $text")
                onPartialOrFinalText(text)
            }
            scheduleRestart(220L)
        }

        override fun onError(error: Int) {
            if (!active) return
            when (error) {
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                    active = false
                    onListeningStateChanged(false)
                    onFatalUnavailable("إذن الميكروفون غير مفعّل.")
                }
                SpeechRecognizer.ERROR_NO_MATCH,
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                    scheduleRestart(260L)
                }
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                    scheduleRestart(700L)
                }
                else -> {
                    Log.w(TAG, "SpeechRecognizer transient error=$error")
                    scheduleRestart(900L)
                }
            }
        }
    }
}
