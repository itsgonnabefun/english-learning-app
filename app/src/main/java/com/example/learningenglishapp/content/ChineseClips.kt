package com.example.learningenglishapp.content

import java.security.MessageDigest

/**
 * The recorded Mandarin teacher. Every piece in [Script.recorded] has one audio clip in the
 * app's assets, made on a computer by tools/make_chinese_voice.py.
 */
object ChineseClips {
    /** Where the clip for [text] is stored. The script above uses the same rule. */
    fun path(text: String): String {
        val digest = MessageDigest.getInstance("SHA-1").digest(text.toByteArray())
        return "zh/" + digest.take(8).joinToString("") { "%02x".format(it) } + ".ogg"
    }

    /** A stretch of a Mandarin sentence, beginning at [from], said by one voice. */
    data class Segment(val from: Int, val text: String, val english: Boolean)

    private val englishRun = Regex("[A-Za-z]+(?:'[A-Za-z]+)?(?:[ ,]+[A-Za-z]+(?:'[A-Za-z]+)?)*[.!?]?")

    /**
     * The Mandarin voice gives English words a Mandarin accent, so a sentence that
     * mixes the two is cut up: English words are for the English voice.
     */
    fun segments(text: String): List<Segment> {
        val found = ArrayList<Segment>()
        fun chinese(from: Int, to: Int) {
            var start = from
            var end = to
            while (start < end && (text[start].isWhitespace() || text[start] in "，。、！？：；」』）,.!?")) start++
            while (end > start && (text[end - 1].isWhitespace() || text[end - 1] in "「『（")) end--
            val piece = text.substring(start, end)
            if (piece.any { it.isLetter() }) found.add(Segment(start, piece, english = false))
        }
        var done = 0
        englishRun.findAll(text).forEach {
            chinese(done, it.range.first)
            found.add(Segment(it.range.first, it.value, english = true))
            done = it.range.last + 1
        }
        // A sentence without English stays whole.
        if (found.isEmpty()) return listOf(Segment(0, text, english = false))
        chinese(done, text.length)
        return found
    }

    /** One thing to light up: [from] until [to] in the text, starting [at] this far into the clip. */
    data class Part(val from: Int, val to: Int, val at: Float)

    /**
     * The clips carry no word timings, so these are estimates: a Chinese character takes one
     * beat, an English word a little more, and punctuation is a short pause.
     */
    fun parts(text: String): List<Part> {
        val found = ArrayList<Pair<IntRange, Float>>()
        var beats = 0f
        Regex("[A-Za-z']+|.").findAll(text).forEach {
            val first = it.value.first()
            when {
                first in 'A'..'Z' || first in 'a'..'z' -> {
                    found.add(it.range to beats)
                    beats += 0.8f + it.value.length * 0.2f
                }
                first.isLetterOrDigit() -> {
                    found.add(it.range to beats)
                    beats += 1f
                }
                !first.isWhitespace() && found.isNotEmpty() -> beats += 0.7f
            }
        }
        // A pause after the last word is trimmed from the clip.
        val last = found.lastOrNull() ?: return emptyList()
        val length = last.second + 1f
        return found.map { (range, at) -> Part(range.first, range.last + 1, at / length) }
    }
}
