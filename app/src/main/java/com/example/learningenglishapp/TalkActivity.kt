package com.example.learningenglishapp

import com.example.learningenglishapp.content.Lines
import android.graphics.Color
import com.example.learningenglishapp.content.Talks
import com.example.learningenglishapp.steps.*

/** A short conversation with Mimi about one topic. */
class TalkActivity : StepsActivity() {

    override fun buildSteps(): List<Step> {
        val topic = Talks.byId(intent.getStringExtra(TOPIC)!!)
        val level = intent.getIntExtra(LEVEL, 0)
        val turns = topic.levels[level]
        val color = Color.parseColor(topic.color)

        return buildList {
            add(IntroStep(this@TalkActivity, R.drawable.img_bunny, Lines.TALK_PLACE, Lines.CHAT_HELLO, color))
            turns.forEach { turn ->
                add(SpeakStep(this@TalkActivity, turn, listener, color) { })
            }
            add(RewardStep(this@TalkActivity, topic.icon) { progress.journeySteps++ })
        }
    }

    companion object {
        const val TOPIC = "topic"
        const val LEVEL = "level"
    }
}
