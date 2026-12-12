package com.example.learningenglishapp

import com.example.learningenglishapp.content.Chats
import com.example.learningenglishapp.content.Intent
import com.example.learningenglishapp.content.Lines
import com.example.learningenglishapp.content.Script
import com.example.learningenglishapp.content.Talks
import com.example.learningenglishapp.content.Words
import com.example.learningenglishapp.learn.Privacy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private val main = File("src/main")
private fun sources() = File(main, "java").walk().filter { it.extension == "kt" }.toList()

class PrivacyTest {
    @Test fun microphoneNeedsConsentPermissionAndOfflineRecognition() {
        assertTrue(Privacy.mayListen(consent = true, permission = true, onDevice = true))
        assertFalse(Privacy.mayListen(consent = null, permission = true, onDevice = true))
        assertFalse(Privacy.mayListen(consent = false, permission = true, onDevice = true))
        assertFalse(Privacy.mayListen(consent = true, permission = false, onDevice = true))
        assertFalse(Privacy.mayListen(consent = true, permission = true, onDevice = false))
    }

    @Test fun manifestKeepsDataOnTheTablet() {
        val manifest = File(main, "AndroidManifest.xml").readText()
        assertTrue("android:allowBackup=\"false\"" in manifest)
        assertTrue("@xml/network_security_config" in manifest)
        val network = File(main, "res/xml/network_security_config.xml").readText()
        assertTrue("<base-config cleartextTrafficPermitted=\"false\" />" in network)
    }

    /** One file talks to the network, and it has nothing to do with sound. */
    @Test fun onlyTheOnlineTeacherUsesTheNetwork() {
        val networked = sources().filter { "java.net." in it.readText() }.map { it.name }
        assertEquals(listOf("OnlineTeacher.kt"), networked)
        val code = sources().single { it.name == "OnlineTeacher.kt" }.readText()
        listOf("Audio", "android.speech", "Listener", "Log.").forEach { assertFalse(it, it in code) }
    }

    @Test fun nothingRecordsUploadsOrUsesACloudRecognizer() {
        val banned = listOf(
            "MediaRecorder", "AudioRecord", "okhttp", "WebView",
            "onBufferReceived(buffer: ByteArray?) {\n", "createSpeechRecognizer(",
        )
        sources().forEach { file ->
            val code = file.readText()
            banned.forEach { assertFalse("${file.name} uses $it", it in code) }
        }
    }

    @Test fun whatWasHeardIsNeverLogged() {
        sources().forEach { file ->
            file.readLines().filter { "Log." in it }.forEach { line ->
                assertFalse("${file.name}: $line", "\$guesses" in line || "\$partial" in line)
            }
        }
    }
}

class VoiceScriptTest {
    @Test fun otherTextIsNotPartOfTheScript() {
        assertFalse("Go to this website" in Script.english)
        assertFalse("隨便說一句話" in Script.chinese)
    }

    /** Spoken text must come from the content files, so it cannot be silently refused. */
    @Test fun noScreenSpeaksItsOwnSentences() {
        val literal = Regex("""voice\.say(Chinese)?\(\s*"""")
        sources().forEach { assertFalse(it.name, literal.containsMatchIn(it.readText())) }
    }

    @Test fun everyNewWordIsExplained() {
        Talks.all.flatMap { it.levels.first() }.forEach {
            val usage = it.usage!!
            assertTrue(usage.meaning in Script.english && usage.daily in Script.english)
            assertTrue(usage.meaningZh in Script.chinese && usage.dailyZh in Script.chinese)
        }
    }

    @Test fun everythingTheLessonsSayIsAllowed() {
        Words.all.forEach {
            assertTrue(it.phrase.trimEnd('.') in Script.english)
            assertTrue(Lines.wordAndPhrase(it.en, it.phrase) in Script.english)
            assertTrue(it.phraseZh in Script.chinese)
        }
        Talks.all.flatMap { it.levels.flatten() }.forEach {
            assertTrue(it.targets.first(), it.targets.first() in Script.english)
        }
    }
}

class ChatTest {
    @Test fun sayingAReplyPicksThatReply() {
        Chats.exchanges.forEach { exchange ->
            exchange.replies.forEach { assertEquals(it, exchange.match(listOf(it.say))) }
        }
    }

    @Test fun aChildCanAskForHelpOrAskBack() {
        assertTrue(Intent.HELP.saidIn(listOf("I don't know")))
        assertTrue(Intent.ASK_BACK.saidIn(listOf("I'm good and you")))
        assertTrue(Intent.ASK_BACK.saidIn(listOf("what about you")))
        assertTrue(Intent.AGAIN.saidIn(listOf("what")))
        assertFalse(Intent.BYE.saidIn(listOf("I like blue")))
    }

    @Test fun herOwnSentencesAreAnswersNotCommands() {
        assertFalse(Intent.HELP.saidIn(listOf("I want to help my mom")))
        assertFalse(Intent.BYE.saidIn(listOf("the bus can stop at my house")))
        assertFalse(Intent.AGAIN.saidIn(listOf("I know what I want to draw")))
        assertTrue(Intent.HELP.saidIn(listOf("um I don't know")))
        assertTrue(Intent.BYE.saidIn(listOf("bye bye Mimi")))
    }

    @Test fun aWordOrTwoIsNotYetASentence() {
        assertTrue(Chats.isShort(listOf("milk")))
        assertTrue(Chats.isShort(listOf("a hug")))
        assertFalse(Chats.isShort(listOf("I like trains")))
        assertFalse(Chats.isShort(listOf("I'm hungry")))
    }

    @Test fun oneWordAnswersAreRecast() {
        val milk = Chats.byId("today").exchanges[1].replies[1]
        assertTrue(milk.saidInFull(listOf("I had milk")))
        assertFalse(milk.saidInFull(listOf("milk")))
    }

    @Test fun oneWordIsEnoughAndNoiseIsIgnored() {
        val breakfast = Chats.byId("today").exchanges[1]
        assertEquals("I had milk.", breakfast.match(listOf("milk"))?.say)
        assertNull(breakfast.match(listOf("purple elephant")))
        assertNull(breakfast.match(emptyList()))
    }
}

class TraditionalChineseTest {
    /** Common characters that exist only in Simplified Chinese. */
    private val simplified = "这说长专进记录开关没话儿应该给让谢见几岁吗么个鸟猫鸡鸭车书气风筝龙门马鱼头饼" +
        "乐样欢会过还为来时对现难东园农场鸣电妈爷体视觉听读写习学词语声识请问饭苹纸张图画颜绿黄红蓝" +
        "麦处区设单练认亲爱轻软试点击热汉简连选钟间难开兴湾陆师许应麦吓袜"

    @Test fun allChineseIsTraditional() {
        sources().forEach { file ->
            val found = file.readText().filter { it in simplified }.toSet()
            assertTrue("${file.name} still has $found", found.isEmpty())
        }
    }
}
