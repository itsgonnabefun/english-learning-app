package com.example.learningenglishapp.ui

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.learningenglishapp.R

/** Shared look: pastel colours, rounded shapes, big touch targets. */
object Palette {
    val cream = Color.parseColor("#FFF7EC")
    val ink = Color.parseColor("#3D3563")
    val purple = Color.parseColor("#7C5CFC")
    val pink = Color.parseColor("#FFE3E8")
    val green = Color.parseColor("#DDF4D2")
    val blue = Color.parseColor("#D8EEFF")
    val yellow = Color.parseColor("#FFF0C2")
    val lilac = Color.parseColor("#E4E0FF")
    val leaf = Color.parseColor("#4CBB6C")
    val coral = Color.parseColor("#FF7A85")
}

const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

/** Sizes are designed for a tablet and shrink on smaller screens. */
private fun Context.scale() = (resources.configuration.smallestScreenWidthDp / 640f).coerceIn(0.55f, 1.2f)

fun Context.u(size: Int): Int = (size * scale() * resources.displayMetrics.density).toInt()

private var rounded: Typeface? = null

fun Context.roundedFont(): Typeface = rounded ?: run {
    val font = if (Build.VERSION.SDK_INT >= 26) resources.getFont(R.font.fredoka) else Typeface.DEFAULT_BOLD
    font.also { rounded = it }
}

fun Context.label(text: CharSequence, size: Int, color: Int = Palette.ink): TextView =
    TextView(this).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_PX, u(size).toFloat())
        setTextColor(color)
        gravity = Gravity.CENTER
        typeface = roundedFont()
        if (Build.VERSION.SDK_INT >= 26) fontVariationSettings = "'wght' 600"
    }

fun Context.shape(color: Int, radius: Int = 32): GradientDrawable = GradientDrawable().apply {
    setColor(color)
    cornerRadius = u(radius).toFloat()
}

/**
 * A picture that is never drawn larger than [LARGEST_PICTURE], however much room
 * its layout gives it, such as on a tall screen held upright.
 */
@SuppressLint("ViewConstructor")
private class PictureView(context: Context) : ImageView(context) {
    override fun onDraw(canvas: Canvas) {
        val side = minOf(width - paddingLeft - paddingRight, height - paddingTop - paddingBottom)
        val shrink = if (side > 0) minOf(1f, context.u(LARGEST_PICTURE) / side.toFloat()) else 1f
        canvas.save()
        canvas.scale(shrink, shrink, width / 2f, height / 2f)
        super.onDraw(canvas)
        canvas.restore()
    }
}

private const val LARGEST_PICTURE = 300

fun Context.picture(image: Int, description: String? = null): ImageView = PictureView(this).apply {
    setImageResource(image)
    scaleType = ImageView.ScaleType.FIT_CENTER
    contentDescription = description
}

fun Context.column(vararg children: View): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    gravity = Gravity.CENTER_HORIZONTAL
    clipChildren = false
    clipToPadding = false
    children.forEach(::addView)
}

fun Context.row(vararg children: View): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER
    clipChildren = false
    clipToPadding = false
    children.forEach(::addView)
}

/** Layout params for a child of [column] or [row]. */
fun <T : View> T.size(w: Int, h: Int, weight: Float = 0f, margin: Int = 0): T = apply {
    layoutParams = LinearLayout.LayoutParams(w, h, weight).apply { setMargins(margin, margin, margin, margin) }
}

/** A tappable card that squishes when touched. */
@SuppressLint("ClickableViewAccessibility")
fun View.tappable(color: Int, radius: Int = 32, onTap: () -> Unit) {
    val body = context.shape(color, radius)
    background = RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), body, null)
    elevation = context.u(4).toFloat()
    isClickable = true
    isFocusable = true
    setOnClickListener { onTap() }
    setOnTouchListener { view, event ->
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> view.animate().scaleX(0.93f).scaleY(0.93f).setDuration(80).start()
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                view.animate().scaleX(1f).scaleY(1f).setDuration(160).start()
        }
        false
    }
}

/** Round icon-only button. [description] is for screen readers. */
fun Context.roundButton(icon: Int, description: String, color: Int = Color.WHITE, size: Int = 96, onTap: () -> Unit) =
    picture(icon, description).apply {
        val pad = u(size / 5)
        setPadding(pad, pad, pad, pad)
        tappable(color, size / 2, onTap)
        this.size(u(size), u(size), margin = u(10))
    }

/** "Go on" and "go back": arrows with a tail, so they never look like "play". */
fun Context.arrowButton(back: Boolean, description: String, color: Int, size: Int = 96, onTap: () -> Unit) =
    picture(if (back) R.drawable.ic_back else R.drawable.ic_next, description).apply {
        val pad = u(size / 5)
        setPadding(pad, pad, pad, pad)
        tappable(color, size / 2, onTap)
        this.size(u(size), u(size), margin = u(10))
    }

/** Round button showing a symbol or a character such as ▶ or 中. */
fun Context.symbolButton(symbol: String, description: String, color: Int, size: Int = 96, onTap: () -> Unit) =
    label(symbol, size * 2 / 5, if (color == Color.WHITE) Palette.ink else Color.WHITE).apply {
        contentDescription = description
        tappable(color, size / 2, onTap)
        this.size(u(size), u(size), margin = u(10))
    }

fun Context.frame(child: View, color: Int = Color.WHITE, padding: Int = 16): FrameLayout =
    FrameLayout(this).apply {
        background = shape(color)
        elevation = u(3).toFloat()
        setPadding(u(padding), u(padding), u(padding), u(padding))
        addView(child, FrameLayout.LayoutParams(MATCH, MATCH, Gravity.CENTER))
    }

fun View.bounce() {
    ObjectAnimator.ofPropertyValuesHolder(
        this,
        PropertyValuesHolder.ofFloat(View.SCALE_X, 0.8f, 1f),
        PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.8f, 1f),
    ).apply {
        duration = 450
        interpolator = OvershootInterpolator(3f)
        start()
    }
}

/** A trophy jumps in, spinning. */
fun View.spinIn() {
    ObjectAnimator.ofPropertyValuesHolder(
        this,
        PropertyValuesHolder.ofFloat(View.SCALE_X, 0f, 1f),
        PropertyValuesHolder.ofFloat(View.SCALE_Y, 0f, 1f),
        PropertyValuesHolder.ofFloat(View.ROTATION, -720f, 0f),
    ).apply {
        duration = 1400
        interpolator = OvershootInterpolator(1.6f)
        start()
    }
}

/** A gentle "not that one" head shake. */
fun View.wiggle() {
    ObjectAnimator.ofFloat(this, View.ROTATION, 0f, -7f, 7f, -5f, 5f, 0f).setDuration(500).start()
}

/** Slow breathing to say "press me". Returns the animator so it can be cancelled. */
fun View.pulse(): ValueAnimator = ValueAnimator.ofFloat(1f, 1.12f).apply {
    duration = 650
    repeatMode = ValueAnimator.REVERSE
    repeatCount = ValueAnimator.INFINITE
    addUpdateListener {
        scaleX = it.animatedValue as Float
        scaleY = it.animatedValue as Float
    }
    start()
}
