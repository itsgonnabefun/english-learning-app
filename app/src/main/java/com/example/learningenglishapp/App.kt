package com.example.learningenglishapp

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.SystemClock
import com.example.learningenglishapp.learn.Progress
import com.example.learningenglishapp.speech.Sounds
import com.example.learningenglishapp.speech.Voice

/** Shared services, and how long she chose to learn this time. */
class App : Application() {
    val progress by lazy { Progress(this) }
    val voice by lazy { Voice(this, progress) }
    val sounds by lazy { Sounds(this) }

    /** Null until she has answered "how long today?". */
    var sessionMinutes: Int? = null
        private set
    var sessionSeconds = 0

    val sessionOver get() = sessionMinutes?.let { sessionSeconds >= it * 60 } == true

    private var visible = 0
    private var hiddenAt = 0L
    private var hiddenDay = 0L

    fun startSession(minutes: Int) {
        sessionMinutes = minutes
        sessionSeconds = 0
    }

    override fun onCreate() {
        super.onCreate()
        voice // warm up speech so the first greeting is not delayed
        sounds
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                // Coming back after a while counts as launching the app again.
                if (visible++ == 0 && hiddenAt > 0) {
                    val away = SystemClock.elapsedRealtime() - hiddenAt
                    if (away > RELAUNCH_AFTER_MILLIS || progress.today() != hiddenDay) sessionMinutes = null
                }
            }

            override fun onActivityStopped(activity: Activity) {
                if (--visible == 0) {
                    hiddenAt = SystemClock.elapsedRealtime()
                    hiddenDay = progress.today()
                }
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    private companion object {
        const val RELAUNCH_AFTER_MILLIS = 5 * 60 * 1000L
    }
}
