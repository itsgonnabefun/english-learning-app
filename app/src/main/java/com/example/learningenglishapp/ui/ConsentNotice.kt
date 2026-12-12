package com.example.learningenglishapp.ui

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.ScrollView

private val POINTS = listOf(
    "The microphone is used only while your child is practising speaking and the big microphone button is pulsing." to
        "只有在孩子練習口說、而且大麥克風按鈕閃動時，才會使用麥克風。",
    "Speech is recognised on this tablet by Android's offline recognizer. The app never records audio, never saves what was said and never sends your child's voice anywhere. Only if you turn on the online AI teacher in the grown-ups page are the words, as text, sent to your own server." to
        "語音由本機的 Android 離線辨識功能處理。本 App 不會錄音、不會儲存孩子說的話，也絕不傳送孩子的聲音。只有在您到家長專區開啟「線上 AI 老師」後，才會把辨識出的文字傳到您自己的伺服器。",
    "Only learning progress (stars, stickers, words and time) is kept, on this tablet only, with no cloud backup." to
        "只有學習紀錄（星星、貼紙、單字與時間）會存在這台平板上，不會備份到雲端。",
    "You can turn the microphone off or erase all records at any time in the grown-ups page (tap the gear)." to
        "您可以隨時在家長專區（點一下齒輪）關閉麥克風或清除所有紀錄。",
)

/** What a parent reads before the microphone may be used. */
fun BaseActivity.consentNotice(onAnswer: (agreed: Boolean) -> Unit): View {
    val page = column().apply { setPadding(u(32), u(12), u(32), u(24)) }
    fun add(view: View) = page.addView(view.size(MATCH, WRAP, margin = u(6)))
    add(label("May your child use the microphone?\n可以讓孩子使用麥克風嗎？", 32))
    POINTS.forEach { (english, chinese) ->
        add(label("• $english\n   $chinese", 20).apply { gravity = Gravity.START })
    }
    fun choice(text: String, color: Int, textColor: Int, agreed: Boolean) = add(
        label(text, 24, textColor).apply {
            setPadding(u(16), u(16), u(16), u(16))
            tappable(color, 28) { onAnswer(agreed) }
        }
    )
    choice("I am the parent or guardian, and I agree\n我是家長／監護人，我同意", Palette.leaf, Color.WHITE, true)
    choice("Continue without the microphone\n不使用麥克風，繼續", Color.WHITE, Palette.ink, false)
    return ScrollView(this).apply { addView(page) }
}
