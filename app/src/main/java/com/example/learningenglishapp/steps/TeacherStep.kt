package com.example.learningenglishapp.steps

import android.graphics.Color
import android.view.View
import android.widget.ProgressBar
import com.example.learningenglishapp.R
import com.example.learningenglishapp.speech.Listener
import com.example.learningenglishapp.teacher.Teacher
import com.example.learningenglishapp.teacher.TeacherTurn
import com.example.learningenglishapp.teacher.Topic
import com.example.learningenglishapp.teacher.UNCLEAR
import com.example.learningenglishapp.ui.*

/** A spoken lesson with the teacher: she talks, the child answers, turn by turn. */
class TeacherStep(
    screen: BaseActivity,
    private val topic: Topic,
    private val teacher: Teacher,
    listener: Listener,
    private val onFinished: () -> Unit,
) : ListeningStep(screen, listener) {
    private var turn: TeacherTurn? = null
    private var begun = false
    private var thinking = false
    private var breathing: android.animation.ValueAnimator? = null

    override val background = Palette.blue
    // Time to think while putting a sentence together.
    override val patience = 2800L

    private val title = screen.label(topic.title, 30, Palette.purple)
    private val bar = ProgressBar(screen, null, android.R.attr.progressBarStyleHorizontal)
    private val face = screen.picture(R.drawable.img_bunny, "Teacher Mimi")
    private val subtitle = screen.label("", 36)
    private val chinese = screen.label("", 28).apply { visibility = View.GONE }
    private val source = screen.label("", 18, Color.parseColor("#7A729C"))

    override val view: View = screen.column(
        title.size(MATCH, WRAP),
        bar.size(screen.u(360), WRAP),
        face.size(MATCH, 0, 1f),
        screen.frame(screen.column(subtitle.size(MATCH, WRAP), chinese.size(MATCH, WRAP)))
            .size(MATCH, WRAP, margin = screen.u(8)),
        screen.picture(topic.image, topic.title).size(screen.u(110), screen.u(110)),
        source.size(MATCH, WRAP),
        status.size(MATCH, WRAP),
        screen.row(
            screen.roundButton(R.drawable.img_speaker, "Hear it again", size = 76) { replay() },
            screen.symbolButton("■", "Stop talking", Palette.coral, 76) { quiet() },
            mic.size(screen.u(136), screen.u(136)),
            iSaidIt,
            screen.symbolButton("中", "中文幫助", Color.parseColor("#FFB020"), 76) { explain() },
            screen.symbolButton("Aa", "Show or hide the words", Palette.purple, 76) {
                screen.progress.subtitles = !screen.progress.subtitles
                showWords()
            },
        ),
    ).apply { setPadding(screen.u(12), 0, screen.u(12), screen.u(8)) }

    init {
        showWords()
    }

    override fun start() {
        when {
            !begun -> {
                begun = true
                think()
                teacher.start(::take)
            }
            // Back from a pause: a reply still on its way was cancelled with the screen.
            turn == null -> teacher.start(::take)
            else -> speak()
        }
    }

    private fun think() {
        thinking = true
        status.text = "Mimi is thinking…"
    }

    private fun take(next: TeacherTurn) {
        thinking = false
        finished = next.done
        turn = next
        bar.max = next.of
        bar.progress = next.step
        source.text = if (teacher.online) "AI teacher · online" else "Practice teacher · on this tablet"
        speak()
    }

    private fun speak() {
        val now = turn ?: return
        animate(listening = false)
        status.text = "Mimi is talking…"
        chinese.visibility = View.GONE
        iSaidIt.visibility = View.GONE
        val explain = now.explain && (now.zh ?: now.zhFirst) != null && screen.progress.chineseHelp
        screen.voice.sayTeacher(
            now.say,
            onWord = highlighter(subtitle, now.say.text),
            onDone = if (explain) null else ({ after(now) }),
        )
        if (!explain) return
        if (now.zh == null) {
            screen.voice.sayTeacher(now.zhFirst!!, chinese = true, onDone = { after(now) })
        } else {
            now.zhFirst?.let { screen.voice.sayTeacher(it, chinese = true) }
            sayChinese(now) { after(now) }
        }
    }

    private fun after(now: TeacherTurn) {
        status.text = ""
        when {
            now.done -> later(1200) { onFinished() }
            now.wait -> status.text = "Tap the microphone when you are ready."
            else -> {
                animate(listening = true)
                listen()
            }
        }
    }

    private fun sayChinese(now: TeacherTurn, then: () -> Unit) {
        val zh = now.zh ?: return then()
        chinese.visibility = View.VISIBLE
        screen.voice.sayTeacher(zh, chinese = true, onWord = highlighter(chinese, zh.text), onDone = then)
    }

    private fun showWords() {
        subtitle.visibility = if (screen.progress.subtitles) View.VISIBLE else View.INVISIBLE
    }

    private fun animate(listening: Boolean) {
        breathing?.cancel()
        face.scaleX = 1f
        face.scaleY = 1f
        if (listening) breathing = face.pulse() else face.bounce()
    }

    override fun onUnclear() = onHeard(UNCLEAR)

    override fun onHeard(guesses: List<String>) {
        animate(listening = false)
        think()
        teacher.hear(guesses, ::take)
    }

    private fun replay() {
        if (thinking) return
        stop()
        speak()
    }

    private fun quiet() {
        if (thinking) return
        stop()
        // Cutting the goodbye short still ends the lesson.
        if (finished) return onFinished()
        status.text = "Tap the microphone to talk."
    }

    private fun explain() {
        val now = turn ?: return
        if (thinking) return
        stop()
        sayChinese(now) { after(now) }
    }

    override fun selfReport() {
        stop()
        think()
        teacher.skip(::take)
    }

    override fun toggle() {
        if (!thinking) super.toggle()
    }

    override fun stop() {
        super.stop()
        breathing?.cancel()
        if (thinking) {
            teacher.cancel()
            turn = null
        }
    }
}
