package com.example.learningenglishapp.steps

import com.example.learningenglishapp.content.Lines
import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.Rect
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.ImageView
import com.example.learningenglishapp.content.Word
import com.example.learningenglishapp.ui.*
import kotlin.math.hypot

/**
 * Drag each picture onto its shadow. Tapping a picture and then a shadow works
 * too, for children who find dragging hard.
 */
class DragMatchStep(screen: BaseActivity, private val words: List<Word>) : Step(screen) {
    private val shadows = HashMap<String, ImageView>()
    private var matched = 0
    private var selected: Pair<View, Word>? = null

    override val background = Palette.green

    private val title = screen.label("Match the shadows!", 44)
    private val targetRow = screen.row()
    private val pieceRow = screen.row()

    override val view: View = screen.column(
        title.size(MATCH, WRAP, margin = screen.u(12)),
        targetRow.size(MATCH, 0, 1f),
        pieceRow.size(MATCH, 0, 1f),
    ).apply { setPadding(screen.u(16), 0, screen.u(16), screen.u(24)) }

    init {
        words.shuffled().forEach { word ->
            val shadow = screen.picture(word.image, "shadow of ${word.en}").apply {
                setColorFilter(Color.parseColor("#66505070"), PorterDuff.Mode.SRC_IN)
                setPadding(screen.u(16), screen.u(16), screen.u(16), screen.u(16))
                background = screen.shape(Color.WHITE)
                setOnClickListener { dropSelected(word) }
            }
            shadows[word.id] = shadow
            targetRow.addView(shadow.size(0, screen.u(230), 1f, screen.u(10)))
        }
        words.shuffled().forEach { word ->
            val piece = screen.picture(word.image, word.en)
            piece.setPadding(screen.u(16), screen.u(16), screen.u(16), screen.u(16))
            makeDraggable(piece, word)
            pieceRow.addView(piece.size(0, screen.u(230), 1f, screen.u(10)))
        }
    }

    override fun start() {
        if (matched >= words.size) return done()
        screen.voice.say(Lines.DRAG)
        if (screen.progress.chineseHelp) screen.voice.sayChinese(Lines.DRAG_ZH)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun makeDraggable(piece: ImageView, word: Word) {
        var downX = 0f
        var downY = 0f
        var dragging = false
        val slop = ViewConfiguration.get(screen).scaledTouchSlop
        piece.setOnTouchListener { v, event ->
            if (!v.isEnabled) return@setOnTouchListener false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    dragging = false
                    v.translationZ = screen.u(20).toFloat()
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downX
                    val dy = event.rawY - downY
                    if (!dragging && hypot(dx, dy) > slop) {
                        dragging = true
                        screen.voice.stop()
                        screen.sayAlong(title, word.en, keywords = listOf(word.en))
                    }
                    if (dragging) {
                        v.translationX = dx
                        v.translationY = dy
                    }
                }
                MotionEvent.ACTION_UP -> if (dragging) {
                    val target = shadowUnder(event.rawX.toInt(), event.rawY.toInt())
                    if (target == word.id) place(v, word) else miss(v, target != null)
                } else {
                    select(v, word)
                }
                MotionEvent.ACTION_CANCEL -> miss(v, false)
            }
            true
        }
    }

    private fun shadowUnder(x: Int, y: Int): String? {
        val location = IntArray(2)
        return shadows.entries.firstOrNull { (_, view) ->
            view.getLocationOnScreen(location)
            Rect(location[0], location[1], location[0] + view.width, location[1] + view.height).contains(x, y)
        }?.key
    }

    private fun select(view: View, word: Word) {
        selected?.first?.background = null
        selected = view to word
        view.background = screen.shape(Palette.yellow)
        view.bounce()
        screen.voice.stop()
        screen.sayAlong(title, word.en, keywords = listOf(word.en))
    }

    private fun dropSelected(onto: Word) {
        val (view, word) = selected ?: return
        if (word.id == onto.id) place(view, word) else miss(view, true)
    }

    private fun miss(view: View, onWrongShadow: Boolean) {
        view.animate().translationX(0f).translationY(0f).translationZ(0f).setDuration(250).start()
        if (onWrongShadow) {
            screen.sounds.soft()
            view.wiggle()
        }
    }

    private fun place(piece: View, word: Word) {
        selected = null
        piece.isEnabled = false
        piece.background = null
        piece.translationX = 0f
        piece.translationY = 0f
        piece.translationZ = 0f
        piece.visibility = View.INVISIBLE
        val shadow = shadows.getValue(word.id)
        shadow.clearColorFilter()
        shadow.setOnClickListener(null)
        shadow.bounce()
        matched++
        screen.celebrate()
        screen.progress.stars += 1
        screen.voice.stop()
        screen.sayAlong(title, Lines.wordAndPhrase(word.en, word.phrase), keywords = listOf(word.en)) {
            if (matched >= words.size) later(600) { done() }
        }
    }
}
