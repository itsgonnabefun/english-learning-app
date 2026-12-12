package com.example.learningenglishapp

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ScrollView
import com.example.learningenglishapp.content.Lines
import com.example.learningenglishapp.content.Stickers
import com.example.learningenglishapp.learn.Privacy
import com.example.learningenglishapp.speech.Listener
import com.example.learningenglishapp.steps.TeacherStep
import com.example.learningenglishapp.teacher.*
import com.example.learningenglishapp.ui.*
import java.util.concurrent.Executors

/** The speaking teacher: choose an age, choose a topic, talk. */
class TeacherActivity : BaseActivity() {
    private val listener by lazy { Listener(this, progress) }
    private val network = Executors.newSingleThreadExecutor()

    private var level: Level? = null
    private var lesson: TeacherStep? = null
    private var resumed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        chooseLevel()
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        if (progress.timeIsUp || app.sessionOver) return finish()
        lesson?.start()
    }

    override fun onPause() {
        resumed = false
        lesson?.stop()
        super.onPause()
    }

    override fun onDestroy() {
        network.shutdownNow()
        super.onDestroy()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (lesson == null) level?.let(::chooseTopic) ?: chooseLevel()
    }

    private fun page(title: String, back: () -> Unit, body: View) {
        val bar = row(
            roundButton(R.drawable.img_house, "Back", size = 80) { back() },
            label(title, 40).size(0, WRAP, 1f),
            View(this).size(u(100), 1),
        )
        show(column(bar.size(MATCH, WRAP), body.size(MATCH, 0, 1f)).apply { setPadding(u(12), u(8), u(12), u(8)) })
    }

    private fun chooseLevel() {
        level = null
        lesson = null
        // After a lesson of long answers, the next level gets a star.
        val last = progress.teacherLevel
        val suggested = if (progress.teacherLastAverage >= 4f) (last + 1).coerceAtMost(3) else last
        val colors = listOf(Palette.green, Palette.yellow, Palette.pink)
        val faces = listOf(R.drawable.img_rabbit, R.drawable.img_panda, R.drawable.img_unicorn)
        val cards = Level.entries.mapIndexed { i, each ->
            column(
                picture(faces[i], each.label).size(MATCH, 0, 1f),
                label(if (each.number == suggested) "⭐ ${each.ages}" else each.ages, 44),
                label(each.label, 28),
            ).apply {
                setPadding(u(12), u(16), u(12), u(12))
                tappable(colors[i], 40) {
                    sounds.pop()
                    voice.stop()
                    progress.teacherLevel = each.number
                    chooseTopic(each)
                }
            }
        }
        val line = row()
        cards.forEach { line.addView(it.size(0, u(340), 1f, u(10))) }
        page("How old are you?", ::finish, line)
    }

    private fun chooseTopic(chosen: Level) {
        level = chosen
        lesson = null
        val columns = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 5 else 3
        val talked = progress.teacherSet("topics")
        val grid = column()
        Topics.all.chunked(columns).forEach { group ->
            val line = row()
            group.forEach { topic ->
                val card = column(
                    picture(topic.image, topic.title).size(MATCH, 0, 1f),
                    label(if (topic.id in talked) "⭐ ${topic.title}" else topic.title, 22).size(MATCH, WRAP),
                ).apply {
                    setPadding(u(10), u(12), u(10), u(8))
                    tappable(Color.WHITE, 28) { talk(topic, chosen) }
                }
                line.addView(card.size(0, u(200), 1f, u(8)))
            }
            repeat(columns - group.size) { line.addView(View(this).size(0, 1, 1f, u(8))) }
            grid.addView(line.size(MATCH, WRAP))
        }
        page("What shall we talk about?", ::chooseLevel, ScrollView(this).apply { addView(grid) })
    }

    /** The online teacher only if a parent set it up and agreed, else the one on the tablet. */
    private fun teacherFor(topic: Topic, chosen: Level): Teacher {
        val offline = OfflineTeacher(topic, chosen)
        if (!Privacy.mayUseOnlineTeacher(progress.onlineAgreed, progress.onlineUrl, progress.onlineToken)) return offline
        val config = OnlineTeacher.Config(progress.onlineUrl, progress.onlineToken)
        return OnlineTeacher(config, topic, chosen, offline, network, mainExecutorCompat())
    }

    private fun mainExecutorCompat() = java.util.concurrent.Executor { runOnUiThread(it) }

    private fun talk(topic: Topic, chosen: Level) {
        sounds.pop()
        voice.stop()
        val teacher = teacherFor(topic, chosen)
        val step = TeacherStep(this, topic, teacher, listener) { finishLesson(topic, chosen, teacher) }
        lesson = step
        val bar = row(
            roundButton(R.drawable.img_house, "Stop the lesson", size = 72) {
                step.stop()
                progress.recordTeacherLesson(topic.id, teacher.stats)
                chooseTopic(chosen)
            },
            View(this).size(0, 1, 1f),
        )
        show(column(bar.size(MATCH, WRAP), step.view.size(MATCH, 0, 1f)), step.background)
        if (resumed) step.start()
    }

    private fun finishLesson(topic: Topic, chosen: Level, teacher: Teacher) {
        lesson?.stop()
        lesson = null
        val stats = teacher.stats
        progress.recordTeacherLesson(topic.id, stats)
        // A lesson she answered in is a finished task.
        val number = if (stats.answers > 0) progress.earnSticker() else 0
        val trophy = Stickers.isTrophy(number)
        val reward = picture(if (number > 0) Stickers.icon(number) else R.drawable.img_party, "Your reward")
        val words = stats.vocabulary.joinToString("  ·  ")
        val body = column(
            reward.size(MATCH, 0, 1f, u(16)),
            label(if (trophy) "$number stickers!" else "You did it!", 64),
            label("You talked about ${topic.title}.", 32),
            label(if (words.isEmpty()) "You were brave!" else words, 32, Palette.purple),
            symbolButton("✓", "Finish", Palette.leaf, 130) { chooseTopic(chosen) },
        )
        page("Great talking!", { chooseTopic(chosen) }, body)
        if (trophy) {
            celebrateTrophy(reward)
            voice.say(Lines.TROPHY)
        } else {
            celebrate(big = true)
            reward.bounce()
            if (number > 0) voice.say(Lines.REWARD)
        }
    }
}
