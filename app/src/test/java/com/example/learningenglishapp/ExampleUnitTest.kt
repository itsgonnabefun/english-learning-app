package com.example.learningenglishapp

import com.example.learningenglishapp.content.Stories
import com.example.learningenglishapp.content.Talks
import com.example.learningenglishapp.content.Words
import com.example.learningenglishapp.learn.ReviewSchedule
import com.example.learningenglishapp.learn.ReviewSchedule.Card
import com.example.learningenglishapp.learn.SpeechJudge
import com.example.learningenglishapp.learn.Verdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechJudgeTest {
    private fun judge(heard: String, target: String, key: String) =
        SpeechJudge.judge(listOf(heard), listOf(target), listOf(key))

    @Test fun fullSentence() = assertEquals(Verdict.FULL, judge("um it's a cat", "It is a cat", "cat"))

    @Test fun oneWordIsOnlyTheKey() = assertEquals(Verdict.KEY, judge("cat", "It is a cat", "cat"))

    @Test fun missingArticleIsModelledAgain() = assertEquals(Verdict.KEY, judge("it is cat", "It is a cat", "cat"))

    @Test fun forgivesAccentSlips() {
        assertEquals(Verdict.FULL, judge("sank you", "Thank you", "thank"))
        assertEquals(Verdict.FULL, judge("i like apple", "I like apples", "apple"))
    }

    @Test fun shortWordsStayDistinct() = assertEquals(Verdict.MISS, judge("car", "cat", "cat"))

    @Test fun silenceIsAMiss() =
        assertEquals(Verdict.MISS, SpeechJudge.judge(emptyList(), listOf("cat"), listOf("cat"), anyAnswer = true))

    @Test fun anyGuessCounts() =
        assertEquals(Verdict.FULL, SpeechJudge.judge(listOf("hat", "cat"), listOf("cat"), listOf("cat")))
}

class ReviewScheduleTest {
    @Test fun rememberedWordsWaitLonger() {
        val once = ReviewSchedule.answer(Card(), true, today = 100)
        val twice = ReviewSchedule.answer(once, true, today = 101)
        assertEquals(Card(1, 101), once)
        assertEquals(Card(2, 104), twice)
        assertEquals(Card(1, 105), ReviewSchedule.answer(twice, false, today = 104))
    }

    @Test fun onlyDueWordsWeakestFirst() {
        val cards = mapOf("a" to Card(3, 90), "b" to Card(1, 99), "c" to Card(1, 200))
        assertEquals(listOf("b", "a"), ReviewSchedule.due(cards, today = 100, limit = 3))
    }
}

/** Catches typos when stories or conversations are added. */
class ContentTest {
    @Test fun storiesAreConsistent() {
        val extras = setOf("bunny", "basket", "gift")
        Stories.all.forEach { story ->
            val text = story.pages.joinToString(" ") { it.text.lowercase() }
            story.words.forEach { assertTrue("${story.id}: $it is never read", Words[it].en in text) }
            story.spell.forEach { assertTrue(it in story.words) }
            story.pages.flatMap { it.pictures }.forEach {
                assertTrue("${story.id}: no picture $it", it in extras || Words.find(it) != null)
            }
        }
    }

    @Test fun everyTalkTurnAcceptsItsOwnAnswer() {
        Talks.all.flatMap { it.levels.flatten() }.forEach { turn ->
            turn.targets.forEach {
                assertEquals(it, Verdict.FULL, SpeechJudge.judge(listOf(it), turn.targets, turn.keys))
            }
        }
    }
}
