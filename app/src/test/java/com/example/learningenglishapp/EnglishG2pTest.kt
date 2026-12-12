package com.example.learningenglishapp

import com.example.learningenglishapp.content.Foods
import com.example.learningenglishapp.content.Script
import com.example.learningenglishapp.speech.EnglishG2p
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

class EnglishG2pTest {
    private val tiny = mapOf("hi" to "HH AY1", "mom" to "M AA1 M", "five" to "F AY1 V")
    private val g2p = EnglishG2p(tiny::get)

    @Test fun wordsBecomeTheModelsSymbols() {
        val sounds = g2p.sounds("Hi, mom!")!!
        assertArrayEquals(intArrayOf(56, 46, 3, 80, 3, 62, 41, 62, 3, 83), sounds.ids)
        assertArrayEquals(intArrayOf(0, 1, 0, 0, 0, 0, 1, 0, 0, 0), sounds.tones)
        assertNotNull(g2p.sounds("mom's 5"))
    }

    @Test fun unknownWordsAreNotGuessed() = assertNull(g2p.sounds("hi Xqzzy"))

    /** Against PrimeTTS's own front end; needs tools/prepare_talk_voice.py to have run. */
    @Test fun matchesThePythonFrontEnd() {
        val reference = File("../models/talk_reference.txt")
        val dictionary = File("src/main/assets/primetts/english.txt")
        assumeTrue(reference.exists() && dictionary.exists())
        val words = dictionary.readLines().associate { it.substringBefore('\t') to it.substringAfter('\t') }
        val real = EnglishG2p(words::get)
        reference.readLines().forEach { row ->
            val (line, ids, tones, langs) = row.split('\t')
            val sounds = real.sounds(line)!!
            assertArrayEquals(line, ids.split(' ').map(String::toInt).toIntArray(), sounds.ids)
            assertArrayEquals(line, tones.split(' ').map(String::toInt).toIntArray(), sounds.tones)
            assertArrayEquals(line, langs.split(' ').map(String::toInt).toIntArray(), sounds.langs)
        }
        // Everything the tablet teacher and the food facts say can be spoken.
        Foods.facts.values.forEach { assertTrue(it.meaning, real.sounds(it.meaning) != null) }
        Script.english.filter { it.endsWith("?") }.forEach { assertNotNull(it, real.sounds(it)) }
    }
}
