package com.example.learningenglishapp.steps

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.ScrollView
import android.widget.TextView
import com.example.learningenglishapp.R
import com.example.learningenglishapp.content.Chat
import com.example.learningenglishapp.content.Chats
import com.example.learningenglishapp.content.Exchange
import com.example.learningenglishapp.content.Intent
import com.example.learningenglishapp.content.Journey
import com.example.learningenglishapp.content.Reply
import com.example.learningenglishapp.speech.Listener
import com.example.learningenglishapp.ui.*

/**
 * A conversation with Mimi, shown as speech bubbles. The point is to get the
 * child talking, so any answer counts: the picture cards are only ideas. Like a
 * teacher, Mimi helps a word or two grow into a sentence, asks to hear more,
 * answers when asked back, and helps when she is stuck.
 *
 * Her words are only compared in memory. They are never shown, spoken or saved.
 */
class ChatStep(
    screen: BaseActivity,
    private val chat: Chat,
    listener: Listener,
    override val background: Int,
) : ListeningStep(screen, listener) {
    private var topic = 0
    private var current: Exchange = chat.exchanges.first()
    private var misses = 0

    /** Mimi has already asked her to say more about this question. */
    private var stretched = false
    private var started = false

    /** What happens once Mimi has finished talking; null while it is the child's turn. */
    private var pending: (() -> Unit)? = null
    private var lastZh = ""
    private var lastZhView: TextView? = null

    private val bubbles = screen.column()
    private val scroll = ScrollView(screen).apply { addView(bubbles) }
    private val hints = screen.row()

    override val withoutMicrophone = "Tap a picture to answer."

    // Time to think between words while she puts a sentence together.
    override val patience = 2800L

    override val view: View = screen.column(
        scroll.size(MATCH, 0, 1f),
        screen.label("Ideas, or say your own!", 22).size(MATCH, WRAP),
        hints.size(MATCH, screen.u(150)),
        status.size(MATCH, WRAP),
        screen.row(
            screen.roundButton(R.drawable.img_speaker, "Hear it again") { again() },
            mic.size(screen.u(150), screen.u(150)),
            screen.symbolButton("中", "中文幫助", Color.parseColor("#FFB020")) { inChinese() }.apply {
                visibility = if (screen.progress.chineseHelp) View.VISIBLE else View.GONE
            },
            screen.arrowButton(back = false, "Next question", Palette.purple) { skip() },
        ),
    ).apply {
        setPadding(screen.u(20), 0, screen.u(20), screen.u(8))
        // Keep scrolled-away bubbles from drawing over the buttons above.
        clipChildren = true
    }

    override fun start() {
        when {
            pending != null -> runPending()
            finished -> done()
            !started -> {
                started = true
                ask(current, opening = true)
            }
            else -> listen()
        }
    }

    // --- Mimi's side ---

    /** Adds Mimi's bubbles, says them in order, then does [then]. */
    private fun mimi(vararg lines: Pair<String, String>, then: () -> Unit) {
        pending = then
        lines.forEachIndexed { i, (english, chinese) ->
            val (englishView, chineseView) = bubble(english, chinese, hers = true)
            lastZh = chinese
            lastZhView = chineseView
            screen.sayAlong(englishView, english, onDone = if (i == lines.lastIndex) ({ runPending() }) else null)
        }
    }

    private fun runPending() {
        val next = pending ?: return
        pending = null
        next()
    }

    private fun ask(exchange: Exchange, opening: Boolean = false) {
        current = exchange
        misses = 0
        stretched = false
        showHints()
        val question = exchange.ask to exchange.askZh
        val lines = if (opening) arrayOf(question, Chats.anything) else arrayOf(question)
        mimi(*lines) { listen() }
    }

    private fun nextTopic() {
        topic++
        if (topic < chat.exchanges.size) ask(chat.exchanges[topic]) else sayGoodbye()
    }

    private fun sayGoodbye() {
        finished = true
        hints.removeAllViews()
        status.text = ""
        mimi(Chats.goodbye) { later(800) { done() } }
    }

    // --- the child's side ---

    override fun onHeard(guesses: List<String>) {
        if (guesses.isEmpty()) return quiet()
        if (Intent.HELP.saidIn(guesses)) return mimi(Chats.help) { listen() }
        val reply = current.match(guesses)
        when {
            reply != null -> answered(reply, guesses)
            Intent.BYE.saidIn(guesses) -> sayGoodbye()
            Intent.ASK_BACK.saidIn(guesses) -> mimi(current.mine to current.mineZh) { listen() }
            Intent.AGAIN.saidIn(guesses) -> mimi(current.ask to current.askZh) { listen() }
            else -> ownWords(guesses)
        }
    }

    /** Silence: ask once more, then wait for her rather than rushing on. */
    private fun quiet() {
        misses++
        if (misses == 1 && !stretched) {
            mimi(current.ask to current.askZh) { listen() }
        } else {
            status.text = "Tap the microphone, or tap a picture."
            if (misses <= 2) mimi(Chats.waiting) { }
        }
    }

    /** Something of her own. Praise it, and the first time help her say more. */
    private fun ownWords(heard: List<String>) {
        herTurn()
        if (stretched) return mimi(Chats.greatTalking) { nextTopic() }
        stretched = true
        misses = 0
        screen.sounds.ding()
        screen.progress.stars += 1
        if (Chats.isShort(heard)) {
            mimi(Chats.goodStart, current.frame) { listen() }
        } else {
            mimi(Chats.tellMore) { listen() }
        }
    }

    /** @param heard what the microphone made of it, or null if she tapped a picture */
    private fun answered(reply: Reply, heard: List<String>?) {
        // Her own sentence needs no correcting; a word or two (or a tap) gets a model.
        val model = heard == null || Chats.isShort(heard)
        if (model || reply.saidInFull(heard.orEmpty())) bubble(reply.say, reply.zh, hers = false) else herTurn()
        hints.removeAllViews()
        status.text = ""
        screen.sounds.ding()
        screen.progress.stars += 1
        if (heard != null) screen.progress.recordSpeaking(true)

        val lines = ArrayList<Pair<String, String>>()
        if (model && (heard == null || !reply.saidInFull(heard))) {
            lines += Chats.recast
            lines += reply.say to reply.zh
        }
        if (heard != null && Intent.ASK_BACK.saidIn(heard)) lines += current.mine to current.mineZh
        lines += reply.answer to reply.answerZh
        mimi(*lines.toTypedArray()) {
            val followUp = reply.followUp
            if (followUp != null) ask(followUp) else nextTopic()
        }
    }

    /** Marks that she spoke, without writing down words we may have misheard. */
    private fun herTurn() {
        bubble("🗣 ⭐", "", hers = false)
    }

    // --- buttons ---

    /** Tapping the microphone while Mimi talks lets the child jump in. */
    override fun toggle() {
        if (pending == null) return super.toggle()
        stop()
        runPending()
    }

    private fun again() {
        if (pending != null || finished) return
        stop()
        mimi(current.ask to current.askZh) { listen() }
    }

    private fun inChinese() {
        val label = lastZhView ?: return
        stop()
        screen.sayAlong(label, lastZh, chinese = true) { if (pending != null) runPending() else listen() }
    }

    private fun skip() {
        stop()
        when {
            finished -> done()
            pending != null -> runPending()
            else -> nextTopic()
        }
    }

    override fun selfReport() {
        stop()
        nextTopic()
    }

    // --- drawing ---

    private fun bubble(english: String, chinese: String, hers: Boolean): Pair<TextView, TextView> {
        val face = if (hers) R.drawable.img_bunny else Journey.buddy(screen.progress.buddyId).image
        val englishView = screen.label(english, 32).apply { gravity = Gravity.START }
        val chineseView = screen.label(chinese, 22).apply {
            gravity = Gravity.START
            if (chinese.isEmpty()) visibility = View.GONE
        }
        val text = screen.column(englishView, chineseView).apply {
            background = screen.shape(if (hers) Color.WHITE else Palette.green, 28)
            setPadding(screen.u(20), screen.u(8), screen.u(20), screen.u(10))
            gravity = Gravity.START
        }
        val picture = screen.picture(face).size(screen.u(64), screen.u(64), margin = screen.u(6))
        val line = if (hers) screen.row(picture, text.size(WRAP, WRAP)) else screen.row(text.size(WRAP, WRAP), picture)
        line.gravity = (if (hers) Gravity.START else Gravity.END) or Gravity.CENTER_VERTICAL
        bubbles.addView(line.size(MATCH, WRAP, margin = screen.u(4)))
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
        return englishView to chineseView
    }

    /** Picture ideas for what to say; tapping one answers too. */
    private fun showHints() {
        hints.removeAllViews()
        current.replies.take(3).forEach { reply ->
            val card = screen.row(
                screen.picture(reply.image, reply.say).size(screen.u(80), screen.u(80), margin = screen.u(6)),
                screen.column(
                    screen.label(reply.say, 24),
                    screen.label(reply.zh, 18),
                ).size(0, WRAP, 1f),
            )
            card.setPadding(screen.u(10), screen.u(6), screen.u(10), screen.u(6))
            card.tappable(Color.WHITE, 28) {
                if (!finished) {
                    // She may answer while Mimi is still talking.
                    pending = null
                    stop()
                    answered(reply, heard = null)
                }
            }
            hints.addView(card.size(0, MATCH, 1f, screen.u(8)))
        }
    }
}
