package com.example.learningenglishapp

import android.graphics.Color
import android.os.Bundle
import com.example.learningenglishapp.content.Foods
import com.example.learningenglishapp.content.Learned
import com.example.learningenglishapp.content.Lines
import com.example.learningenglishapp.content.Turn
import com.example.learningenglishapp.content.Word
import com.example.learningenglishapp.steps.*
import com.example.learningenglishapp.ui.Palette

/**
 * Recap, then practice: look back at what she learned, then listen and tap,
 * match, spell and say, starting with the words she knows least.
 */
class ReviewActivity : StepsActivity() {

    override fun buildSteps(): List<Step> {
        val learned = Learned.of(progress.journeySteps, progress.finishedStories(), progress.cards().keys)
        if (learned.isEmpty) {
            return listOf(IntroStep(this, R.drawable.img_books, Lines.REVIEW_PLACE, Lines.REVIEW_EMPTY, Palette.yellow))
        }

        // Least remembered first; among equals, a different order each time.
        val weakest = learned.words.shuffled()
            .sortedWith(compareBy({ progress.card(it.id).box }, { progress.card(it.id).dueDay }))
        val long = (app.sessionMinutes ?: 15) > 5
        val said = learned.sentences.shuffled().take(if (long) 3 else 2)

        return buildList {
            add(RecapStep(this@ReviewActivity, learned))
            if (weakest.isNotEmpty()) add(TapPictureStep(this@ReviewActivity, weakest.take(4), Lines.REMEMBER))
            if (weakest.size >= 3) add(DragMatchStep(this@ReviewActivity, weakest.take(3)))
            val spell = weakest.filter { it.en.length <= 4 }.take(1)
            if (long && spell.isNotEmpty()) add(BuildWordStep(this@ReviewActivity, spell))
            weakest.take(2).forEach { add(sayWord(it)) }
            said.forEach { add(SpeakStep(this@ReviewActivity, it, listener, Color.parseColor("#E0F0FF")) { }) }
            add(RewardStep(this@ReviewActivity, R.drawable.img_books, Lines.REVIEW_DONE) { progress.stars += 3 })
        }
    }

    private fun sayWord(word: Word): Step {
        val turn = Turn(
            ask = "What's this?",
            askZh = "這是什麼？",
            image = word.image,
            targets = listOf(word.phrase.trimEnd('.')),
            keys = listOf(word.en),
            praise = word.phrase,
            example = word.phrase,
            exampleZh = word.phraseZh,
            usage = Foods.facts[word.id],
            // She tries to remember it herself before hearing it.
            sayFirst = false,
        )
        return SpeakStep(this, turn, listener, Color.parseColor("#FFF0C2")) { said -> progress.recordWord(word.id, said) }
    }
}
