package com.example.learningenglishapp.speech

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.LongBuffer
import java.nio.channels.FileChannel
import java.util.concurrent.Executors

/**
 * PrimeTTS v2.1 (voice "Xinran") running on the tablet, for sentences that cannot
 * be recorded in advance. The model and dictionary are put into assets/primetts
 * by tools/prepare_talk_voice.py; without them the tablet's own voice is used.
 */
class PrimeVoice(context: Context) {
    private val app = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()

    // Only touched on the worker thread.
    private var session: OrtSession? = null
    private var g2p: EnglishG2p? = null

    /** Loads the model ahead of the first sentence. */
    fun load() = worker.execute { ready() }

    /** Frees the model's memory. */
    fun release() = worker.execute {
        session?.close()
        session = null
        g2p = null
    }

    /** Tells [answer] whether every word of [text] can be spoken. */
    fun canSay(text: String, answer: (Boolean) -> Unit) = worker.execute {
        val possible = ready() && g2p?.sounds(text) != null
        main.post { answer(possible) }
    }

    /** Gives [done] a WAV file of [text], or null if it could not be made. */
    fun synthesize(text: String, slow: Boolean, done: (ByteArray?) -> Unit) = worker.execute {
        val wav = try {
            val began = SystemClock.elapsedRealtime()
            val made = if (ready()) g2p?.sounds(text)?.let { run(it, if (slow) 1.25f else 1.05f) } else null
            // Times only, never the words.
            made?.let { Log.i(TAG, "${(it.size - 44) / 32} ms of speech in ${SystemClock.elapsedRealtime() - began} ms") }
            made
        } catch (e: Exception) {
            Log.w(TAG, "Could not synthesise a sentence", e)
            null
        }
        main.post { done(wav) }
    }

    private fun ready(): Boolean {
        if (session != null) return true
        return try {
            val words = HashMap<String, String>(160_000)
            app.assets.open("primetts/english.txt").bufferedReader().forEachLine {
                val tab = it.indexOf('\t')
                words[it.substring(0, tab)] = it.substring(tab + 1)
            }
            g2p = EnglishG2p(words::get)
            val model = app.assets.openFd("primetts/model.onnx").use { asset ->
                asset.createInputStream().channel.map(FileChannel.MapMode.READ_ONLY, asset.startOffset, asset.length)
            }
            val options = OrtSession.SessionOptions().apply { setIntraOpNumThreads(4) }
            session = OrtEnvironment.getEnvironment().createSession(model, options)
            true
        } catch (e: Throwable) {
            // Not installed, or a device this library does not run on.
            Log.w(TAG, "PrimeTTS is not available", e)
            false
        }
    }

    private fun run(sounds: EnglishG2p.Sounds, lengthScale: Float): ByteArray {
        val environment = OrtEnvironment.getEnvironment()
        // The model expects a blank between all symbols.
        fun blanks(values: IntArray) = LongArray(values.size * 2 + 1) { if (it % 2 == 1) values[it / 2].toLong() else 0L }
        fun longs(values: LongArray, vararg shape: Long) =
            OnnxTensor.createTensor(environment, LongBuffer.wrap(values), shape)
        fun float(value: Float) =
            OnnxTensor.createTensor(environment, FloatBuffer.wrap(floatArrayOf(value)), longArrayOf(1))

        val ids = blanks(sounds.ids)
        val length = ids.size.toLong()
        val inputs = mapOf(
            "x" to longs(ids, 1, length),
            "tone" to longs(blanks(sounds.tones), 1, length),
            "lang" to longs(blanks(sounds.langs), 1, length),
            "x_lengths" to longs(longArrayOf(length), 1),
            "sid" to longs(longArrayOf(XINRAN), 1),
            "noise_scale" to float(0.667f),
            "length_scale" to float(lengthScale),
        )
        try {
            session!!.run(inputs).use { results ->
                val buffer = (results.get(0) as OnnxTensor).floatBuffer
                return wav(FloatArray(buffer.remaining()).also { buffer.get(it) })
            }
        } finally {
            inputs.values.forEach { it.close() }
        }
    }

    /** 16-bit mono WAV with the silence at both ends trimmed. */
    private fun wav(samples: FloatArray): ByteArray {
        val peak = samples.maxOf { kotlin.math.abs(it) }.coerceAtLeast(0.01f)
        val loud = 0.02f * peak
        val first = (samples.indexOfFirst { kotlin.math.abs(it) > loud } - RATE / 20).coerceAtLeast(0)
        val last = (samples.indexOfLast { kotlin.math.abs(it) > loud } + RATE / 8).coerceAtMost(samples.size)
        val data = (last - first) * 2
        val out = ByteBuffer.allocate(44 + data).order(ByteOrder.LITTLE_ENDIAN)
        out.put("RIFF".toByteArray()).putInt(36 + data).put("WAVEfmt ".toByteArray())
        out.putInt(16).putShort(1).putShort(1).putInt(RATE).putInt(RATE * 2).putShort(2).putShort(16)
        out.put("data".toByteArray()).putInt(data)
        for (i in first until last) out.putShort((samples[i] / peak * 0.9f * Short.MAX_VALUE).toInt().toShort())
        return out.array()
    }

    private companion object {
        const val TAG = "PrimeVoice"
        const val RATE = 16000
        const val XINRAN = 0L
    }
}
