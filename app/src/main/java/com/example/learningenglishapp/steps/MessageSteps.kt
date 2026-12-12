package com.example.learningenglishapp.steps

import com.example.learningenglishapp.R
import com.example.learningenglishapp.content.Lines
import com.example.learningenglishapp.content.Stickers
import android.view.View
import com.example.learningenglishapp.ui.*

/** Mimi introduces what comes next. */
class IntroStep(
    screen: BaseActivity,
    image: Int,
    place: String,
    private val message: String,
    override val background: Int,
) : Step(screen) {
    private val picture = screen.picture(image)
    private val welcome = Lines.welcomeTo(place)
    private val hello = screen.label(welcome, 56, Palette.purple)
    private val text = screen.label(message, 44)

    override val view: View = screen.column(
        picture.size(MATCH, 0, 1f, screen.u(40)),
        hello.size(MATCH, WRAP),
        text.size(MATCH, WRAP, margin = screen.u(12)),
        screen.arrowButton(back = false, "Start", Palette.leaf, 150) { done() },
    ).apply { setPadding(0, 0, 0, screen.u(40)) }

    override fun start() {
        picture.bounce()
        screen.sayAlong(hello, welcome, keywords = listOf("Jojo"))
        screen.sayAlong(text, message)
    }
}

/** The end of a task: confetti and the next sticker, or a trophy for every fifth. */
class RewardStep(
    screen: BaseActivity,
    private val message: String = Lines.REWARD,
    private val onEarned: () -> Unit,
) : Step(screen) {
    private val picture = screen.picture(R.drawable.img_gift, "Your new sticker")
    private val title = screen.label("You did it!", 64)
    private var number = 0

    override val background = Palette.yellow

    override val view: View = screen.column(
        title.size(MATCH, WRAP, margin = screen.u(24)),
        picture.size(MATCH, 0, 1f, screen.u(72)),
        screen.symbolButton("✓", "Finish", Palette.leaf, 150) { done() },
    ).apply { setPadding(0, 0, 0, screen.u(40)) }

    override fun start() {
        if (number == 0) {
            number = screen.progress.earnSticker()
            picture.setImageResource(Stickers.icon(number))
            if (Stickers.isTrophy(number)) title.text = "$number stickers!"
            onEarned()
        }
        val trophy = Stickers.isTrophy(number)
        if (trophy) screen.celebrateTrophy(picture) else {
            screen.celebrate(big = true)
            picture.bounce()
        }
        picture.setOnClickListener {
            picture.bounce()
            screen.celebrate()
        }
        screen.voice.say(if (trophy) Lines.TROPHY else message)
    }
}
