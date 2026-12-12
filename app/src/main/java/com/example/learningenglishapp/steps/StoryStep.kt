package com.example.learningenglishapp.steps

import com.example.learningenglishapp.content.Lines
import android.graphics.Color
import android.view.View
import com.example.learningenglishapp.R
import com.example.learningenglishapp.content.Story
import com.example.learningenglishapp.content.Words
import com.example.learningenglishapp.ui.*

/** Read-along story: words light up as they are spoken, pictures say their names. */
class StoryStep(screen: BaseActivity, private val story: Story) : Step(screen) {
    private var page = 0
    private var animator: android.animation.ValueAnimator? = null

    override val background = Color.parseColor(story.color)

    private val pictures = screen.column()
    private val text = screen.label("", 40).apply { setLineSpacing(0f, 1.15f) }
    private val pageNumber = screen.label("", 22)
    private val back = screen.arrowButton(back = true, "Previous page", Palette.purple) { turn(-1) }
    private val next = screen.arrowButton(back = false, "Next page", Palette.leaf, 120) { turn(1) }

    override val view: View = screen.column(
        pictures.size(MATCH, 0, 1f),
        screen.frame(text).size(MATCH, WRAP, margin = screen.u(8)),
        pageNumber.size(WRAP, WRAP),
        screen.row(
            back,
            screen.roundButton(R.drawable.img_speaker, "Read again") { read() },
            screen.symbolButton("中", "中文幫助", Color.parseColor("#FFB020")) { explain() }.apply {
                visibility = if (screen.progress.chineseHelp) View.VISIBLE else View.GONE
            },
            next,
        ),
    ).apply { setPadding(screen.u(20), 0, screen.u(20), screen.u(12)) }

    override fun start() = showPage()

    private fun turn(direction: Int) {
        stop()
        screen.sounds.pop()
        if (page + direction >= story.pages.size) return done()
        page = (page + direction).coerceAtLeast(0)
        showPage()
    }

    private fun showPage() {
        val current = story.pages[page]
        pageNumber.text = "${page + 1} / ${story.pages.size}"
        back.visibility = if (page == 0) View.INVISIBLE else View.VISIBLE
        text.text = highlighted(current.text)
        pictures.removeAllViews()
        // One row for one or two pictures, two rows for more, so they stay large.
        val perRow = if (current.pictures.size > 2) (current.pictures.size + 1) / 2 else current.pictures.size
        current.pictures.chunked(perRow).forEach { group ->
            val line = screen.row()
            group.forEach { id -> line.addView(pictureFor(id).size(0, MATCH, 1f, screen.u(12))) }
            pictures.addView(line.size(MATCH, 0, 1f))
        }
        later(300) { read() }
    }

    private fun pictureFor(id: String): View {
        val word = Words.find(id)
        val image = word?.image ?: when (id) {
            "basket" -> R.drawable.img_basket
            "gift" -> R.drawable.img_gift
            else -> R.drawable.img_bunny
        }
        val name = word?.en ?: if (id == "bunny") "Mimi" else id
        return screen.picture(image, name).apply {
            setOnClickListener {
                stop()
                bounce()
                screen.sounds.pop()
                // Light up the word in the sentence while its name is said.
                val sentence = story.pages[page].text
                text.text = highlighted(sentence)
                val at = sentence.indexOf(name, ignoreCase = true)
                screen.voice.say(Lines.name(name), onWord = { from, to ->
                    text.text = if (from < to && at >= 0) {
                        highlighted(sentence).apply {
                            setSpan(
                                android.text.style.BackgroundColorSpan(Color.parseColor("#FFE27A")),
                                at, at + name.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                            )
                        }
                    } else {
                        highlighted(sentence)
                    }
                })
            }
            bounce()
        }
    }

    /** New words are shown in pink. */
    private fun highlighted(sentence: String) = withKeywords(sentence, story.words.map { Words[it].en })

    private fun read() {
        screen.voice.stop()
        animator?.cancel()
        screen.sayAlong(text, story.pages[page].text, keywords = story.words.map { Words[it].en }) {
            animator = next.pulse()
        }
    }

    private fun explain() {
        stop()
        screen.voice.sayChinese(story.pages[page].zh, onDone = { read() })
    }

    override fun stop() {
        super.stop()
        animator?.cancel()
        next.scaleX = 1f
        next.scaleY = 1f
    }
}
