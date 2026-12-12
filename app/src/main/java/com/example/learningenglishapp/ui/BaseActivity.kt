package com.example.learningenglishapp.ui

import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.learningenglishapp.App

/** Full screen, confetti on top, and a count of today's learning time. */
abstract class BaseActivity : AppCompatActivity() {
    val app get() = application as App
    val progress get() = app.progress
    val voice get() = app.voice
    val sounds get() = app.sounds

    private lateinit var content: FrameLayout
    private lateinit var confetti: ConfettiView
    private var resumedAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        content = FrameLayout(this)
        confetti = ConfettiView(this).apply { elevation = u(40).toFloat(); outlineProvider = null }
        val root = FrameLayout(this).apply {
            setBackgroundColor(Palette.cream)
            addView(content, MATCH, MATCH)
            addView(confetti, MATCH, MATCH)
        }
        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    /** Hide the system bars so little fingers do not wander out of the app. */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) return
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    fun show(view: View, color: Int = Palette.cream) {
        content.removeAllViews()
        content.setBackgroundColor(color)
        content.addView(view, MATCH, MATCH)
    }

    fun celebrate(big: Boolean = false) {
        confetti.burst(if (big) 160 else 50)
        if (big) sounds.tada() else sounds.ding()
    }

    /** The milestone party: the trophy spins in and confetti keeps falling. */
    fun celebrateTrophy(trophy: View) {
        trophy.spinIn()
        celebrate(big = true)
        for (i in 1..3) trophy.postDelayed({ if (trophy.isAttachedToWindow) celebrate(big = true) }, i * 900L)
    }

    /** Whether time in this screen counts toward the daily limit. */
    protected open val countsAsLearning = true

    override fun onResume() {
        super.onResume()
        resumedAt = SystemClock.elapsedRealtime()
    }

    override fun onPause() {
        super.onPause()
        if (countsAsLearning) {
            val seconds = ((SystemClock.elapsedRealtime() - resumedAt) / 1000).toInt()
            progress.addSeconds(seconds)
            app.sessionSeconds += seconds
        }
        voice.stop()
    }
}
