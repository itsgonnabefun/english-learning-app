package com.example.learningenglishapp

import com.example.learningenglishapp.content.Lines
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.example.learningenglishapp.content.Journey
import com.example.learningenglishapp.ui.*

/** Home: big doors, no reading needed. */
class MainActivity : BaseActivity() {
    override val countsAsLearning = false

    /** The "Hello, Jojo!" labels of the time question, while it is on screen. */
    private var greeting: Pair<TextView, TextView>? = null

    override fun onResume() {
        super.onResume()
        if (progress.buddyId == null || progress.voiceConsent == null) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            return
        }
        build()
        if (progress.timeIsUp) {
            voice.say(Lines.REST)
        } else if (app.sessionOver) {
            voice.say(Lines.BREAK)
        } else if (app.sessionMinutes == null) {
            greeting?.let { (hello, intro) ->
                sayAlong(hello, Lines.welcomeTo(Lines.APP), keywords = listOf("Jojo"))
                sayAlong(intro, Lines.I_AM_MIMI, keywords = listOf("Mimi"))
                voice.say(Lines.ASK_TIME)
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        build()
    }

    private fun build() {
        val gear = roundButton(R.drawable.img_gear, "For parents", size = 72) {
            voice.stop()
            startActivity(Intent(this, ParentActivity::class.java))
        }
        val header = row(
            picture(Journey.buddy(progress.buddyId).image, "My friend").size(u(110), u(110)).also { bunny ->
                bunny.setOnClickListener {
                    bunny.bounce()
                    voice.stop()
                    voice.say(Lines.GREET)
                }
            },
            label("⭐ ${progress.stars}", 36).apply {
                background = shape(Color.WHITE)
                setPadding(u(28), u(8), u(28), u(8))
            }.size(WRAP, WRAP, margin = u(16)),
            timeLeft(),
            View(this).size(0, 1, 1f),
            gear,
        )

        val body = when {
            progress.timeIsUp -> restScreen("Time to rest your eyes.\nSee you tomorrow!")
            app.sessionOver -> restScreen("Great learning!\nTime for a break.")
            app.sessionMinutes == null -> timeChoices()
            else -> doors()
        }
        show(
            column(header.size(MATCH, WRAP), body.size(MATCH, 0, 1f)).apply {
                setPadding(u(20), u(12), u(20), u(20))
            }
        )
    }

    private fun doors(): View {
        val wide = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val doors = listOf(
            door("Stories", R.drawable.img_books, Palette.pink, "story", Lines.STORIES),
            door("Let's Talk", R.drawable.img_wave, Palette.blue, "talk", Lines.TALK),
            door("Chat", R.drawable.img_talk, Palette.lilac, "chat", Lines.CHAT),
            door("My Stickers", R.drawable.img_trophy, Palette.yellow, "stickers", Lines.STICKERS),
            door("My Map", R.drawable.img_map, Palette.green, "map", Lines.MAP),
        )
        return LinearLayout(this).apply {
            orientation = if (wide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            clipChildren = false
            doors.forEach {
                addView(it.size(if (wide) 0 else MATCH, if (wide) MATCH else 0, 1f, u(14)))
            }
        }
    }

    private fun door(title: String, image: Int, color: Int, mode: String, spoken: String): View =
        column(
            picture(image, title).size(MATCH, 0, 1f),
            label(title, 32),
        ).apply {
            setPadding(u(12), u(20), u(12), u(14))
            tappable(color, 44) {
                sounds.pop()
                voice.stop()
                if (mode == "map") {
                    startActivity(Intent(context, MapActivity::class.java))
                    return@tappable
                }
                startActivity(
                    Intent(context, PickActivity::class.java)
                        .putExtra(PickActivity.MODE, mode)
                        .putExtra(PickActivity.GREETING, spoken)
                )
            }
        }

    /** Minutes left of the time she chose. */
    private fun timeLeft(): View {
        val minutes = app.sessionMinutes
        val left = minutes?.let { (it * 60 - app.sessionSeconds + 59) / 60 } ?: 0
        return label("⏰ $left min", 32).apply {
            background = shape(Color.WHITE)
            setPadding(u(24), u(8), u(24), u(8))
            visibility = if (left > 0) View.VISIBLE else View.GONE
        }.size(WRAP, WRAP)
    }

    /** "How long today?" Choices longer than what is left today are faded. */
    private fun timeChoices(): View {
        val allowed = (progress.secondsLeftToday + 59) / 60
        val colors = listOf(Palette.pink, Palette.yellow, Palette.blue, Palette.green)
        val line = row()
        listOf(5, 10, 15, 20).forEachIndexed { i, minutes ->
            val card = column(
                picture(R.drawable.img_clock).size(MATCH, 0, 1f),
                label("$minutes", 80),
                label("minutes", 28),
            )
            // A few minutes of grace, so using one minute does not hide a choice.
            val open = minutes < allowed + 5
            card.setPadding(u(12), u(20), u(12), u(16))
            card.tappable(colors[i], 40) {
                voice.stop()
                sounds.pop()
                if (open) {
                    app.startSession(minutes)
                    build()
                    voice.say(Lines.startTime(minutes))
                } else {
                    voice.say(Lines.NOT_TODAY)
                }
            }
            if (!open) card.alpha = 0.35f
            line.addView(card.size(0, u(300), 1f, u(10)))
        }
        val hello = label(Lines.welcomeTo(Lines.APP), 56, Palette.purple)
        val intro = label(Lines.I_AM_MIMI, 30)
        greeting = hello to intro
        val teacher = row(
            picture(R.drawable.img_bunny, "Mimi").size(u(120), u(120), margin = u(12)),
            column(hello, intro),
        )
        return column(
            teacher.size(MATCH, WRAP),
            label("How long today?", 44).size(MATCH, WRAP, margin = u(8)),
            line.size(MATCH, WRAP),
        ).apply { gravity = android.view.Gravity.CENTER }
    }

    private fun restScreen(message: String): View = column(
        picture(R.drawable.img_sleepy, "Sleepy face").size(MATCH, 0, 1f, u(60)),
        label(message, 44).size(MATCH, WRAP, margin = u(24)),
    )
}
