package com.example.learningenglishapp

import com.example.learningenglishapp.content.Lines
import android.content.res.Configuration
import android.graphics.Color
import android.view.View
import android.widget.ScrollView
import com.example.learningenglishapp.content.Stories
import com.example.learningenglishapp.ui.*

/** The stickers she has earned. */
class PickActivity : BaseActivity() {
    private var greeted = false

    override val countsAsLearning = false

    override fun onResume() {
        super.onResume()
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
        val cards = stickerCards()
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
            label("My Stickers", 48).size(0, WRAP, 1f),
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
        const val GREETING = "greeting"
    }
}
