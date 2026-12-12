package com.example.learningenglishapp.ui

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import com.example.learningenglishapp.content.Buddy
import com.example.learningenglishapp.content.MapTheme
import com.example.learningenglishapp.learn.Maze

/** Draws the maze, the stepping stones, the goal and her character. */
@SuppressLint("ViewConstructor")
class MazeView(
    context: Context,
    private val maze: Maze,
    private val theme: MapTheme,
    buddy: Buddy,
    step: Int,
) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val walker = context.getDrawable(buddy.image)!!
    private val goal = context.getDrawable(theme.goal)!!
    private val scenery = theme.scenery.map { context.getDrawable(it)!! }

    /** Fractional while she is walking from one stone to the next. */
    private var position = step.toFloat()

    fun walkTo(step: Int, onArrived: () -> Unit) {
        ValueAnimator.ofFloat(position, step.toFloat()).apply {
            duration = 1400
            addUpdateListener {
                position = it.animatedValue as Float
                invalidate()
                if (position == step.toFloat()) {
                    removeAllUpdateListeners()
                    onArrived()
                }
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        val cell = minOf(width.toFloat() / maze.cols, height.toFloat() / maze.rows) * 0.96f
        val left = (width - cell * maze.cols) / 2
        val top = (height - cell * maze.rows) / 2
        fun x(c: Int) = left + (c % maze.cols + 0.5f) * cell
        fun y(c: Int) = top + (c / maze.cols + 0.5f) * cell

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawRoundRect(left, top, left + cell * maze.cols, top + cell * maze.rows, cell / 4, cell / 4, paint)

        // Scenery sits off the route, so the way ahead stays clear.
        (0 until maze.cols * maze.rows).filter { it !in maze.path }.forEachIndexed { i, c ->
            draw(canvas, scenery[i % scenery.size], x(c), y(c), cell * 0.55f)
        }

        // Stepping stones: gold ones are already walked.
        maze.path.forEachIndexed { i, c ->
            paint.color = Color.parseColor(if (i <= position) "#FFC94D" else "#D9D5EC")
            canvas.drawCircle(x(c), y(c), cell * 0.17f, paint)
        }

        paint.color = Color.parseColor(theme.wall)
        paint.strokeWidth = cell * 0.09f
        paint.strokeCap = Paint.Cap.ROUND
        for (c in 0 until maze.cols * maze.rows) {
            val x0 = x(c) - cell / 2
            val y0 = y(c) - cell / 2
            val rightOpen = c % maze.cols < maze.cols - 1 && maze.connected(c, c + 1)
            val bottomOpen = c / maze.cols < maze.rows - 1 && maze.connected(c, c + maze.cols)
            if (!rightOpen) canvas.drawLine(x0 + cell, y0, x0 + cell, y0 + cell, paint)
            if (!bottomOpen) canvas.drawLine(x0, y0 + cell, x0 + cell, y0 + cell, paint)
            if (c < maze.cols) canvas.drawLine(x0, y0, x0 + cell, y0, paint)
            if (c % maze.cols == 0) canvas.drawLine(x0, y0, x0, y0 + cell, paint)
        }

        draw(canvas, goal, x(maze.path.last()), y(maze.path.last()), cell * 0.85f)

        val from = maze.path[position.toInt().coerceIn(0, maze.steps)]
        val to = maze.path[(position.toInt() + 1).coerceIn(0, maze.steps)]
        val part = position - position.toInt()
        val hop = kotlin.math.sin(part * Math.PI).toFloat() * cell * 0.25f
        draw(
            canvas, walker,
            x(from) + (x(to) - x(from)) * part,
            y(from) + (y(to) - y(from)) * part - hop,
            cell * 0.8f,
        )
    }

    private fun draw(canvas: Canvas, image: android.graphics.drawable.Drawable, cx: Float, cy: Float, size: Float) {
        val half = size / 2
        image.setBounds((cx - half).toInt(), (cy - half).toInt(), (cx + half).toInt(), (cy + half).toInt())
        image.draw(canvas)
    }
}
