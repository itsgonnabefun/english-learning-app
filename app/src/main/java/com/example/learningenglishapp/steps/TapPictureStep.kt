package com.example.learningenglishapp.steps

import com.example.learningenglishapp.content.Lines
import android.graphics.Color
import android.view.View
import com.example.learningenglishapp.R
import com.example.learningenglishapp.content.Word
import com.example.learningenglishapp.content.Words
import com.example.learningenglishapp.ui.*

/** "Where is the cat?" Listen, then tap one of three pictures. */
class TapPictureStep(screen: BaseActivity, targets: List<Word>, private val intro: String) : Step(screen) {
    private val targets = targets.shuffled()
    private var round = 0
    private var mistakes = 0
    private var answered = false
    private var introduced = false

    private val choices = screen.row()
    private val question = screen.label("", 44)

    override val background = Palette.blue

    override val view: View = screen.column(
        screen.roundButton(R.drawable.img_ear, "Hear the question again", size = 130) { ask() },
        question.size(MATCH, WRAP, margin = screen.u(12)),
        choices.size(MATCH, 0, 1f),
    ).apply { setPadding(screen.u(16), 0, screen.u(16), screen.u(40)) }

    override fun start() {
        if (round >= targets.size) return done()
        showRound()
    }

    private fun showRound() {
        val target = targets[round]
        mistakes = 0
        answered = false
        question.text = Lines.whereIs(target.en)
        choices.removeAllViews()
        val others = Words.all.filter { it.id != target.id }.shuffled().take(2)
        (others + target).shuffled().forEach { word ->
            val card = screen.frame(screen.picture(word.image, word.en))
            card.tappable(Color.WHITE) { pick(card, word) }
            card.tag = word.id
            choices.addView(card.size(0, screen.u(250), 1f, screen.u(10)))
            card.bounce()
        }
        if (!introduced) {
            introduced = true
            screen.voice.say(intro)
        }
        ask()
    }

    private fun ask() {
        val word = targets[round.coerceAtMost(targets.lastIndex)].en
        screen.sayAlong(question, Lines.whereIs(word), keywords = listOf(word))
    }

    private fun pick(card: View, word: Word) {
        if (answered || round >= targets.size) return
        val target = targets[round]
        screen.voice.stop()
        if (word.id == target.id) {
            answered = true
            card.background = screen.shape(Color.parseColor("#B8EFC4"))
            card.bounce()
            screen.celebrate()
            screen.progress.recordWord(target.id, mistakes == 0)
            screen.progress.stars += 1
            round++
            screen.voice.say(Lines.YES)
            screen.sayAlong(question, target.phrase, keywords = listOf(target.en)) {
                later(500) { if (round >= targets.size) done() else showRound() }
            }
        } else {
            mistakes++
            card.wiggle()
            card.alpha = 0.45f
            screen.sounds.soft()
            screen.sayAlong(question, Lines.findIt(word.en, target.en), keywords = listOf(word.en, target.en))
            if (screen.progress.chineseHelp) screen.voice.sayChinese(Lines.findItZh(target.zh))
            if (mistakes >= 2) {
                for (i in 0 until choices.childCount) {
                    val child = choices.getChildAt(i)
                    if (child.tag == target.id) child.pulse().repeatCount = 5
                }
            }
        }
    }
}
