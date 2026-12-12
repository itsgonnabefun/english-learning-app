package com.example.learningenglishapp

import com.example.learningenglishapp.content.Curriculum
import com.example.learningenglishapp.content.Learned
import com.example.learningenglishapp.content.Script
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewTest {
    @Test fun nothingToReviewBeforeTheFirstStep() = assertTrue(Learned.of(0, emptySet(), emptySet()).isEmpty)

    @Test fun onlyFinishedStepsComeBack() {
        val two = Learned.of(2, emptySet(), emptySet())
        assertEquals(listOf("cat", "dog", "duck", "cow", "pig"), two.words.map { it.en })
        assertTrue(two.items.any { it.en == "Hello" })
        assertTrue(two.items.none { it.en == "apple" })
        assertTrue(two.sentences.isEmpty())
    }

    @Test fun everythingReviewSaysIsAllowed() {
        val all = Learned.of(Curriculum.lessons.size, emptySet(), emptySet())
        all.items.flatMap { it.lines }.forEach { (text, chinese) ->
            assertTrue(text, text in if (chinese) Script.chinese else Script.english)
        }
        all.sentences.forEach {
            assertTrue(it.example, it.example in Script.english)
            assertTrue(it.exampleZh, it.exampleZh in Script.chinese)
        }
        assertEquals(all.items.size, all.items.map { it.en.lowercase() }.toSet().size)
    }
}
