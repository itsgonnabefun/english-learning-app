package com.example.learningenglishapp

import com.example.learningenglishapp.content.Chats
import com.example.learningenglishapp.content.Lines
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.view.View
import android.widget.ScrollView
import com.example.learningenglishapp.content.Stories
import com.example.learningenglishapp.content.Talks
import com.example.learningenglishapp.content.Topic
import com.example.learningenglishapp.ui.*

/** Choose a story or a conversation, or admire the stickers. */
class PickActivity : BaseActivity() {
    private val mode get() = intent.getStringExtra(MODE) ?: "story"
    private var greeted = false

    override val countsAsLearning = false

    override fun onResume() {
        super.onResume()
        // After a long session, go home where the resting screen is.
        if (mode != "stickers" && (progress.timeIsUp || app.sessionOver)) return finish()
        build()
        if (!greeted) {
            greeted = true
            voice.say(intent.getStringExtra(GREETING).orEmpty())
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        build()
    }

    private fun build() {
        val (title, cards) = when (mode) {
            "talk" -> "Let's Talk" to Talks.all.map(::topicCard)
            "chat" -> "Chat with Mimi" to chatCards()
            "stickers" -> "My Stickers" to stickerCards()
            else -> "Stories" to storyCards()
        }
        val grid = column()
        val columns = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 3 else 2
        cards.chunked(columns).forEach { group ->
            val line = row()
            group.forEach { line.addView(it.size(0, u(330), 1f, u(12))) }
            repeat(columns - group.size) { line.addView(View(this).size(0, 1, 1f, u(12))) }
            grid.addView(line.size(MATCH, WRAP))
        }
        val bar = row(
            roundButton(R.drawable.img_house, "Home", size = 80) { finish() },
            label(title, 48).size(0, WRAP, 1f),
            View(this).size(u(100), 1),
        )
        val scroll = ScrollView(this).apply {
            clipToPadding = false
            addView(grid)
        }
        show(
            column(bar.size(MATCH, WRAP), scroll.size(MATCH, 0, 1f)).apply {
                setPadding(u(12), u(8), u(12), 0)
            }
        )
    }

    private fun storyCards(): List<View> {
        val finished = progress.finishedStories()
        return Stories.all.map { story ->
            column(
                picture(story.cover, story.title).size(MATCH, 0, 1f),
                label(story.title, 30).size(MATCH, WRAP),
                label(if (story.id in finished) "⭐" else " ", 30).size(MATCH, WRAP),
            ).apply {
                setPadding(u(18), u(18), u(18), u(10))
                tappable(Color.parseColor(story.color), 36) {
                    sounds.pop()
                    startActivity(Intent(context, LessonActivity::class.java).putExtra(LessonActivity.STORY, story.id))
                }
            }
        }
    }

    /** Each topic shows its levels; later ones unlock as she talks more. */
    private fun topicCard(topic: Topic): View {
        val unlocked = progress.talkLevel(topic.id).coerceAtMost(topic.levels.lastIndex)
        val levels = row()
        topic.levels.indices.forEach { level ->
            val open = level <= unlocked
            val button = if (open) {
                symbolButton("${level + 1}", "Level ${level + 1}", Palette.purple, 72) { talk(topic, level) }
            } else {
                roundButton(R.drawable.img_lock, "Level ${level + 1} is locked", size = 72) {
                    voice.stop()
                    voice.say(Lines.LOCKED)
                }.apply { alpha = 0.6f }
            }
            levels.addView(button)
        }
        return column(
            picture(topic.icon, topic.title).size(MATCH, 0, 1f),
            label(topic.title, 32).size(MATCH, WRAP),
            levels.size(MATCH, WRAP),
        ).apply {
            setPadding(u(12), u(18), u(12), u(8))
            tappable(Color.parseColor(topic.color), 36) { talk(topic, unlocked) }
        }
    }

    private fun talk(topic: Topic, level: Int) {
        sounds.pop()
        startActivity(
            Intent(this, TalkActivity::class.java)
                .putExtra(TalkActivity.TOPIC, topic.id)
                .putExtra(TalkActivity.LEVEL, level)
        )
    }

    private fun chatCards(): List<View> = Chats.all.map { chat ->
        column(
            picture(chat.icon, chat.title).size(MATCH, 0, 1f),
            label(chat.title, 32).size(MATCH, WRAP),
        ).apply {
            setPadding(u(18), u(18), u(18), u(10))
            tappable(Color.parseColor(chat.color), 36) {
                sounds.pop()
                startActivity(Intent(context, ChatActivity::class.java).putExtra(ChatActivity.CHAT, chat.id))
            }
        }
    }

    private fun stickerCards(): List<View> {
        val finished = progress.finishedStories()
        return Stories.all.map { story ->
            val earned = story.id in finished
            val image = picture(if (earned) story.sticker else R.drawable.img_lock, story.title)
            if (!earned) image.alpha = 0.4f
            frame(image, padding = 40).apply {
                tappable(if (earned) Color.parseColor(story.color) else Color.WHITE, 36) {
                    voice.stop()
                    if (earned) {
                        image.bounce()
                        celebrate()
                        voice.say(story.title)
                    } else {
                        voice.say(Lines.readFor(story.title))
                    }
                }
            }
        }
    }

    companion object {
        const val MODE = "mode"
        const val GREETING = "greeting"
    }
}
