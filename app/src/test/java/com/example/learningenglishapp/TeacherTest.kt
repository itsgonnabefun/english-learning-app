package com.example.learningenglishapp

import com.example.learningenglishapp.learn.Privacy
import com.example.learningenglishapp.learn.Streak
import com.example.learningenglishapp.teacher.*
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.Executor

private fun Teacher.begin(): TeacherTurn {
    lateinit var turn: TeacherTurn
    start { turn = it }
    return turn
}

private fun Teacher.say(vararg heard: String): TeacherTurn {
    lateinit var turn: TeacherTurn
    hear(heard.toList()) { turn = it }
    return turn
}

private val now = Executor { it.run() }

class TeacherContentTest {
    @Test fun twentyTopicsEachWithThreeLevels() {
        assertEquals(20, Topics.all.size)
        assertEquals(20, Topics.all.map { it.id }.toSet().size)
        Topics.all.forEach { topic ->
            assertEquals(topic.id, 3, topic.levels.size)
            topic.levels.forEach { assertTrue(topic.id, it.isNotEmpty()) }
        }
    }

    @Test fun everyWrittenLineMayBeSpoken() {
        Topics.all.flatMap { it.levels.flatten() }.forEach {
            assertNotNull(it.ask, SafeText.check(it.ask))
            assertNotNull(it.zh, SafeText.check(it.zh))
            val model = Coach.sentence(it.frame, it.expected?.first() ?: "cat")
            assertNotNull(model, SafeText.check(model))
            assertTrue("one question at a time: ${it.ask}", it.ask.count { c -> c == '?' } <= 1)
        }
    }

    @Test fun unsafeLinesAreNeverSpoken() {
        listOf("What is your address?", "Tell me your password.", "Go to www.example.com", "这个是什么", "", "You are stupid")
            .forEach { assertNull(it, SafeText.check(it)) }
        assertNotNull(SafeText.check("Is your diet healthy?"))
    }
}

class TeacherRulesTest {
    private fun teacher(id: String = "pets", level: Level = Level.TWO) = OfflineTeacher(Topics.byId(id), level)

    @Test fun aShortAnswerGrowsIntoASentence() {
        val teacher = teacher()
        teacher.begin()
        assertTrue(teacher.say("a dog").say.text.contains("Can you say: I would like a dog."))
        val next = teacher.say("I would like a dog")
        assertTrue(next.say.text, next.say.text.startsWith("Amazing!"))
        assertEquals(1, next.step)
    }

    @Test fun aWrongAnswerGetsAnotherTryBeforeTheAnswer() {
        val teacher = teacher("animals", Level.ONE)
        teacher.begin()
        val first = teacher.say("dog").say.text
        assertFalse(first, "cow" in first.lowercase())
        assertTrue(teacher.say("dog").say.text.contains("It's cow."))
    }

    @Test fun notKnowingGetsChineseHelpBeforeAnExample() {
        val teacher = teacher()
        teacher.begin()
        val first = teacher.say("I don't know")
        assertTrue(first.explain)
        assertFalse(first.say.text.contains("You can say"))
        assertTrue(teacher.say("I don't know").say.text.contains("You can say"))
    }

    @Test fun nonsenseIsNotPraised() {
        val teacher = teacher("animals")
        teacher.begin()
        val first = teacher.say("she want share the", "washer do")
        assertTrue(first.say.text, first.say.text.startsWith("Hmm, I didn't understand."))
        assertNotNull(first.zhFirst)
        assertEquals(0, first.step)
        assertTrue(teacher.say("woe shall knee").say.text.contains("You can say: My favorite animal is the panda."))
        assertEquals(0, teacher.stats.answers)
    }

    @Test fun rightAnswersInOtherWordsAreAccepted() {
        listOf("hobbies" to "I like swimming", "hobbies" to "watching TV", "food" to "I like cherries").forEach { (id, said) ->
            val topic = Topics.byId(id)
            val question = topic.questions(Level.TWO).first()
            val fits = topic.questions(Level.TWO).any { Sense.makesSense(listOf(said), it, topic) }
            assertTrue("$said: ${question.ask}", fits)
        }
        val hobbies = Topics.byId("hobbies")
        assertTrue(Sense.makesSense(listOf("I like dancing"), hobbies.questions(Level.ONE).first(), hobbies))
    }

    @Test fun afterHelpACorrectAnswerIsNeverTurnedDown() {
        // Quiet first, then right.
        var teacher = teacher("pets")
        teacher.begin()
        teacher.say()
        assertFalse(teacher.say("a rabbit").say.text.contains("didn't understand"))
        // Unclear, then right.
        teacher = teacher("pets")
        teacher.begin()
        teacher.say("woe shall knee")
        assertFalse(teacher.say("I want a turtle").say.text.contains("didn't understand"))
        // Given a sentence to copy, but answers in her own words.
        teacher = teacher("pets")
        teacher.begin()
        teacher.say("woe shall knee")
        teacher.say("woe shall knee")
        val next = teacher.say("a dog")
        assertEquals(next.say.text, 1, next.step)
    }

    @Test fun theSecondTimeIsExplainedInBothLanguages() {
        listOf(emptyArray<String>(), arrayOf("woe shall knee")).forEach { first ->
            val teacher = teacher("animals")
            teacher.begin()
            val turn = teacher.say(*first)
            assertTrue(turn.say.text, turn.say.text.contains("What is your favorite animal?"))
            assertTrue(turn.say.text.contains("You can start with: My favorite animal is the"))
            assertTrue(turn.explain && turn.zh != null && turn.zhFirst != null)
        }
    }

    @Test fun speechWithNoWordsAsksForEnglish() {
        val teacher = teacher()
        teacher.begin()
        assertTrue(teacher.say("").say.text.startsWith("Hmm, I didn't understand."))
    }

    @Test fun realAnswersStillCount() {
        Topics.all.forEach { topic ->
            topic.levels.flatten().forEach {
                assertTrue(it.ask, it.example.isNotBlank())
                assertTrue("${it.ask} -> ${it.example}", Sense.makesSense(listOf(it.example), it, topic))
                val whole = Coach.sentence(it.frame, it.example)
                assertTrue(whole, Sense.makesSense(listOf(whole), it, topic))
            }
        }
    }

    @Test fun silenceNeverLeavesHerStuck() {
        val teacher = teacher()
        var turn = teacher.begin()
        repeat(12) { turn = teacher.say() }
        assertTrue(turn.done)
    }

    @Test fun privateDetailsAreNotTakenAsAnswers() {
        val teacher = teacher("me")
        teacher.begin()
        assertTrue(teacher.say("my address is 5 Green Road").say.text.startsWith("Let's keep that private."))
        assertEquals(0, teacher.stats.answers)
    }

    @Test fun mistakesAreRecognised() {
        assertEquals("He goes to school.", Coach.grammarFix("he go to school"))
        assertEquals("I went to the park.", Coach.grammarFix("I goed to the park"))
        assertNull(Coach.grammarFix("I like to go"))
        assertEquals("thank", Coach.trickyWord(listOf("fank you"), "Thank you."))
        // One guess heard it properly: the recogniser was unsure, so it is not a mistake.
        assertNull(Coach.trickyWord(listOf("fank you", "thank you"), "Thank you."))
        assertEquals("I have an apple.", Coach.sentence("I have a {a}.", "apple"))
    }

    @Test fun progressKeepsLessonWordsOnly() {
        val teacher = teacher()
        teacher.begin()
        teacher.say("a big dog called Zorro")
        assertEquals(setOf("dog", "big"), teacher.stats.vocabulary)
    }

    @Test fun streaksCountDaysInARow() {
        assertEquals(1, Streak.after(0, 0, 100))
        assertEquals(3, Streak.after(100, 2, 101))
        assertEquals(2, Streak.after(101, 2, 101))
        assertEquals(1, Streak.after(90, 9, 101))
        assertEquals(0, Streak.current(90, 9, 101))
    }
}

class OnlineTeacherTest {
    private val sent = ArrayList<JSONObject>()
    private var fail = false
    private var answer = """{"say": "Hello! Do you like cats?", "zh": "你喜歡貓嗎？", "explain": false, "done": false}"""

    private fun teacher(topic: String = "me") = OnlineTeacher(
        OnlineTeacher.Config("https://teacher.example", "code"),
        Topics.byId(topic), Level.TWO, OfflineTeacher(Topics.byId(topic), Level.TWO), now, now,
    ) { _, body ->
        sent += JSONObject(body.toString())
        check(!fail)
        JSONObject(answer)
    }

    @Test fun offUnlessAParentAgreedAndTheAddressIsEncrypted() {
        assertFalse(Privacy.mayUseOnlineTeacher(false, "https://a.example", "code"))
        assertFalse(Privacy.mayUseOnlineTeacher(true, "http://192.168.1.5:8787", "code"))
        assertFalse(Privacy.mayUseOnlineTeacher(true, "https://a.example", " "))
        assertTrue(Privacy.mayUseOnlineTeacher(true, "https://a.example", "code"))
        assertTrue(Privacy.mayUseOnlineTeacher(true, "http://127.0.0.1:8787", "code"))
    }

    @Test fun silencePrivateDetailsAndByeSendNothing() {
        val teacher = teacher()
        teacher.begin()
        sent.clear()
        teacher.say()
        teacher.say("my phone number is 0912345678")
        assertTrue(teacher.say("bye").done)
        assertEquals(0, sent.size)
    }

    @Test fun herNameIsNotSent() {
        answer = """{"say": "What's your name?", "zh": "", "explain": false, "done": false}"""
        val teacher = teacher()
        teacher.begin()
        teacher.say("Jojo")
        teacher.say("my name is Jojo")
        teacher.say("I am Jo Jo and I like cats")
        val everything = sent.joinToString { it.toString() }
        assertFalse(everything, "Jojo" in everything || "Jo Jo" in everything)
    }

    @Test fun progressSurvivesAFallback() {
        val teacher = teacher("pets")
        teacher.begin()
        fail = true
        assertTrue(teacher.say("a dog").say.text.startsWith("Let's keep going."))
        teacher.say("a cat")
        assertEquals(setOf("dog", "cat"), teacher.stats.vocabulary)
    }

    @Test fun anUnsafeReplyOrAFailureFallsBackToTheTabletTeacher() {
        val teacher = teacher()
        teacher.begin()
        answer = """{"say": "Where do you live? Tell me your address.", "zh": ""}"""
        val turn = teacher.say("cats")
        assertFalse(teacher.online)
        assertFalse(turn.say.text.contains("address"))

        fail = true
        val other = teacher()
        assertTrue(other.begin().say.text.startsWith("Hello!"))
        assertFalse(other.online)
    }
}
