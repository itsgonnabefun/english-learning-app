package com.example.learningenglishapp

import com.example.learningenglishapp.content.ChineseClips
import com.example.learningenglishapp.content.Script
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccentTest {
    private fun parts(text: String) = ChineseClips.segments(text).map { it.text to it.english }

    @Test fun englishWordsAreLeftToTheEnglishVoice() {
        assertEquals(
            listOf("morning" to true, "是早上。早上看到人，就說" to false, "good morning" to true),
            parts("morning 是早上。早上看到人，就說 good morning。").map { (text, english) ->
                text.trimEnd('.') to english
            },
        )
        assertEquals(listOf("什麼動物哞哞叫？" to false), parts("什麼動物哞哞叫？"))
    }

    @Test fun theMandarinVoiceNeverGetsEnglish() {
        Script.recorded.forEach { piece -> assertFalse(piece, Regex("[A-Za-z]").containsMatchIn(piece)) }
        Script.chinese.forEach { line ->
            ChineseClips.segments(line).forEach {
                assertTrue(line, line.substring(it.from, it.from + it.text.length) == it.text)
            }
        }
    }
}
