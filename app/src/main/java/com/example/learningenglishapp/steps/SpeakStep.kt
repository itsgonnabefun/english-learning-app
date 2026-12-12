package com.example.learningenglishapp.steps

import android.graphics.Color
import android.view.View
import com.example.learningenglishapp.R
import com.example.learningenglishapp.content.Lines
import com.example.learningenglishapp.content.Turn
import com.example.learningenglishapp.learn.SpeechJudge
import com.example.learningenglishapp.learn.Verdict
import com.example.learningenglishapp.speech.Listener
import com.example.learningenglishapp.ui.*

/**
 * One speaking turn. The big words are exactly what she should say. Once she
 * gets it right, the teacher explains the vocabulary in Mandarin, and for a
 * new word also uses it in a sentence.
 * She is never told she is wrong, and never gets stuck: after two tries we move on.
 *
 * @param onResult true if she managed to say it
 */
class SpeakStep(
    screen: BaseActivity,
    private val turn: Turn,
    listener: Listener,
    override val background: Int,
    private val onResult: (Boolean) -> Unit,
) : ListeningStep(screen, listener) {
    private var misses = 0
    private var shapedSentence = false
    private var explaining = false

    /** What to say: the word or short sentence; for a question, an example answer. */
    private val prompt = if (turn.sayFirst) turn.targets.first() else turn.example

    private val question = screen.label(turn.ask, 30)
    private val cue = screen.label(if (turn.sayFirst) "Say:" else "You can say:", 26, Color.parseColor("#7A729C"))
    private val words = screen.label(prompt, 56, Palette.purple)
    private val wordsZh = screen.label(turn.sayZh, 28)
    private val meaningLines = List(4) { screen.label("", 28) }
    private val meaning = screen.column().apply {
        meaningLines.forEach { addView(it.size(MATCH, WRAP)) }
        background = screen.shape(Color.WHITE, 24)
        setPadding(screen.u(20), screen.u(10), screen.u(20), screen.u(10))
        visibility = View.GONE
    }
    private val image = screen.picture(turn.image).apply { setOnClickListener { replay() } }

    override val view: View = screen.column(
        question.size(MATCH, WRAP),
        screen.frame(image, padding = 16).size(MATCH, 0, 1f, screen.u(8)),
        cue.size(MATCH, WRAP),
        words.size(MATCH, WRAP),
        wordsZh.size(MATCH, WRAP),
        meaning.size(MATCH, WRAP, margin = screen.u(4)),
        status.size(MATCH, WRAP),
        screen.row(
            screen.roundButton(R.drawable.img_speaker, "Hear it again") { replay() },
            mic.size(screen.u(160), screen.u(160)),
            iSaidIt,
            screen.symbolButton("中", "中文幫助", Color.parseColor("#FFB020")) { explain() }.apply {
                visibility = if (screen.progress.chineseHelp) View.VISIBLE else View.GONE
            },
            screen.arrowButton(back = false, "Next", Palette.purple) {
                stop()
                done()
            },
        ),
    ).apply { setPadding(screen.u(16), 0, screen.u(16), screen.u(12)) }

    private val model get() = turn.targets.first()

    override fun start() {
        if (explaining) return teachWord()
        if (finished) return done()
        misses = 0
        shapedSentence = false
        iSaidIt.visibility = View.GONE
        status.text = ""
        image.bounce()
        // Imitation turns: ask, help in Mandarin, then model. Questions: let her try first.
        if (turn.sayFirst) {
            screen.sayAlong(question, turn.ask, keywords = listOf(model))
            if (screen.progress.chineseHelp) screen.voice.sayChinese(turn.askZh)
            screen.sayAlong(words, model) { listen() }
        } else {
            screen.sayAlong(question, turn.ask) { listen() }
        }
    }

    private fun replay() {
        stop()
        if (explaining) return teachWord()
        if (finished) return
        screen.sayAlong(words, if (turn.sayFirst) model else turn.example) { listen() }
    }

    private fun explain() {
        stop()
        if (explaining) return teachWord()
        if (finished) return
        screen.voice.sayChinese(turn.askZh)
        // Highlight along only if the screen shows the sentence being read.
        if (turn.sayZh == turn.exampleZh) {
            screen.sayAlong(wordsZh, turn.exampleZh, chinese = true) { listen() }
        } else {
            screen.voice.sayChinese(turn.exampleZh, onDone = { listen() })
        }
    }

    override fun isEnough(guesses: List<String>) =
        !turn.anyAnswer && SpeechJudge.judge(guesses, turn.targets, turn.keys) == Verdict.FULL

    override fun onHeard(guesses: List<String>) {
        when (SpeechJudge.judge(guesses, turn.targets, turn.keys, turn.anyAnswer)) {
            Verdict.FULL -> succeed(turn.praise)
            Verdict.KEY -> if (!shapedSentence && turn.keys.none { it.equals(model, true) }) {
                // She has the idea: now help her say the whole sentence.
                shapedSentence = true
                screen.sounds.ding()
                status.text = "Great! Now the whole sentence."
                screen.voice.say(Lines.WHOLE_SENTENCE)
                screen.sayAlong(words, turn.example) { listen() }
            } else {
                succeed(Lines.GOOD_TALKING, model)
            }
            Verdict.MISS -> if (shapedSentence) succeed(Lines.GOOD_TALKING) else encourage()
        }
    }

    /** Short, so she can try again straight away: show and say just the words. */
    private fun encourage() {
        misses++
        screen.sounds.soft()
        words.bounce()
        if (misses == 1) {
            status.text = "Try again! Say the purple words."
            screen.voice.say(Lines.TRY_SAYING)
            screen.sayAlong(words, if (turn.sayFirst) model else turn.example) { listen() }
        } else {
            screen.progress.recordSpeaking(false)
            finish(success = false, Lines.NICE_TRY)
        }
    }

    private fun succeed(vararg praise: String) {
        screen.celebrate()
        screen.progress.stars += 1
        screen.progress.recordSpeaking(true)
        finish(success = true, *praise)
    }

    override fun selfReport() {
        stop()
        screen.celebrate()
        finish(success = true, Lines.GOOD_TALKING)
    }

    private fun finish(success: Boolean, vararg praise: String) {
        finished = true
        onResult(success)
        status.text = ""
        iSaidIt.visibility = View.GONE
        val teach = success && (turn.usage != null || screen.progress.chineseHelp && turn.explainZh != null)
        praise.forEachIndexed { i, line ->
            val after: (() -> Unit)? = if (i < praise.lastIndex) null else ({
                if (teach) teachWord() else later(600) { done() }
            })
            val label = if (line == model) words else question
            screen.sayAlong(label, line, keywords = if (label == question) listOf(model) else emptyList(), onDone = after)
        }
    }

    /**
     * The vocabulary in Mandarin first, while she still remembers saying it.
     * A new word then gets its sentence, its meaning and when people use it.
     */
    private fun teachWord() {
        val usage = turn.usage
        val chinese = screen.progress.chineseHelp
        val explanation = turn.explainZh.takeIf { chinese }
        if (usage == null && explanation == null) return done()
        explaining = true
        val keywords = listOf(model)
        val (meaningZh, meaningEn, dailyEn, dailyZh) = meaningLines
        question.text = if (usage?.health == true) "Great! Why is it good for you?" else "Great! Here is what it means."
        cue.text = model
        words.text = withKeywords(turn.example, keywords)
        words.bounce()
        wordsZh.text = turn.exampleZh
        meaning.visibility = View.VISIBLE
        meaningZh.text = explanation.orEmpty()
        meaningEn.text = withKeywords(usage?.meaning.orEmpty(), keywords)
        dailyEn.text = withKeywords(usage?.daily.orEmpty(), keywords)
        dailyZh.text = usage?.dailyZh.orEmpty()
        meaningLines.forEach { it.visibility = if (it.text.isEmpty()) View.GONE else View.VISIBLE }

        val next = { later(2000) { done() } }
        if (explanation != null) {
            screen.sayAlong(meaningZh, explanation, chinese = true, onDone = if (usage == null) next else null)
        }
        if (usage == null) return
        screen.sayAlong(words, turn.example, keywords = keywords)
        if (chinese) screen.sayAlong(wordsZh, turn.exampleZh, chinese = true)
        screen.sayAlong(meaningEn, usage.meaning, keywords = keywords)
        screen.sayAlong(dailyEn, usage.daily, keywords = keywords) {
            if (chinese) screen.sayAlong(dailyZh, usage.dailyZh, chinese = true) { next() } else next()
        }
    }
}
