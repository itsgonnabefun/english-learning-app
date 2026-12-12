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
        var spoken = 0

        return buildList {
            add(IntroStep(this@TalkActivity, R.drawable.img_bunny, Lines.TALK_PLACE, Lines.CHAT_HELLO, color))
            turns.forEach { turn ->
                add(SpeakStep(this@TalkActivity, turn, listener, color) { said ->
                    if (said) spoken++
                    // Managing half of them opens the next level.
                    if (spoken >= (turns.size + 1) / 2 && level < topic.levels.lastIndex) {
                        progress.unlockTalkLevel(topic.id, level + 1)
                    }
                })
            }
            add(RewardStep(this@TalkActivity, topic.icon) { progress.journeySteps++ })
        }
    }

    companion object {
        const val TOPIC = "topic"
        const val LEVEL = "level"
    }
}
