package com.example.learningenglishapp.content

import java.security.MessageDigest

/**
 * The recorded Mandarin teacher. Every sentence in [Script.chinese] has one audio clip in the
 * app's assets, made on a computer by tools/make_chinese_voice.py.
 */
object ChineseClips {
    /** Where the clip for [text] is stored. The script above uses the same rule. */
    fun path(text: String): String {
        val digest = MessageDigest.getInstance("SHA-1").digest(text.toByteArray())
        return "zh/" + digest.take(8).joinToString("") { "%02x".format(it) } + ".ogg"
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
