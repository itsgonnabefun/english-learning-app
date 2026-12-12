package com.example.learningenglishapp.learn

/** Days in a row with a speaking lesson. Shown to the grown-up only. */
object Streak {
    fun after(lastDay: Long, streak: Int, today: Long) = when (today - lastDay) {
        0L -> streak.coerceAtLeast(1)
        1L -> streak + 1
        else -> 1
    }

    fun current(lastDay: Long, streak: Int, today: Long) = if (today - lastDay <= 1) streak else 0
}
