package com.example.learningenglishapp

import com.example.learningenglishapp.content.Lines
import android.content.Intent
import com.example.learningenglishapp.learn.Maze
import com.example.learningenglishapp.content.Curriculum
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

    /** She finished a step and has not yet watched her friend take it. */
    private val stepToWalk get() = progress.journeySteps > progress.journeyShown

    private var maze: MazeView? = null
    private var walkTo = 0

    override fun onResume() {
        super.onResume()
        if (progress.buddyId == null || progress.voiceConsent == null) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            return
        }
        val walking = stepToWalk && app.sessionMinutes != null
        build()
        when {
            walking -> walk()
            progress.timeIsUp -> voice.say(Lines.REST)
            app.sessionOver -> voice.say(Lines.BREAK)
            app.sessionMinutes == null -> greeting?.let { (hello, intro) ->
                sayAlong(hello, Lines.welcomeTo(Lines.APP), keywords = listOf("Jojo"))
                sayAlong(intro, Lines.I_AM_MIMI, keywords = listOf("Mimi"))
                voice.say(Lines.ASK_TIME)
            }
            else -> guide()
        }
    }

    /** Mimi says what comes next, so she never has to choose. */
    private fun guide() = voice.say(Lines.nextStep(Curriculum.next(progress.journeySteps).title))

    /** Her friend takes the step she just earned. */
    private fun walk() {
        val view = maze ?: return
        progress.journeyShown = progress.journeySteps
        val arrived = walkTo
        view.postDelayed({
            if (maze !== view) return@postDelayed
            sounds.pop()
            view.walkTo(arrived) {
                val end = arrived == Maze.number(Maze.position(progress.journeySteps).number).steps
                celebrate(big = end)
                voice.say(if (end) Lines.MAP_END else Lines.MAP_STEP) {
                    if (progress.timeIsUp || app.sessionOver) {
                        build()
                        voice.say(if (progress.timeIsUp) Lines.REST else Lines.BREAK)
                    } else {
                        guide()
                    }
                }
            }
        }, 700)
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

        maze = null
        // A step she has just earned is shown before any rest screen.
        val walking = stepToWalk && app.sessionMinutes != null
        val body = when {
            progress.timeIsUp && !walking -> restScreen("Time to rest your eyes.\nSee you tomorrow!")
            app.sessionOver && !walking -> restScreen("Great learning!\nTime for a break.")
            app.sessionMinutes == null -> timeChoices()
            else -> journey()
        }
        show(
            column(header.size(MATCH, WRAP), body.size(MATCH, 0, 1f)).apply {
                setPadding(u(20), u(12), u(20), u(20))
            }
        )
    }

    /** The maze, with one button that starts the next step. */
    private fun journey(): View {
        val theme = Journey.theme(progress.themeId)
        val buddy = Journey.buddy(progress.buddyId)
        val here = Maze.position(progress.journeySteps)
        val from = if (stepToWalk) (here.step - 1).coerceAtLeast(0) else here.step
        walkTo = here.step
        val view = MazeView(this, Maze.number(here.number), theme, buddy, from).apply {
            contentDescription = "${buddy.name} is at step ${here.step}. Start the next lesson."
            setOnClickListener { startLesson() }
        }
        maze = view

        val lesson = Curriculum.next(progress.journeySteps)
        val number = progress.journeySteps % Curriculum.lessons.size + 1
        val go = arrowButton(back = false, "Start step $number", Palette.leaf, 150) { startLesson() }
        go.pulse().repeatCount = 7

        return column(
            label("Level ${lesson.level}  ·  Step $number", 28, Palette.purple).size(MATCH, WRAP),
            label(lesson.title, 44).size(MATCH, WRAP),
            view.size(MATCH, 0, 1f, u(8)),
            row(
                extra("Talk", R.drawable.img_bunny, Palette.pink) {
                    Intent(this, TeacherActivity::class.java)
                },
                extra("Chat", R.drawable.img_talk, Palette.lilac) { pick("chat", Lines.CHAT) },
                go,
                extra("Stickers", R.drawable.img_trophy, Palette.yellow) {
                    pick("stickers", Lines.STICKERS)
                },
            ).size(MATCH, WRAP),
        ).apply { setBackgroundColor(Color.parseColor(theme.color)) }
    }

    private fun pick(mode: String, spoken: String) = Intent(this, PickActivity::class.java)
        .putExtra(PickActivity.MODE, mode)
        .putExtra(PickActivity.GREETING, spoken)

    private fun extra(title: String, image: Int, color: Int, open: () -> Intent): View =
        column(
            picture(image, title).size(u(72), u(72)),
            label(title, 24),
        ).apply {
            setPadding(u(20), u(10), u(20), u(8))
            tappable(color, 32) {
                sounds.pop()
                voice.stop()
                // The pickers greet her themselves; the teacher starts talking at once.
                startActivity(open())
            }
        }.size(u(120), WRAP, margin = u(8))

    private fun startLesson() {
        if (progress.timeIsUp || app.sessionOver) return
        voice.stop()
        sounds.pop()
        val lesson = Curriculum.next(progress.journeySteps)
        val intent = if (lesson.story != null) {
            Intent(this, LessonActivity::class.java)
                .putExtra(LessonActivity.STORY, lesson.story)
                .putExtra(LessonActivity.LEVEL, lesson.level)
        } else {
            Intent(this, TalkActivity::class.java)
                .putExtra(TalkActivity.TOPIC, lesson.topic)
                .putExtra(TalkActivity.LEVEL, lesson.level - 1)
        }
        startActivity(intent)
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
                    if (stepToWalk) {
                        walk()
                    } else {
                        voice.say(Lines.startTime(minutes))
                        guide()
                    }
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
