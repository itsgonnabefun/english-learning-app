package com.example.learningenglishapp.speech

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaDataSource
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.learningenglishapp.content.ChineseClips
import com.example.learningenglishapp.content.Script
import com.example.learningenglishapp.learn.Progress
import com.example.learningenglishapp.teacher.SafeText
import java.util.Locale
import android.speech.tts.Voice as SystemVoice

/**
 * The teacher: a gentle woman's voice for English, and recorded Taiwanese Mandarin for help.
 * She only says sentences listed in [Script], or replies that passed [SafeText],
 * using voices and clips stored on the tablet.
 * One line is heard at a time; the others wait their turn.
 */
class Voice(context: Context, private val progress: Progress) {

    private class Line(
        val id: String,
        val text: String,
        val chinese: Boolean,
        val onWord: ((Int, Int) -> Unit)?,
        val onDone: (() -> Unit)?,
        /** Already checked by [SafeText], so it need not be in the script. */
        val checked: Boolean = false,
    )

    private val app = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val queue = ArrayDeque<Line>()
    private var current: Line? = null
    private var player: MediaPlayer? = null
    private var nextId = 0
    private var ready = false
    private var failed = false
    private val prime = PrimeVoice(context)

    private val speech = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        main.post { onInit(status == TextToSpeech.SUCCESS) }
    }

    private fun onInit(ok: Boolean) {
        ready = ok
        failed = !ok
        if (ok) {
            tts.setAudioAttributes(speech)
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String) {
                    // Safety net in case the engine never says it finished.
                    main.post {
                        current?.takeIf { it.id == utteranceId }?.let { finish(it, 6000L + it.text.length * 250L) }
                    }
                }
                override fun onDone(utteranceId: String) = ended(utteranceId, 0)

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String) = ended(utteranceId, 1500)

                override fun onRangeStart(utteranceId: String, start: Int, end: Int, frame: Int) {
                    main.post { current?.takeIf { it.id == utteranceId }?.onWord?.invoke(start, end) }
                }
            })
        }
        playNext()
    }

    /** Speaks after anything already queued. [onDone] runs on the main thread. */
    fun say(text: String, onWord: ((Int, Int) -> Unit)? = null, onDone: (() -> Unit)? = null) =
        add(text, false, onWord, onDone)

    fun sayChinese(text: String, onWord: ((Int, Int) -> Unit)? = null, onDone: (() -> Unit)? = null) =
        add(text, true, onWord, onDone)

    /** The speaking teacher's replies, which are composed as she talks with the child. */
    fun sayTeacher(line: SafeText, chinese: Boolean = false, onWord: ((Int, Int) -> Unit)? = null, onDone: (() -> Unit)? = null) =
        add(line.text, chinese, onWord, onDone, checked = true)

    /** PrimeTTS takes memory, so it is loaded only while the speaking teacher is open. */
    fun prepareTeacher() {
        prime.load()
    }

    fun releaseTeacher() {
        prime.release()
    }

    private fun add(
        text: String,
        chinese: Boolean,
        onWord: ((Int, Int) -> Unit)?,
        onDone: (() -> Unit)?,
        checked: Boolean = false,
    ) {
        queue.addLast(Line("line${nextId++}", text, chinese, onWord, onDone, checked))
        playNext()
    }

    private fun playNext() {
        if (current != null) return
        val line = queue.removeFirstOrNull() ?: return
        current = line
        val allowed = if (line.chinese) Script.chinese else Script.english
        if (!line.checked && line.text !in allowed) {
            // Stay silent, but let the lesson carry on.
            Log.w("Voice", "Refused a line that is not part of the app's script")
            return finish(line, 300)
        }
        // The teacher's Mandarin questions are recorded; what it composes in English is not.
        if (line.chinese && playClip(line)) return
        if (line.checked && !line.chinese) return speakPrime(line)
        speakSystem(line)
    }

    /** With the tablet's own voice. */
    private fun speakSystem(line: Line) {
        when {
            ready -> speak(line)
            failed -> finish(line, 1500)
            else -> {
                // Still starting up: onInit comes back for it.
                current = null
                queue.addFirst(line)
            }
        }
    }

    /** Plays the recorded Mandarin for [line]. False if it could not be opened. */
    private fun playClip(line: Line): Boolean {
        val clip = MediaPlayer()
        return try {
            app.assets.openFd(ChineseClips.path(line.text)).use {
                clip.setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }
            clip.setAudioAttributes(speech)
            clip.prepare()
            clip.setOnCompletionListener { finish(line, 0) }
            clip.setOnErrorListener { _, _, _ ->
                finish(line, 300)
                true
            }
            clip.playbackParams = clip.playbackParams.setSpeed(if (progress.slowSpeech) 0.85f else 1f)
            clip.start()
            player = clip
            follow(line, clip)
            // Safety net in case the player never says it finished.
            finish(line, clip.duration * 2L + 2000L)
            true
        } catch (e: Exception) {
            Log.w("Voice", "Could not play a recorded line", e)
            clip.release()
            false
        }
    }

    /** With PrimeTTS, a sentence at a time so that the first one is heard sooner. */
    private fun speakPrime(line: Line) {
        prime.canSay(line.text) { possible ->
            if (current !== line) return@canSay
            if (!possible) return@canSay speakSystem(line)
            val sentences = Regex("[^.!?]+[.!?]*").findAll(line.text).filter { it.value.isNotBlank() }.toList()
            // Each sentence is made while the one before it is being heard.
            val made = HashMap<Int, ByteArray?>()
            var playing = -1
            var waitingFor = 0

            fun play(index: Int) {
                if (current !== line || index != waitingFor || index !in made || playing == index) return
                val wav = made.remove(index) ?: return finish(line, 300)
                playing = index
                releasePlayer()
                val clip = MediaPlayer()
                player = clip
                try {
                    clip.setDataSource(Bytes(wav))
                    clip.setAudioAttributes(speech)
                    clip.prepare()
                    clip.setOnCompletionListener {
                        if (index == sentences.lastIndex) return@setOnCompletionListener finish(line, 0)
                        waitingFor = index + 1
                        play(index + 1)
                    }
                    clip.start()
                    follow(line, clip, sentences[index].value, sentences[index].range.first)
                } catch (e: Exception) {
                    Log.w("Voice", "Could not play a sentence", e)
                    finish(line, 300)
                }
            }

            fun make(index: Int) {
                if (current !== line || index > sentences.lastIndex) return
                prime.synthesize(sentences[index].value.trim(), progress.slowSpeech) { wav ->
                    if (current !== line) return@synthesize
                    made[index] = wav
                    play(index)
                    make(index + 1)
                }
            }
            make(0)
            // Safety net in case something never reports back.
            finish(line, 60_000L)
        }
    }

    private class Bytes(private val data: ByteArray) : MediaDataSource() {
        override fun getSize() = data.size.toLong()

        override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
            if (position >= data.size) return -1
            val count = minOf(size, data.size - position.toInt())
            data.copyInto(buffer, offset, position.toInt(), position.toInt() + count)
            return count
        }

        override fun close() {}
    }

    /** Lights up the words of a clip as it plays; [text] begins at [offset] in the line. */
    private fun follow(line: Line, clip: MediaPlayer, text: String = line.text, offset: Int = 0) {
        val onWord = line.onWord ?: return
        val parts = ChineseClips.parts(text)
        val length = clip.duration.coerceAtLeast(1).toFloat()
        var shown: ChineseClips.Part? = null
        fun tick() {
            if (current !== line || player !== clip) return
            val now = clip.currentPosition / length
            val part = parts.lastOrNull { it.at <= now }
            if (part != null && part != shown) {
                shown = part
                onWord(offset + part.from, offset + part.to)
            }
            main.postDelayed(::tick, 40)
        }
        tick()
    }

    private fun speak(line: Line) {
        if (line.chinese) useChinese() else useEnglish()
        tts.setSpeechRate(if (progress.slowSpeech) 0.8f else 0.95f)
        tts.setPitch(1.05f)
        if (tts.speak(line.text, TextToSpeech.QUEUE_FLUSH, null, line.id) != TextToSpeech.SUCCESS) {
            finish(line, 1500)
        } else {
            // Last resort if the line never even starts.
            finish(line, 60_000L)
        }
    }

    private fun ended(utteranceId: String, delayMillis: Long) {
        main.post { current?.takeIf { it.id == utteranceId }?.let { finish(it, delayMillis) } }
    }

    /** Ends a line and runs its callback once; later calls for the same line do nothing. */
    private fun finish(line: Line, delayMillis: Long) {
        main.postDelayed({
            if (current === line) {
                current = null
                releasePlayer()
                line.onWord?.invoke(0, 0)
                line.onDone?.invoke()
                playNext()
            }
        }, delayMillis)
    }

    private fun releasePlayer() {
        player?.release()
        player = null
    }

    /** True while the teacher can still be heard. */
    val speaking get() = current != null || queue.isNotEmpty() || (ready && tts.isSpeaking)

    /** Silences the teacher and forgets all pending callbacks. */
    fun stop() {
        current?.onWord?.invoke(0, 0)
        current = null
        queue.clear()
        releasePlayer()
        if (ready) tts.stop()
    }

    /** Installed offline English voices, most suitable first. */
    fun englishVoices(): List<SystemVoice> {
        if (!ready) return emptyList()
        val all = runCatching { tts.voices.orEmpty() }.getOrDefault(emptySet())
        return all.filter {
            it.locale.language == "en" && it.locale.country == "US" && !it.isNetworkConnectionRequired &&
                TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features
        }.sortedWith(compareBy({ preference(it.name) }, { it.name }))
    }

    private fun preference(name: String): Int {
        val index = SOFT_FEMALE.indexOfFirst { name.startsWith(it) }
        return if (index < 0) SOFT_FEMALE.size else index
    }

    private fun useEnglish() {
        tts.language = Locale.US
        val voices = englishVoices()
        (voices.firstOrNull { it.name == progress.voiceName } ?: voices.firstOrNull())
            ?.let { tts.voice = it }
    }

    /** Only used if a recorded clip cannot be played. */
    private fun useChinese() {
        val locale = Locale.TAIWAN
        tts.language = locale
        // Prefer a voice that works on the tablet itself.
        runCatching { tts.voices.orEmpty() }.getOrDefault(emptySet())
            .filter {
                it.locale.language == locale.language && it.locale.country == locale.country &&
                    !it.isNetworkConnectionRequired && TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features
            }
            .minByOrNull { it.name }
            ?.let { tts.voice = it }
    }

    private companion object {
        /** Google voice ids that sound like a calm adult woman. A parent can change it. */
        val SOFT_FEMALE = listOf("en-us-x-tpf", "en-us-x-tpc", "en-us-x-sfg", "en-us-x-iob", "en-us-x-iog")
    }
}
