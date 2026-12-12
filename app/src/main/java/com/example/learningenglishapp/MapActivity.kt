package com.example.learningenglishapp

import com.example.learningenglishapp.content.Lines
import android.os.Bundle
import android.view.View
import com.example.learningenglishapp.content.Journey
import com.example.learningenglishapp.learn.Maze
import com.example.learningenglishapp.ui.*

/** Her journey: one step through the maze for every finished session. */
class MapActivity : BaseActivity() {
    private lateinit var map: MazeView
    private var walked = false

    override val countsAsLearning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val theme = Journey.theme(progress.themeId)
        val buddy = Journey.buddy(progress.buddyId)
        val here = Maze.position(progress.journeySteps)
        val maze = Maze.number(here.number)
        // Animate the step she has just earned, if it has not been shown yet.
        val from = if (progress.journeySteps > progress.journeyShown) (here.step - 1).coerceAtLeast(0) else here.step
        map = MazeView(this, maze, theme, buddy, from)
        map.contentDescription = "${buddy.name} is at step ${here.step} of ${maze.steps}"

        val left = maze.steps - here.step
        val title = when (left) {
            0 -> "You made it!"
            1 -> "1 more step!"
            else -> "$left more steps!"
        }
        val bar = row(
            roundButton(R.drawable.img_house, "Home", size = 80) { finish() },
            label(title, 44).size(0, WRAP, 1f),
            View(this).size(u(100), 1),
        )
        val screen = column(
            bar.size(MATCH, WRAP),
            map.size(MATCH, 0, 1f, u(8)),
            arrowButton(back = false, "Continue", Palette.leaf, 110) { finish() },
        )
        screen.setPadding(u(12), u(8), u(12), u(8))
        show(screen, android.graphics.Color.parseColor(theme.color))
    }

    override fun onResume() {
        super.onResume()
        if (walked) return
        walked = true
        val here = Maze.position(progress.journeySteps)
        val justEarned = progress.journeySteps > progress.journeyShown
        progress.journeyShown = progress.journeySteps
        if (!justEarned) {
            voice.say(Lines.MAP_IDLE)
            return
        }
        map.postDelayed({
            sounds.pop()
            map.walkTo(here.step) {
                if (here.step == Maze.number(here.number).steps) {
                    celebrate(big = true)
                    voice.say(Lines.MAP_END)
                } else {
                    celebrate()
                    voice.say(Lines.MAP_STEP)
                }
            }
        }, 700)
    }
}
