package com.example.learningenglishapp

import com.example.learningenglishapp.content.ChineseClips
import com.example.learningenglishapp.content.Script
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

class ChineseVoiceTest {
    @Test fun everyMandarinSentenceHasExactlyOneClip() {
        // The list tools/make_chinese_voice.py records from.
        File("build/zh_lines.txt").apply { parentFile!!.mkdirs() }
            .writeText(Script.recorded.sorted().joinToString("\n"))

        val wanted = Script.recorded.map { ChineseClips.path(it) }.toSet()
        val stored = File("src/main/assets/zh").listFiles().orEmpty().map { "zh/${it.name}" }.toSet()
        // The audio is not in git: a fresh copy has none until it is recorded.
        assumeTrue("No Mandarin audio yet: see tools/make_chinese_voice.py", stored.isNotEmpty())
        val help = "Run tools/make_chinese_voice.py (see the top of that file)"
        assertEquals("$help. Missing clips", emptySet<String>(), wanted - stored)
        assertEquals("$help. Unused clips", emptySet<String>(), stored - wanted)
    }

    @Test fun highlightsMoveForwardThroughTheSentence() {
        val text = "哈囉 Jojo！我是 Mimi。"
        val parts = ChineseClips.parts(text)
        assertEquals(listOf("哈", "囉", "Jojo", "我", "是", "Mimi"), parts.map { text.substring(it.from, it.to) })
        assertEquals(0f, parts.first().at)
        assertTrue(parts.zipWithNext().all { (a, b) -> a.at < b.at })
        assertTrue(parts.last().at < 1f)
    }
}
