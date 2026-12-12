package com.example.learningenglishapp

import com.example.learningenglishapp.content.Lines
import android.graphics.Color
import com.example.learningenglishapp.content.Stories
import com.example.learningenglishapp.content.Turn
import com.example.learningenglishapp.content.Word
import com.example.learningenglishapp.content.Words
import com.example.learningenglishapp.steps.*

/**
 * A 10–15 minute vocabulary session:
 * review → story → listen and tap → match → spell → say → sticker.
 */
class LessonActivity : StepsActivity() {

    override fun buildSteps(): List<Step> {
        val story = Stories.byId(intent.getStringExtra(STORY)!!)
        val words = story.words.map { Words[it] }
        val review = progress.dueWords(6).filter { it !in story.words }.mapNotNull(Words::find).take(3)

        // A shorter choice of time means a shorter lesson.
        val minutes = app.sessionMinutes ?: 15

        return buildList {
            if (review.isNotEmpty()) {
                add(TapPictureStep(this@LessonActivity, review, Lines.REMEMBER))
            }
            add(IntroStep(this@LessonActivity, story.cover, Lines.STORY_PLACE, story.title, Color.parseColor(story.color)))
            add(StoryStep(this@LessonActivity, story))
            add(TapPictureStep(this@LessonActivity, words, Lines.LISTEN_AND_TAP))
            if (minutes > 5) add(DragMatchStep(this@LessonActivity, words.shuffled().take(3)))
            if (minutes > 10) add(BuildWordStep(this@LessonActivity, story.spell.map { Words[it] }))
            words.shuffled().take(if (minutes > 10) 3 else 2).forEach { add(sayIt(it, story.color)) }
            add(RewardStep(this@LessonActivity, story.sticker) {
                progress.finishStory(story.id)
                progress.journeySteps++
            })
        }
    }

    private fun sayIt(word: Word, color: String): Step {
        val turn = Turn(
            ask = "What's this?",
            askZh = "這是什麼？",
            image = word.image,
            targets = listOf(word.phrase.trimEnd('.')),
            keys = listOf(word.en),
            praise = word.phrase,
            example = word.phrase,
            exampleZh = word.phraseZh,
        )
        return SpeakStep(this, turn, listener, Color.parseColor(color)) { said ->
            if (said) progress.recordWord(word.id, true)
        }
    }

    companion object {
        const val STORY = "story"
    }
}
