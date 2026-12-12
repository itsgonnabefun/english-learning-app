package com.example.learningenglishapp.speech

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.learningenglishapp.R

/** Short, friendly effects. Even the "try again" one is soft, never a buzzer. */
class Sounds(context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
        .build()

    private val ding = pool.load(context, R.raw.sfx_ding, 1)
    private val pop = pool.load(context, R.raw.sfx_pop, 1)
    private val soft = pool.load(context, R.raw.sfx_soft, 1)
    private val tada = pool.load(context, R.raw.sfx_tada, 1)

    fun ding() = play(ding)
    fun pop() = play(pop)
    fun soft() = play(soft)
    fun tada() = play(tada)

    private fun play(id: Int) {
        pool.play(id, 0.7f, 0.7f, 1, 0, 1f)
    }
}
