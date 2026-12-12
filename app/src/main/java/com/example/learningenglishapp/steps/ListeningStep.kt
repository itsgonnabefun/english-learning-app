package com.example.learningenglishapp.steps

import android.graphics.Color
import android.view.View
import com.example.learningenglishapp.speech.Listener
import com.example.learningenglishapp.ui.*

/**
 * A step where she talks. The microphone is open only while the big button
 * pulses, and she can tap it at any time to switch it off.
 */
abstract class ListeningStep(screen: BaseActivity, private val listener: Listener) : Step(screen) {
    protected var finished = false

    /** True from the moment the microphone is opened, even before it says it is ready. */
    private var open = false

    protected val status = screen.label("", 26, Color.parseColor("#7A729C"))
    protected val iSaidIt = screen.symbolButton("✓", "I said it", Palette.leaf, 120) { selfReport() }
    protected val mic = MicView(screen).apply {
        contentDescription = "Microphone"
        setOnClickListener { toggle() }
    }

    protected abstract fun onHeard(guesses: List<String>)

    /** She spoke, but no words came out of it. Most steps treat that as silence. */
    protected open fun onUnclear() = onHeard(emptyList())

    /** Lets a step react before she has finished, when the answer is already clear. */
    protected open fun isEnough(guesses: List<String>) = false

    /** How long she may pause between words before her turn is over. */
    protected open val patience = 1500L

    /** What to show when the microphone cannot be used. */
    protected open val withoutMicrophone = "Say it out loud, then tap ✓"

    /** She tapped ✓ instead of being heard. */
    protected abstract fun selfReport()

    protected open fun toggle() {
        if (finished) return
        if (open) {
            stop()
            status.text = "Microphone off. Tap it to talk."
            iSaidIt.visibility = View.VISIBLE
        } else {
            stop()
            listen()
        }
    }

    protected fun listen() {
        if (finished) return
        status.text = "Get ready…"
        // Never open the microphone while the teacher is talking, or we hear ourselves.
        if (screen.voice.speaking) return later(200) { listen() }
        later(QUIET_MILLIS) { openMicrophone() }
    }

    private fun openMicrophone() {
        open = true
        listener.listen(object : Listener.Callback {
            override val patience get() = this@ListeningStep.patience

            override fun onReady() {
                mic.listening = true
                status.text = "Your turn! Talk to me."
            }

            override fun onLevel(level: Float) {
                mic.level = level
            }

            override fun isEnough(guesses: List<String>) = this@ListeningStep.isEnough(guesses)

            override fun onHeard(guesses: List<String>) {
                open = false
                mic.listening = false
                status.text = ""
                this@ListeningStep.onHeard(guesses)
            }

            override fun onUnclear() {
                open = false
                mic.listening = false
                status.text = ""
                this@ListeningStep.onUnclear()
            }

            override fun onUnavailable() {
                open = false
                mic.listening = false
                status.text = withoutMicrophone
                iSaidIt.visibility = View.VISIBLE
            }
        })
    }

    override fun stop() {
        super.stop()
        listener.stop()
        open = false
        mic.listening = false
    }

    private companion object {
        /** Lets the speaker and the room go quiet first. */
        const val QUIET_MILLIS = 250L
    }
}
