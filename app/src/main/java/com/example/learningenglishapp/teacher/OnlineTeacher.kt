package com.example.learningenglishapp.teacher

import com.example.learningenglishapp.learn.SpeechJudge
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.util.concurrent.Executor

/**
 * The AI teacher: your own server (see server/teacher_server.py) writes each reply.
 *
 * This is the only file in the app that uses the network, and only text goes
 * through it, never sound. Silence, private details and "bye" are handled on the
 * tablet and send nothing. If the server cannot be used, [offline] carries on the
 * lesson.
 *
 * @param background runs the request off the screen's thread
 * @param main brings the answer back to the screen's thread
 */
class OnlineTeacher(
    private val config: Config,
    private val topic: Topic,
    private val level: Level,
    private val offline: OfflineTeacher,
    private val background: Executor,
    private val main: Executor,
    private val send: (Config, JSONObject) -> JSONObject = ::post,
) : Teacher {
    data class Config(val url: String, val token: String)

    /** Shared with [offline], so nothing is lost if it takes over. */
    override val stats = offline.stats
    override var online = true
        private set

    /** Who said what, names removed. Kept in memory for this lesson only. */
    private val history = ArrayList<Pair<String, String>>()
    private var turns = 0
    @Volatile private var generation = 0

    override fun start(reply: (TeacherTurn) -> Unit) = ask(null, emptyList(), reply)

    override fun hear(heard: List<String>, reply: (TeacherTurn) -> Unit) {
        if (!online) return offline.hear(heard, reply)
        if (heard.isEmpty()) return reply(quiet())
        silences = 0
        if (PersonalInfo.isPrivate(heard)) return reply(local("Let's keep that private. $lastSaid"))
        if (Coach.wantsToStop(heard)) {
            return reply(local("Great talking today! See you next time!", done = true))
        }
        if (Coach.wantsAgain(heard) && last != null) return reply(last!!)
        if (heard == UNCLEAR) {
            val again = local("I didn't understand. Can you say it in English?")
            return reply(again.copy(explain = true, zhFirst = SafeText.check(OfflineTeacher.IN_ENGLISH_ZH)))
        }
        val askedName = history.lastOrNull { it.first == TEACHER }?.second?.contains("your name", true) == true
        stats.answered(SpeechJudge.tokens(heard.first()), topic)
        ask(PersonalInfo.withoutName(heard.first(), askedName), heard.drop(1).take(3), reply)
    }

    override fun skip(reply: (TeacherTurn) -> Unit) =
        if (online) ask("(skip)", emptyList(), reply) else offline.skip(reply)

    private var silences = 0
    private var last: TeacherTurn? = null
    private val lastSaid get() = last?.say?.text.orEmpty()

    private fun quiet(): TeacherTurn =
        when (++silences) {
            1 -> local("Take your time. I will say it again. $lastSaid")
                .copy(explain = true, zhFirst = SafeText.check(OfflineTeacher.QUIET_ZH))
            2 -> local("Take your time. $lastSaid")
            else -> local("Tap the microphone when you are ready.", wait = true)
        }

    /** A line made on the tablet. The help button still explains the last question. */
    private fun local(say: String, done: Boolean = false, wait: Boolean = false) =
        TeacherTurn(SafeText.orPraise(say), last?.zh, done = done, wait = wait, step = turns, of = level.onlineTurns)

    override fun cancel() {
        generation++
    }

    private fun ask(said: String?, alsoHeard: List<String>, reply: (TeacherTurn) -> Unit) {
        if (said != null) history += CHILD to said
        val request = JSONObject()
            .put("topic", topic.title)
            .put("words", JSONArray(topic.words))
            .put("level", level.number)
            .put("turn", turns)
            .put("max_turns", level.onlineTurns)
            .put("history", JSONArray(history.map { JSONObject().put("who", it.first).put("text", it.second) }))
            .put("also_heard", JSONArray(alsoHeard.map { PersonalInfo.withoutName(it, false) }))
        val wanted = ++generation
        background.execute {
            val turn = runCatching { read(send(config, request)) }.getOrNull()
            main.execute {
                if (wanted != generation) return@execute
                if (turn == null) return@execute giveUp(reply)
                turns++
                history += TEACHER to turn.say.text
                last = turn
                reply(turn)
            }
        }
    }

    /** Null if the reply must not be spoken. */
    private fun read(json: JSONObject): TeacherTurn? {
        val say = SafeText.check(json.getString("say")) ?: return null
        val tricky = json.optString("tricky_word")
        if (tricky in topic.words) stats.trickyWords += tricky
        return TeacherTurn(
            say, SafeText.check(json.optString("zh")),
            explain = json.optBoolean("explain"),
            done = json.optBoolean("done") || turns + 1 >= level.onlineTurns,
            step = turns + 1,
            of = level.onlineTurns,
        )
    }

    private fun giveUp(reply: (TeacherTurn) -> Unit) {
        online = false
        if (turns == 0) offline.start(reply) else offline.resume(reply)
    }

    companion object {
        private const val TEACHER = "teacher"
        private const val CHILD = "child"

        /** Encrypted addresses only, except the tablet itself (for testing over USB). */
        fun isAllowedUrl(url: String): Boolean {
            val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return false
            val host = uri.host ?: return false
            return uri.scheme == "https" || (uri.scheme == "http" && (host == "127.0.0.1" || host == "localhost"))
        }

        private fun post(config: Config, body: JSONObject): JSONObject {
            require(isAllowedUrl(config.url))
            val connection = URI(config.url.trim().trimEnd('/') + "/turn").toURL().openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 5_000
                connection.readTimeout = 20_000
                connection.instanceFollowRedirects = false
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.setRequestProperty("Authorization", "Bearer ${config.token.trim()}")
                connection.doOutput = true
                connection.outputStream.use { it.write(body.toString().toByteArray()) }
                check(connection.responseCode == 200)
                return JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            } finally {
                connection.disconnect()
            }
        }
    }
}
