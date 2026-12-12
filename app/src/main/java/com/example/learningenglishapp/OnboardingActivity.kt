package com.example.learningenglishapp

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.View
import com.example.learningenglishapp.content.Journey
import com.example.learningenglishapp.content.Lines
import com.example.learningenglishapp.learn.Maze
import com.example.learningenglishapp.ui.*

/**
 * First launch. A grown-up first decides about the microphone; then the child
 * meets Mimi, picks a friend and a map, in English and Mandarin in turn.
 */
class OnboardingActivity : BaseActivity() {
    private enum class Page { GATE, CONSENT, HELLO, BUDDY, MAP, READY }

    private var page = Page.GATE
    private var buddyId: String? = null
    private var themeId: String? = null

    override val countsAsLearning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page = Page.entries[savedInstanceState?.getInt("page") ?: 0]
        buddyId = savedInstanceState?.getString("buddy") ?: progress.buddyId
        themeId = savedInstanceState?.getString("theme") ?: progress.themeId
        // Someone who already answered does not need to be asked again.
        if (page < Page.HELLO && progress.voiceConsent != null) page = Page.HELLO
        build()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("page", page.ordinal)
        outState.putString("buddy", buddyId)
        outState.putString("theme", themeId)
    }

    override fun onResume() {
        super.onResume()
        speak()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        build()
    }

    private fun go(next: Page) {
        voice.stop()
        sounds.pop()
        page = next
        build()
        speak()
    }

    private fun lines() = when (page) {
        Page.GATE, Page.CONSENT -> emptyList()
        Page.HELLO -> Lines.welcome
        Page.BUDDY -> Lines.chooseFriend
        Page.MAP -> Lines.chooseMap
        Page.READY -> Lines.journey
    }

    /** One sentence in English, the same in Mandarin, then the next. */
    private fun speak() {
        lines().forEach { (english, chinese) ->
            voice.say(english)
            voice.sayChinese(chinese)
        }
    }

    private fun build() {
        when (page) {
            Page.GATE -> show(grownUpGate("Grown-ups first 請家長先設定") { passed ->
                if (passed) go(Page.CONSENT) else build()
            })
            Page.CONSENT -> show(consentNotice(::answered))
            else -> buildChildPage()
        }
    }

    private fun answered(agreed: Boolean) {
        progress.voiceConsent = agreed
        if (agreed && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        }
        go(Page.HELLO)
    }

    private fun buildChildPage() {
        val body: View = when (page) {
            Page.BUDDY -> buddyChoices()
            Page.MAP -> mapChoices()
            Page.READY -> MazeView(this, Maze.number(0), Journey.theme(themeId), Journey.buddy(buddyId), 0)
            else -> picture(R.drawable.img_bunny, "Mimi").apply { setOnClickListener { bounce(); voice.stop(); speak() } }
        }
        // The arrow appears once there is something to continue with.
        val ready = when (page) {
            Page.BUDDY -> buddyId != null
            Page.MAP -> themeId != null
            else -> true
        }
        val next = arrowButton(back = false, "Next", Palette.leaf, 120) {
            if (page == Page.READY) finishSetup() else go(Page.entries[page.ordinal + 1])
        }
        next.visibility = if (ready) View.VISIBLE else View.INVISIBLE
        val title = lines().joinToString("\n") { "${it.first}  ${it.second}" }
        val screen = column(
            label(title, 30).size(MATCH, WRAP, margin = u(8)),
            body.size(MATCH, 0, 1f, u(12)),
            next,
        )
        screen.setPadding(u(16), u(12), u(16), u(12))
        show(screen)
    }

    private fun buddyChoices(): View {
        val wide = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val cards = Journey.buddies.map { buddy ->
            choice(buddy.image, buddy.name, buddy.zh, buddy.id == buddyId, Color.WHITE) {
                buddyId = buddy.id
                voice.stop()
                sounds.pop()
                build()
                voice.say(Lines.name(buddy.name))
                voice.sayChinese(buddy.zh)
            }
        }
        val grid = column()
        cards.chunked(if (wide) 5 else 3).forEach { group ->
            val line = row()
            group.forEach { line.addView(it.size(0, u(280), 1f, u(8))) }
            grid.addView(line.size(MATCH, WRAP))
        }
        grid.gravity = android.view.Gravity.CENTER
        return grid
    }

    private fun mapChoices(): View {
        val wide = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val line = if (wide) row() else column()
        Journey.themes.forEach { theme ->
            val card = choice(theme.goal, theme.name, theme.zh, theme.id == themeId, Color.parseColor(theme.color)) {
                themeId = theme.id
                voice.stop()
                sounds.pop()
                build()
                voice.say(Lines.name(theme.name))
                voice.sayChinese(theme.zh)
            }
            line.addView(card.size(if (wide) 0 else MATCH, if (wide) u(340) else 0, 1f, u(10)))
        }
        line.gravity = android.view.Gravity.CENTER
        return line
    }

    private fun choice(image: Int, name: String, zh: String, selected: Boolean, color: Int, onTap: () -> Unit): View {
        val card = column(
            picture(image, name).size(MATCH, 0, 1f),
            label(if (selected) "✓ $name" else name, 28).size(MATCH, WRAP),
            label(zh, 24).size(MATCH, WRAP),
        )
        card.setPadding(u(12), u(16), u(12), u(8))
        card.tappable(if (selected) Palette.yellow else color, 36, onTap)
        return card
    }

    private fun finishSetup() {
        progress.buddyId = buddyId
        progress.themeId = themeId
        finish()
    }
}
