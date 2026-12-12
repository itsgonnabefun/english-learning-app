package com.example.learningenglishapp.ui

import android.view.Gravity
import android.view.View
import kotlin.random.Random

/** A sum a young child cannot do yet. */
fun BaseActivity.grownUpGate(title: String, onResult: (passed: Boolean) -> Unit): View {
    val a = Random.nextInt(6, 10)
    val b = Random.nextInt(6, 10)
    val answers = listOf(a * b, a * b + a, a * b - b, a * b + 2).shuffled()
    val buttons = row()
    answers.forEach { value ->
        buttons.addView(symbolButton("$value", "$value", Palette.purple, 120) { onResult(value == a * b) })
    }
    return column(
        label(title, 36).size(MATCH, WRAP, margin = u(24)),
        label("$a × $b = ?", 64).size(MATCH, WRAP, margin = u(24)),
        buttons.size(MATCH, WRAP),
    ).apply { gravity = Gravity.CENTER }
}
