package com.example.learningenglishapp.ui

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.random.Random

/** Celebration drawn over the whole screen. It never blocks touches. */
class ConfettiView(context: Context) : View(context) {
    private class Piece(
        val x: Float, val delay: Float, val speed: Float, val drift: Float, val size: Float, val color: Int,
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val colors = listOf("#FF7A85", "#FFC94D", "#5AD1A0", "#5BB8FF", "#B28DFF").map(Color::parseColor)
    private var pieces = emptyList<Piece>()
    private var time = 0f
    private var animator: ValueAnimator? = null

    fun burst(count: Int = 70) {
        pieces = List(count) {
            Piece(
                Random.nextFloat(), Random.nextFloat() * 0.3f, 1.1f + Random.nextFloat(),
                Random.nextFloat() * 0.2f - 0.1f, context.u(8) + Random.nextFloat() * context.u(10), colors.random(),
            )
        }
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1.6f).apply {
            duration = 2200
            interpolator = LinearInterpolator()
            addUpdateListener {
                time = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        for (p in pieces) {
            val t = time - p.delay
            if (t <= 0) continue
            val y = t * p.speed * height - p.size
            if (y > height) continue
            paint.color = p.color
            canvas.drawCircle((p.x + p.drift * t) * width, y, p.size / 2, paint)
        }
    }
}

/** The big microphone, with rings that grow as she speaks. */
@SuppressLint("ViewConstructor")
class MicView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val icon = context.getDrawable(com.example.learningenglishapp.R.drawable.img_mic)!!

    var listening = false
        set(value) {
            field = value
            level = 0f
            invalidate()
        }

    var level = 0f
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val core = minOf(width, height) * 0.34f
        if (listening) {
            paint.color = Color.parseColor("#44FF7A85")
            canvas.drawCircle(cx, cy, core * (1.15f + 0.32f * level), paint)
        }
        paint.color = if (listening) Palette.coral else Color.WHITE
        canvas.drawCircle(cx, cy, core, paint)
        val half = (core * 0.68f).toInt()
        icon.setBounds((cx - half).toInt(), (cy - half).toInt(), (cx + half).toInt(), (cy + half).toInt())
        icon.draw(canvas)
    }
}
