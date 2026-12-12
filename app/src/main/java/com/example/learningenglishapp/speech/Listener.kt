package com.example.learningenglishapp.speech

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import com.example.learningenglishapp.learn.Privacy
import com.example.learningenglishapp.learn.Progress

/**
 * One listening turn at a time.
 *
 * Privacy rules, do not relax them:
 * - only the on-device recogniser is ever used, never a cloud one;
 * - nothing is heard unless a parent has agreed (see [Privacy]);
 * - no audio is recorded to a file, and what was heard is never stored or logged.
 */
class Listener(private val context: Context, private val progress: Progress) {

    interface Callback {
        /** How long she may pause between words before we take it as her answer. */
        val patience: Long get() = 1500L

        fun onReady()
        fun onLevel(level: Float)

        /** True if this is already the answer we hoped for, so there is no need to wait. */
        fun isEnough(guesses: List<String>): Boolean = false

        /** Empty when she said nothing we could make out. */
        fun onHeard(guesses: List<String>)

        /** Someone spoke, but no English words could be made of it. */
        fun onUnclear() = onHeard(emptyList())

        /** Listening is not possible or not allowed here. */
        fun onUnavailable()
    }

    private val main = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var callback: Callback? = null
    private val timeout = Runnable { deliver(heardSoFar) }
    private var heardSoFar = emptyList<String>()
    private var spoke = false

    /** Stops waiting for the recogniser to make up its mind. */
    private val settle = Runnable { if (heardSoFar.isNotEmpty()) deliver(heardSoFar) }

    fun canListen() = Privacy.mayListen(
        consent = progress.voiceConsent,
        permission = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
        onDevice = onDevicePossible(),
    )

    private fun onDevicePossible() = Build.VERSION.SDK_INT >= 31 &&
        !languageMissing && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

    fun listen(callback: Callback) {
        stop()
        this.callback = callback
        if (Build.VERSION.SDK_INT < 31 || !canListen()) return unavailable()
        val speech = SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
        recognizer = speech
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 8)
            // A request only: some recognisers ignore it.
            .putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, callback.patience)

        speech.setRecognitionListener(object : RecognitionListener {
            private var partial = emptyList<String>()

            /** A destroyed recogniser can still report; ignore it. */
            private val current get() = recognizer === speech

            override fun onReadyForSpeech(params: Bundle?) {
                if (current) this@Listener.callback?.onReady()
            }

            override fun onRmsChanged(rmsdB: Float) {
                if (current) this@Listener.callback?.onLevel(((rmsdB + 2f) / 12f).coerceIn(0f, 1f))
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val words = guesses(partialResults)
                if (!current || words.isEmpty()) return
                partial = words
                heardSoFar = words
                if (this@Listener.callback?.isEnough(words) == true) return deliver(words)
                // She has gone quiet if nothing new arrives for a moment.
                main.removeCallbacks(settle)
                main.postDelayed(settle, callback.patience)
            }

            override fun onResults(results: Bundle?) {
                if (current) deliver(guesses(results).ifEmpty { partial })
            }

            override fun onError(error: Int) {
                Log.i(TAG, "recognizer error $error")
                if (!current) return
                when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> deliver(partial)
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> unavailable()
                    in LANGUAGE_ERRORS -> {
                        // The offline English model is missing: ask Android to fetch it. No voice is sent.
                        if (Build.VERSION.SDK_INT >= 33) runCatching { speech.triggerModelDownload(intent) }
                        languageMissing = true
                        unavailable()
                    }
                    else -> if (++failures >= 3) unavailable() else deliver(emptyList())
                }
            }

            override fun onBeginningOfSpeech() {
                if (current) spoke = true
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                if (!current) return
                main.removeCallbacks(settle)
                main.postDelayed(settle, QUIET_AFTER_SPEECH)
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        speech.startListening(intent)
        main.postDelayed(timeout, 20_000)
    }

    private fun guesses(results: Bundle?): List<String> =
        results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty().filter { it.isNotBlank() }

    private fun deliver(guesses: List<String>) {
        val target = callback ?: return
        if (guesses.isNotEmpty()) failures = 0
        Log.i(TAG, "heard ${guesses.size} guess(es)")
        val unclear = guesses.isEmpty() && spoke
        stop()
        if (unclear) target.onUnclear() else target.onHeard(guesses)
    }

    private fun unavailable() {
        val target = callback ?: return
        failures = 0
        stop()
        target.onUnavailable()
    }

    fun stop() {
        main.removeCallbacks(timeout)
        main.removeCallbacks(settle)
        heardSoFar = emptyList()
        callback = null
        spoke = false
        recognizer?.let {
            recognizer = null
            runCatching { it.cancel() }
            runCatching { it.destroy() }
        }
    }

    private companion object {
        const val TAG = "Listener"
        const val QUIET_AFTER_SPEECH = 700L
        var languageMissing = false
        var failures = 0

        /** ERROR_LANGUAGE_NOT_SUPPORTED and ERROR_LANGUAGE_UNAVAILABLE. */
        val LANGUAGE_ERRORS = setOf(12, 13)
    }
}
