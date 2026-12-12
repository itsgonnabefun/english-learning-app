package com.example.learningenglishapp

import com.example.learningenglishapp.content.Lines
import android.content.res.Configuration
import android.graphics.Color
import android.view.View
import android.widget.ScrollView
import com.example.learningenglishapp.content.Stickers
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
        val earned = progress.stickers
        val grid = column()
        (1..Stickers.places(earned)).chunked(Stickers.PER_ROW).forEach { group ->
            val line = row()
            group.forEach { line.addView(place(it, earned).size(0, u(112), 1f, u(6))) }
            grid.addView(line.size(MATCH, WRAP))
        }
        val toGo = Stickers.PER_ROW - earned % Stickers.PER_ROW
        val bar = row(
            roundButton(R.drawable.img_house, "Home", size = 80) { finish() },
            label("My Stickers", 44).size(0, WRAP, 1f),
            View(this).size(u(100), 1),
        )
        val scroll = ScrollView(this).apply { addView(grid) }
        show(
            column(
                bar.size(MATCH, WRAP),
                label("$toGo more for a trophy!", 28, Palette.purple).size(MATCH, WRAP, margin = u(8)),
                scroll.size(MATCH, 0, 1f),
            ).apply { setPadding(u(12), u(8), u(12), u(8)) }
        )
    }

    /** Sticker [number]: hers if she has earned it, otherwise a place waiting for it. */
    private fun place(number: Int, earned: Int): View {
        val mine = number <= earned
        val trophy = Stickers.isTrophy(number)
        // A waiting trophy shows faintly, so she can see what she is heading for.
        val image = picture(
            if (mine || trophy) Stickers.icon(number) else R.drawable.img_lock,
            if (trophy) "Trophy $number" else "Sticker $number",
        )
        if (!mine) image.alpha = if (trophy) 0.25f else 0.2f
        return frame(image, padding = 12).apply {
            val color = if (mine && trophy) Color.parseColor("#FFE08A") else Color.WHITE
            tappable(color, 24) {
                voice.stop()
                when {
                    !mine -> voice.say(Lines.LOCKED_STICKER)
                    trophy -> {
                        celebrateTrophy(image)
                        voice.say(Lines.TROPHY)
                    }
                    else -> {
                        image.bounce()
                        celebrate()
                    }
                }
            }
        }
    }

    companion object {
        const val GREETING = "greeting"
    }
}
