package com.example.learningenglishapp.teacher

import com.example.learningenglishapp.learn.SpeechJudge
import com.example.learningenglishapp.learn.Verdict

/**
 * The teacher that works without any network. It follows the questions written
 * for the topic, but what it says back depends on what she answered: it grows
 * short answers into sentences, gently fixes mistakes and never leaves her stuck.
 */
class OfflineTeacher(
    private val topic: Topic,
    level: Level,
    override val stats: LessonStats = LessonStats(),
) : Teacher {

    private val questions = topic.questions(level)
    private var index = 0
    private val question get() = questions[index]

    /** The sentence she is trying to copy, or null while she is answering a question. */
    private var repeating: String? = null
    private var tries = 0
    private var silences = 0
    private var stuck = 0
    private var wrong = 0
    private var praised = 0
    private var corrected = false
    private var unclear = 0
    private var quietBefore = false
    private var finished = false

    override fun start(reply: (TeacherTurn) -> Unit) =
        reply(turn("Hello! Let's talk about ${topic.title.lowercase()}. ${question.ask}"))

    /** Takes over a lesson that has already begun. */
    fun resume(reply: (TeacherTurn) -> Unit) = reply(turn("Let's keep going. ${question.ask}"))

    override fun hear(heard: List<String>, reply: (TeacherTurn) -> Unit) = reply(next(heard))

    override fun skip(reply: (TeacherTurn) -> Unit) = reply(if (finished) summary() else moveOn("Good try!"))

    private fun next(heard: List<String>): TeacherTurn {
        if (finished) return summary()
        if (heard.isEmpty()) return silence()
        silences = 0
        if (PersonalInfo.isPrivate(heard)) return turn("Let's keep that private. ${question.ask}")
        if (Coach.wantsToStop(heard)) return summary()
        if (Coach.wantsHelp(heard)) return help()
        if (Coach.wantsAgain(heard)) return turn(repeating?.let { "Listen: $it" } ?: question.ask)
        val target = repeating
        if (target != null) return echo(heard, target)
        // Has this question already needed a second go?
        val again = unclear > 0 || wrong > 0 || stuck > 0 || quietBefore
        return if (Sense.makesSense(heard, question, topic, again)) answer(heard) else notUnderstood()
    }

    /** What to begin with, without giving the answer away. */
    private fun starter(): String {
        val begin = question.frame.substringBefore("{a}").trim()
        return if (question.expected == null && begin.contains(' ')) "You can start with: $begin, and then your answer."
        else "One word is okay."
    }

    /** The second time round: more help, in English and then in Mandarin. */
    private fun elaborate(say: String, zhFirst: String) =
        turn(say, explain = true).copy(zhFirst = SafeText.check(zhFirst))

    /** Never praise what made no sense: ask for English, then give her the words. */
    private fun notUnderstood(): TeacherTurn {
        if (++unclear == 1) {
            return inEnglish("Hmm, I didn't understand. Let's try in English. ${question.ask} ${starter()}", question.zh)
        }
        val example = example()
        repeating = example
        tries = 0
        return inEnglish("That's okay! You can say: $example Can you try?", question.zh)
    }

    private fun inEnglish(say: String, zh: String?) =
        turn(say, explain = true).copy(zhFirst = SafeText.check(IN_ENGLISH_ZH), zh = zh?.let(SafeText::check))

    private fun silence(): TeacherTurn = when (++silences) {
        1 -> {
            quietBefore = true
            elaborate(
                repeating?.let { "Take your time. Listen again, then say it with me. $it" }
                    ?: "Take your time. I will ask again. ${question.ask} ${starter()}",
                QUIET_ZH,
            )
        }
        2 -> turn("That's okay. Listen again. ${repeating ?: question.ask}", explain = true)
        else -> moveOn(repeating?.let { "We can practice that later." } ?: "That's okay.")
    }

    private fun help(): TeacherTurn = if (++stuck == 1) {
        // Explain the question first; the answer waits for a second try.
        turn("That's okay! Listen. ${question.ask}", explain = true)
    } else {
        val example = example()
        repeating = example
        turn("You can say: $example Can you try?", explain = true)
    }

    /** A sentence to offer when she has no idea of her own. */
    private fun example() = Coach.sentence(question.frame, question.example)

    private fun answer(heard: List<String>): TeacherTurn {
        val best = heard.first()
        val words = SpeechJudge.tokens(best)
        stats.answered(words, topic)

        val expected = question.expected
        if (expected != null) {
            val right = expected.firstOrNull { SpeechJudge.judge(heard, listOf(it), emptyList()) == Verdict.FULL }
            if (right == null) {
                if (++wrong == 1) return elaborate("Good try! Listen again. ${question.ask} ${starter()}", TRY_AGAIN_ZH)
                val model = Coach.sentence(question.frame, expected.first())
                repeating = model
                return turn("Good try! It's ${expected.first()}. Can you say: $model")
            }
            return if (words.size < 3) model(right, "Yes!") else moveOn("Yes, that's right!")
        }

        val fix = if (corrected) null else Coach.grammarFix(best)
        if (fix != null) {
            corrected = true
            repeating = fix
            return turn("Good sentence! We say: $fix Can you try?")
        }
        return if (words.size < 3) model(best, praise()) else moveOn(praise())
    }

    private fun model(answer: String, praise: String): TeacherTurn {
        val sentence = Coach.sentence(question.frame, answer)
        repeating = sentence
        tries = 0
        return turn("$praise Can you say: $sentence")
    }

    private fun echo(heard: List<String>, target: String): TeacherTurn {
        val slip = Coach.trickyWord(heard, target)
        if (slip != null && tries == 0) {
            tries++
            stats.trickyWords += slip
            return turn("Good try! Let's say it together: $slip. $target")
        }
        // Most of the sentence is enough: communicating matters more than every word.
        val wanted = SpeechJudge.tokens(target)
        val close = heard.any { guess ->
            val said = SpeechJudge.tokens(guess)
            wanted.count { word -> said.any { SpeechJudge.similar(it, word) } } * 3 >= wanted.size * 2
        }
        if (close) {
            stats.structures += question.frame
            stats.answered(SpeechJudge.tokens(heard.first()), topic)
            return moveOn("Amazing! You did it!")
        }
        // Her own answer is as good as the one she was asked to copy.
        if (answersIt(heard)) {
            stats.answered(SpeechJudge.tokens(heard.first()), topic)
            return moveOn(praise())
        }
        if (++tries == 1) {
            // Nothing that answers the question: probably not English, or not heard well.
            return elaborate("Good try! Listen again, then say it with me. $target", REPEAT_ZH)
        }
        return moveOn("Nice try!")
    }

    /** A right answer in her own words, while she was copying a sentence. */
    private fun answersIt(heard: List<String>): Boolean {
        val expected = question.expected ?: return Sense.makesSense(heard, question, topic, again = true)
        return expected.any { SpeechJudge.judge(heard, listOf(it), emptyList()) == Verdict.FULL }
    }

    private fun moveOn(praise: String): TeacherTurn {
        repeating = null
        unclear = 0
        quietBefore = false
        tries = 0
        stuck = 0
        wrong = 0
        silences = 0
        if (++index >= questions.size) {
            index = questions.lastIndex
            return summary(praise)
        }
        return turn("$praise ${question.ask}")
    }

    private fun summary(praise: String = "Well done!"): TeacherTurn {
        finished = true
        val words = stats.vocabulary.take(3).joinToString(", ")
        val learned = if (words.isEmpty()) "You were brave and you tried." else "You said $words."
        return TeacherTurn(
            SafeText.orPraise("$praise Great talking today! $learned See you next time!"),
            SafeText.check(GOODBYE_ZH),
            done = true,
            step = questions.size,
            of = questions.size,
        )
    }

    private fun praise(): String = PRAISE[praised++ % PRAISE.size]

    private fun turn(say: String, explain: Boolean = false) =
        TeacherTurn(SafeText.orPraise(say), SafeText.check(question.zh), explain, step = index, of = questions.size)

    companion object {
        const val QUIET_ZH = "沒關係，慢慢想。我再問一次喔。"
        const val TRY_AGAIN_ZH = "很棒喔！我們再想想看。"
        const val REPEAT_ZH = "再聽一次，跟我一起說喔。"
        const val IN_ENGLISH_ZH = "要用英文說喔！試試看。"
        const val GOODBYE_ZH = "今天說得很棒！下次再一起聊天。"

        private val PRAISE = listOf("Great!", "Wonderful!", "I like that!", "Super!", "Nice talking!")
    }
}
