package com.example.learningenglishapp.steps

import android.content.res.Configuration
import android.graphics.Color
import android.view.View
import android.widget.ScrollView
import com.example.learningenglishapp.content.Learned
import com.example.learningenglishapp.content.Lines
import com.example.learningenglishapp.ui.*

/** Everything she has learned, to tap and hear again before practising. */
class RecapStep(screen: BaseActivity, private val learned: Learned.All) : Step(screen) {
    private var greeted = false

    override val background = Palette.yellow

    private val title = screen.label("Look what you learned!", 40, Palette.purple)
    private val heard = screen.label("Tap one to hear it.", 30)

    override val view: View

    init {
        val columns = if (screen.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 5 else 3
        val list = screen.column()
        learned.items.chunked(columns).forEach { group ->
            val line = screen.row()
            group.forEach { item ->
                val picture = screen.picture(item.image, item.en)
                val card = screen.column(
                    picture.size(MATCH, 0, 1f),
                    screen.label(item.en, 26).size(MATCH, WRAP),
                    screen.label(item.zh, 20, Color.parseColor("#7A729C")).size(MATCH, WRAP),
                ).apply {
                    setPadding(screen.u(8), screen.u(10), screen.u(8), screen.u(6))
                    tappable(Color.WHITE, 24) {
                        picture.bounce()
                        hear(item.lines)
                    }
                }
                line.addView(card.size(0, screen.u(190), 1f, screen.u(6)))
            }
            repeat(columns - group.size) { line.addView(View(screen).size(0, 1, 1f, screen.u(6))) }
            list.addView(line.size(MATCH, WRAP))
        }
        learned.sentences.forEach { turn ->
            val row = screen.row(
                screen.picture(turn.image, turn.example).size(screen.u(56), screen.u(56)),
                screen.column(
                    screen.label(turn.example, 28).size(MATCH, WRAP),
                    screen.label(turn.exampleZh, 20, Color.parseColor("#7A729C")).size(MATCH, WRAP),
                ).size(0, WRAP, 1f),
            ).apply {
                setPadding(screen.u(12), screen.u(8), screen.u(12), screen.u(8))
                tappable(Color.WHITE, 24) { hear(listOf(turn.example to false, turn.exampleZh to true)) }
            }
            list.addView(row.size(MATCH, WRAP, margin = screen.u(6)))
        }

        view = screen.column(
            title.size(MATCH, WRAP),
            heard.size(MATCH, WRAP),
            ScrollView(screen).apply { addView(list) }.size(MATCH, 0, 1f),
            screen.arrowButton(back = false, "Practise", Palette.leaf, 110) { done() },
        ).apply {
            setPadding(screen.u(12), 0, screen.u(12), screen.u(12))
            // Keep the scrolled list from showing through behind the button.
            clipChildren = true
        }
    }

    /** Says the lines one after another, showing each at the top. */
    private fun hear(lines: List<Pair<String, Boolean>>) {
        screen.voice.stop()
        lines.filter { !it.second || screen.progress.chineseHelp }.forEach { (text, chinese) ->
            screen.sayAlong(heard, text, chinese = chinese)
        }
    }

    override fun start() {
        if (greeted) return
        greeted = true
        screen.voice.say(Lines.REVIEW)
    }
}
