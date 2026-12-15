package com.ashynkevich.timephaser.platform

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.ashynkevich.timephaser.ui.session.SessionFeedback

/** Plays a short beep and a short vibration when a new phase starts. */
class AndroidSessionFeedback(context: Context) : SessionFeedback {

    private val appContext = context.applicationContext

    private val toneGenerator: ToneGenerator? by lazy {
        runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, VOLUME) }.getOrNull()
    }

    override fun onPhaseStarted() {
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, TONE_MS) }
        runCatching {
            vibrator()?.vibrate(
                VibrationEffect.createOneShot(TONE_MS.toLong(), VibrationEffect.DEFAULT_AMPLITUDE),
            )
        }
    }

    private fun vibrator(): Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private companion object {
        const val VOLUME = 80
        const val TONE_MS = 120
    }
}
