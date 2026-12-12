package com.example.learningenglishapp

import com.example.learningenglishapp.content.Chats
import com.example.learningenglishapp.content.Lines
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.view.View
import android.widget.ScrollView
import com.example.learningenglishapp.content.Stories
import com.example.learningenglishapp.ui.*

/** Extras beside the journey: choose a chat, or admire the stickers. */
class PickActivity : BaseActivity() {
    private val mode get() = intent.getStringExtra(MODE) ?: "stickers"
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
            "chat" -> "Chat with Mimi" to chatCards()
            else -> "My Stickers" to stickerCards()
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
