package com.example.learningenglishapp.steps

import com.example.learningenglishapp.content.Lines
import android.graphics.Color
import android.view.View
import android.widget.TextView
import com.example.learningenglishapp.content.Word
import com.example.learningenglishapp.ui.*

/** Spell a short word by tapping letter tiles. Faint letters show the way. */
class BuildWordStep(screen: BaseActivity, private val words: List<Word>) : Step(screen) {
    private var index = 0
    private var filled = 0
    private var slots = emptyList<TextView>()

    private val title = screen.label("Build the word!", 44)
    private val image = screen.picture(words.first().image)
    private val slotRow = screen.row()
    private val tileRow = screen.row()

    override val background = Palette.lilac

    override val view: View = screen.column(
        title.size(MATCH, WRAP),
        image.size(MATCH, 0, 1f, screen.u(4)),
        slotRow.size(MATCH, screen.u(110)),
        tileRow.size(MATCH, screen.u(130)),
    ).apply { setPadding(screen.u(8), 0, screen.u(8), screen.u(8)) }

    override fun start() {
        if (index >= words.size) return done()
        showWord()
    }

    private fun showWord() {
        val word = words[index]
        filled = 0
        image.setImageResource(word.image)
        image.contentDescription = word.en
        image.setOnClickListener { screen.sayAlong(title, word.en, keywords = listOf(word.en)) }
        image.bounce()

        slotRow.removeAllViews()
        slots = word.en.map { letter ->
            screen.label(letter.toString(), 72, Color.parseColor("#C9C3E8")).apply {
                background = screen.shape(Color.WHITE, 20)
            }.also { slotRow.addView(it.size(0, MATCH, 1f, screen.u(6))) }
        }

        tileRow.removeAllViews()
        var letters = word.en.toList().shuffled()
        if (letters.joinToString("") == word.en) letters = letters.reversed()
        letters.forEach { letter ->
            val tile = screen.label(letter.toString(), 80, Color.WHITE)
            tile.tappable(Palette.purple, 28) { tap(tile, letter) }
            tileRow.addView(tile.size(0, MATCH, 1f, screen.u(8)))
        }
        screen.sayAlong(title, Lines.spell(word.en), keywords = listOf(word.en))
    }

    private fun tap(tile: TextView, letter: Char) {
        val word = words.getOrNull(index) ?: return
        if (filled >= word.en.length || tile.visibility != View.VISIBLE) return
        screen.voice.stop()
        if (letter == word.en[filled]) {
            tile.visibility = View.INVISIBLE
            slots[filled].apply {
                setTextColor(Palette.ink)
                background = screen.shape(Palette.yellow, 20)
                bounce()
            }
            filled++
            screen.sounds.pop()
            // An upper-case letter on its own is read as its name.
            screen.voice.say(letter.uppercase())
            if (filled == word.en.length) finishWord(word)
        } else {
            tile.wiggle()
            screen.sounds.soft()
            screen.voice.say(Lines.lookFor(word.en[filled]))
        }
    }

    private fun finishWord(word: Word) {
        index++
        screen.celebrate()
        screen.progress.stars += 1
        screen.sayAlong(title, Lines.wordAndPhrase(word.en, word.phrase), keywords = listOf(word.en)) {
            later(700) { if (index >= words.size) done() else showWord() }
        }
    }
}
