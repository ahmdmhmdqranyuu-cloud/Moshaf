package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

private const val TAG = "RecitationAlertFeedback"

class RecitationAlertFeedback(private val context: Context) {

    fun triggerGentleAlert(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) {
            playGentleTone()
        }
        if (vibrationEnabled) {
            vibrateGently()
        }
    }

    private fun playGentleTone() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 40)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 180)
        } catch (e: Exception) {
            Log.w(TAG, "Could not play alert tone", e)
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrateGently() {
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(VibrationEffect.createOneShot(110L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    it.vibrate(110L)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not vibrate", e)
        }
    }
}
