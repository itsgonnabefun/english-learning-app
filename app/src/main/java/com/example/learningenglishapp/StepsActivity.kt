package com.example.learningenglishapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import com.example.learningenglishapp.speech.Listener
import com.example.learningenglishapp.steps.Step
import com.example.learningenglishapp.ui.*

/** Plays a list of [Step]s, with a home button and progress dots always on top. */
abstract class StepsActivity : BaseActivity() {
    protected val listener by lazy { Listener(this, progress) }
    private lateinit var steps: List<Step>
    private var index = 0
    private var resumed = false

    protected abstract fun buildSteps(): List<Step>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        steps = buildSteps()
        display()
    }

    private fun display() {
        val step = steps[index]
        val dots = row()
        steps.indices.forEach { i ->
            val dot = View(this).apply {
                background = shape(if (i <= index) Palette.purple else 0x33000000, 20)
            }
            dots.addView(dot.size(u(if (i == index) 34 else 16), u(16), margin = u(3)))
        }
        val bar = row(
            roundButton(R.drawable.img_house, "Home", size = 80) { finish() },
            dots.size(0, WRAP, 1f),
            View(this).size(u(100), 1),
        )
        (step.view.parent as? ViewGroup)?.removeView(step.view)
        show(column(bar.size(MATCH, WRAP), step.view.size(MATCH, 0, 1f)), step.background)
        step.done = { advance(step) }
        if (resumed) step.start()
    }

    private fun advance(from: Step) {
        // Ignore a late "done" from a step we have already left.
        if (steps.getOrNull(index) !== from) return
        from.stop()
        if (index == steps.lastIndex) {
            finish()
            startActivity(Intent(this, MapActivity::class.java))
            return
        }
        index++
        display()
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        steps[index].start()
    }

    override fun onPause() {
        resumed = false
        steps[index].stop()
        super.onPause()
    }
}
