package com.example.learningenglishapp

import com.example.learningenglishapp.content.Lines
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.example.learningenglishapp.content.Curriculum
import com.example.learningenglishapp.content.Stories
import com.example.learningenglishapp.content.Words
import com.example.learningenglishapp.learn.Privacy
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

        button("Teacher subtitles 老師字幕: ${if (progress.subtitles) "On 開" else "Off 關"}") {
            progress.subtitles = !progress.subtitles
            showDashboard()
        }
        button("Online AI teacher 線上 AI 老師: ${if (progress.onlineAgreed) "On 開" else "Off 關"}") {
            if (progress.onlineAgreed) {
                progress.onlineAgreed = false
                showDashboard()
            } else {
                setUpOnlineTeacher()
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

        heading("Speaking teacher 口說老師")
        line("Lessons: ${progress.teacherLessons}    Days in a row 連續天數: ${progress.teacherStreak}")
        line("Times she spoke 開口次數: ${progress.teacherAnswers}")
        val perAnswer = if (progress.teacherAnswers == 0) 0f else progress.teacherWordsSpoken.toFloat() / progress.teacherAnswers
        line("Words per answer 平均每次字數: ${"%.1f".format(perAnswer)} (last lesson ${"%.1f".format(progress.teacherLastAverage)})")
        fun listed(name: String) = progress.teacherSet(name).sorted().joinToString().ifEmpty { "—" }
        line("Topics 主題: ${listed("topics")}")
        line("Words used 用過的單字: ${listed("vocabulary")}")
        line("Sentences practised 練過的句型: ${listed("structures").replace("{a}", "…")}")
        line("Sounds to practise 需要多練的字: ${listed("tricky")}")

        heading("Credits")
        line("Pictures: Microsoft Fluent Emoji (MIT). Font: Fredoka (SIL Open Font License).")
        line("Mandarin voice 中文語音: PrimeTTS v2 and v2.1 (Apache-2.0), also the speaking teacher's English; CMU Pronouncing Dictionary; ONNX Runtime (MIT). AI-generated 由 AI 合成.")

        val previous = lastScroll?.scrollY ?: 0
        val scroll = ScrollView(this).apply { addView(page) }
        lastScroll = scroll
        show(scroll)
        scroll.post { scroll.scrollTo(0, previous) }
    }

    /** The address and code of your own server, and agreement to send her words to it. */
    private fun setUpOnlineTeacher() {
        fun field(hint: String, value: String) = EditText(this).apply {
            this.hint = hint
            setText(value)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
        }
        val url = field("https://your-server.example", progress.onlineUrl)
        val code = field("Access code 存取碼", progress.onlineToken)
        val form = column(url.size(MATCH, WRAP), code.size(MATCH, WRAP)).apply { setPadding(u(24), 0, u(24), 0) }
        val dialog = AlertDialog.Builder(this)
            .setTitle("Online AI teacher 線上 AI 老師")
            .setMessage(
                "What your child says is turned into text on this tablet. With this on, that text is sent " +
                    "to your server, which asks Anthropic's Claude for the teacher's reply. Her voice is never sent. " +
                    "Names, numbers and addresses are filtered out where the app notices them, but it can miss some. " +
                    "You agree as her parent or guardian.\n\n" +
                    "孩子說的話會在平板上轉成文字。開啟後，這些文字會傳到您的伺服器，再由 Anthropic 的 Claude 產生老師的回覆。" +
                    "聲音不會傳出。App 會盡量濾掉姓名、號碼和地址，但可能有遺漏。按下同意代表您是孩子的家長或監護人。"
            )
            .setView(form)
            .setPositiveButton("I agree 同意", null)
            .setNegativeButton("Cancel 取消", null)
            .create()
        dialog.setOnShowListener {
            // Stays open until the address and code can be used.
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val address = url.text.toString().trim()
                val token = code.text.toString().trim()
                if (!Privacy.mayUseOnlineTeacher(true, address, token)) {
                    url.error = "An https:// address and the access code are needed"
                    return@setOnClickListener
                }
                progress.onlineUrl = address
                progress.onlineToken = token
                progress.onlineAgreed = true
                dialog.dismiss()
                showDashboard()
            }
        }
        dialog.show()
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
