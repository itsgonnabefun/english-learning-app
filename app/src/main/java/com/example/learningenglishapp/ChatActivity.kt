package com.example.learningenglishapp

import android.graphics.Color
import com.example.learningenglishapp.content.Chats
import com.example.learningenglishapp.content.Lines
import com.example.learningenglishapp.steps.*

/** An everyday conversation with Mimi. */
class ChatActivity : StepsActivity() {

    override fun buildSteps(): List<Step> {
        val chat = Chats.byId(intent.getStringExtra(CHAT)!!)
        val color = Color.parseColor(chat.color)
        return buildList {
            add(IntroStep(this@ChatActivity, R.drawable.img_bunny, Lines.CHAT_PLACE, Lines.CHAT_HELLO, color))
            add(ChatStep(this@ChatActivity, chat, listener, color))
            add(RewardStep(this@ChatActivity, chat.icon) { progress.journeySteps++ })
        }
    }

    companion object {
        const val CHAT = "chat"
    }
}
