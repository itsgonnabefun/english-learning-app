package com.example.learningenglishapp.steps

import android.os.Handler
import android.os.Looper
import android.view.View
import com.example.learningenglishapp.ui.BaseActivity
import com.example.learningenglishapp.ui.Palette

/**
 * One activity inside a lesson (a story, a game, a sentence to say...).
 * A step may be stopped and started again, e.g. when the screen turns off.
 */
abstract class Step(protected val screen: BaseActivity) {
    private val handler = Handler(Looper.getMainLooper())

    abstract val view: View
    open val background: Int = Palette.cream

    /** Set by the host; call it to move on. */
    var done: () -> Unit = {}

    abstract fun start()

    open fun stop() {
        handler.removeCallbacksAndMessages(null)
        screen.voice.stop()
    }

    protected fun later(millis: Long, action: () -> Unit) {
        handler.postDelayed(action, millis)
    }
}
