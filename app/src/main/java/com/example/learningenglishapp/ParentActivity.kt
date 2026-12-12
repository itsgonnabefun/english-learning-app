package com.example.learningenglishapp

import com.example.learningenglishapp.content.Lines
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.example.learningenglishapp.content.Curriculum
import com.example.learningenglishapp.content.Stories
import com.example.learningenglishapp.content.Words
import com.example.learningenglishapp.ui.*

/** Progress and settings, behind a sum a five-year-old cannot do yet. */
class ParentActivity : BaseActivity() {
    private var unlocked = false
    private var lastScroll: ScrollView? = null

    override val countsAsLearning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showGate()
    }

    override fun onResume() {
        super.onResume()
        if (unlocked) showDashboard()
    }

    private fun showGate() {
        show(grownUpGate("For grown-ups 家長專區") { passed ->
            if (passed) {
                unlocked = true
                showDashboard()
            } else {
                finish()
            }
        })
    }

    private fun showDashboard() {
        val page = column().apply { setPadding(u(32), u(16), u(32), u(48)) }
        fun add(view: View) = page.addView(view.size(MATCH, WRAP, margin = u(6)))
        fun heading(text: String) = add(left(text, 34))
        fun line(text: String) = add(left(text, 24))
        fun button(text: String, onTap: () -> Unit) = add(
            label(text, 24).apply {
                setPadding(u(16), u(18), u(16), u(18))
                tappable(Color.WHITE, 24, onTap)
            }
        )

        button("← Back 返回") { finish() }

        heading("Settings 設定")
        button("Daily limit 每日上限: ${progress.limitMinutes} min") {
            val choices = listOf(20, 30, 40, 60)
            progress.limitMinutes = choices[(choices.indexOf(progress.limitMinutes) + 1) % choices.size]
            showDashboard()
        }
        if (progress.timeIsUp) {
            button("Allow 10 more minutes today 今天再玩 10 分鐘") {
                progress.allowExtraMinutes(10)
                finish()
            }
        }
        button("Mandarin help in lessons 課程中文輔助: ${if (progress.chineseHelp) "On 開" else "Off 關"}") {
            progress.chineseHelp = !progress.chineseHelp
            showDashboard()
        }
        button("Hear the Mandarin voice 試聽中文語音") {
            voice.stop()
            voice.sayChinese(Lines.VOICE_SAMPLE_ZH)
        }
        button("Speaking speed 說話速度: ${if (progress.slowSpeech) "Slow 慢" else "Normal 正常"}") {
            progress.slowSpeech = !progress.slowSpeech
            showDashboard()
        }
        val voices = voice.englishVoices()
        val chosen = voices.indexOfFirst { it.name == progress.voiceName }.coerceAtLeast(0)
        val which = if (voices.isEmpty()) "default" else "${chosen + 1} of ${voices.size}"
        button("Teacher voice 老師聲音: $which — tap to try the next") {
            if (voices.isNotEmpty()) {
                progress.voiceName = voices[(chosen + 1) % voices.size].name
                voice.stop()
                voice.say(Lines.VOICE_SAMPLE)
                showDashboard()
            }
        }

        val consent = progress.voiceConsent == true
        button("Parent consent for microphone 麥克風家長同意: ${if (consent) "Given 已同意" else "Not given 未同意"}") {
            if (consent) {
                progress.voiceConsent = false
                showDashboard()
            } else {
                show(consentNotice { agreed ->
                    progress.voiceConsent = agreed
                    if (agreed && !microphoneAllowed()) requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
                    showDashboard()
                })
            }
        }
        val permission = if (microphoneAllowed()) "Allowed 已允許" else "Off 未開啟"
        button("Android microphone permission 麥克風權限: $permission") {
            if (microphoneAllowed()) openAppSettings() else requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        }
        button("Erase all records 清除所有紀錄") {
            AlertDialog.Builder(this)
                .setMessage("Erase all stars, stickers and word history?\n確定要清除所有學習紀錄嗎？")
                .setPositiveButton("Erase 清除") { _, _ ->
                    progress.reset()
                    showDashboard()
                }
                .setNegativeButton("Cancel 取消", null)
                .show()
        }

        heading("Progress 學習進度")
        val cards = progress.cards()
        val today = progress.today()
        line("Time today: ${progress.secondsOn(today) / 60} min")
        line("Last 7 days: " + (6 downTo 0).joinToString("  ") { "${progress.secondsOn(today - it) / 60}" } + "  (min)")
        line("Stars: ${progress.stars}    Stories finished: ${progress.finishedStories().size}/${Stories.all.size}")
        line("Words practised: ${cards.size}/${Words.all.size}")
        line("Journey 學習旅程: ${progress.journeySteps} lessons finished, next is step " +
            "${progress.journeySteps % Curriculum.lessons.size + 1} of ${Curriculum.lessons.size}")
        line("Speaking: understood ${progress.speakingUnderstood} of ${progress.speakingTries} tries")
        val strong = cards.filterValues { it.box >= 3 }.keys.sorted()
        val weak = cards.filterValues { it.box <= 1 }.keys.sorted()
        line("Knows well 已掌握: ${strong.joinToString().ifEmpty { "—" }}")
        line("Still learning 學習中: ${weak.joinToString().ifEmpty { "—" }}")

        heading("Credits")
        line("Pictures: Microsoft Fluent Emoji (MIT). Font: Fredoka (SIL Open Font License).")
        line("Mandarin voice 中文語音: PrimeTTS v2 (Apache-2.0). AI-generated 由 AI 合成.")

        val previous = lastScroll?.scrollY ?: 0
        val scroll = ScrollView(this).apply { addView(page) }
        lastScroll = scroll
        show(scroll)
        scroll.post { scroll.scrollTo(0, previous) }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // Refused, or Android no longer asks: the switch is in the system settings.
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_DENIED) openAppSettings()
    }

    private fun microphoneAllowed() =
        checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    private fun openAppSettings() = startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
    )

    private fun left(text: String, size: Int): TextView =
        label(text, size).apply { gravity = Gravity.START }
}
