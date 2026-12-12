package com.example.learningenglishapp.learn

import android.content.Context
import com.example.learningenglishapp.teacher.LessonStats
import java.util.TimeZone

/** Everything we remember about her. Stored only on this tablet. */
class Progress(context: Context) {
    private val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)

    fun today(): Long {
        val now = System.currentTimeMillis()
        return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L
    }

    // --- words ---
    fun card(wordId: String): ReviewSchedule.Card {
        val parts = prefs.getString("word_$wordId", null)?.split(',') ?: return ReviewSchedule.Card()
        return ReviewSchedule.Card(parts[0].toInt(), parts[1].toLong())
    }

    fun cards(): Map<String, ReviewSchedule.Card> =
        prefs.all.keys.filter { it.startsWith("word_") }
            .map { it.removePrefix("word_") }
            .associateWith(::card)

    fun recordWord(wordId: String, remembered: Boolean) {
        val next = ReviewSchedule.answer(card(wordId), remembered, today())
        prefs.edit().putString("word_$wordId", "${next.box},${next.dueDay}").apply()
    }

    fun dueWords(limit: Int) = ReviewSchedule.due(cards(), today(), limit)

    // --- rewards ---
    var stars: Int
        get() = prefs.getInt("stars", 0)
        set(value) = prefs.edit().putInt("stars", value).apply()

    fun finishedStories(): Set<String> = prefs.getStringSet("stories", emptySet())!!.toSet()

    fun finishStory(id: String) = prefs.edit().putStringSet("stories", finishedStories() + id).apply()

    /** One for every finished task. Lessons done before stickers were counted still count. */
    val stickers: Int get() = prefs.getInt("stickers", journeySteps)

    /** Returns the new sticker's number. */
    fun earnSticker(): Int {
        val number = stickers + 1
        prefs.edit().putInt("stickers", number).apply()
        return number
    }

    // --- journey ---
    var buddyId: String?
        get() = prefs.getString("buddy", null)
        set(value) = prefs.edit().putString("buddy", value).apply()

    var themeId: String?
        get() = prefs.getString("theme", null)
        set(value) = prefs.edit().putString("theme", value).apply()

    /** Finished lessons; each one is a step in the maze. */
    var journeySteps: Int
        get() = prefs.getInt("journey", 0)
        set(value) = prefs.edit().putInt("journey", value).apply()

    /** How many of those steps she has watched her friend take. */
    var journeyShown: Int
        get() = prefs.getInt("journey_shown", 0)
        set(value) = prefs.edit().putInt("journey_shown", value).apply()

    // --- privacy ---
    /** Whether a parent agreed to use the microphone. Null until someone has been asked. */
    var voiceConsent: Boolean?
        get() = if (prefs.contains("voice_consent")) prefs.getBoolean("voice_consent", false) else null
        set(value) {
            val edit = prefs.edit()
            if (value == null) {
                edit.remove("voice_consent").remove("voice_consent_day")
            } else {
                edit.putBoolean("voice_consent", value).putLong("voice_consent_day", today())
            }
            edit.apply()
        }

    // --- speaking ---
    val speakingTries get() = prefs.getInt("tries", 0)
    val speakingUnderstood get() = prefs.getInt("understood", 0)

    fun recordSpeaking(understood: Boolean) = prefs.edit()
        .putInt("tries", speakingTries + 1)
        .putInt("understood", speakingUnderstood + if (understood) 1 else 0)
        .apply()

    // --- speaking teacher ---
    /** The level last chosen; 0 before the first lesson. */
    var teacherLevel: Int
        get() = prefs.getInt("teacher_level", 0)
        set(value) = prefs.edit().putInt("teacher_level", value).apply()

    val teacherLessons get() = prefs.getInt("teacher_lessons", 0)
    val teacherAnswers get() = prefs.getInt("teacher_answers", 0)
    val teacherWordsSpoken get() = prefs.getInt("teacher_words", 0)
    val teacherStreak get() = Streak.current(prefs.getLong("teacher_day", 0), prefs.getInt("teacher_streak", 0), today())
    fun teacherSet(name: String): Set<String> = prefs.getStringSet("teacher_$name", emptySet())!!.toSet()

    /** Average words per answer in her last lesson. */
    val teacherLastAverage get() = prefs.getFloat("teacher_average", 0f)

    /** Keeps counts and lesson vocabulary only, never what she said. */
    fun recordTeacherLesson(topicId: String, stats: LessonStats) {
        if (stats.answers == 0) return
        val day = today()
        fun add(name: String, more: Collection<String>) = teacherSet(name) + more
        prefs.edit()
            .putInt("teacher_lessons", teacherLessons + 1)
            .putInt("teacher_answers", teacherAnswers + stats.answers)
            .putInt("teacher_words", teacherWordsSpoken + stats.wordsSpoken)
            .putFloat("teacher_average", stats.averageWords)
            .putStringSet("teacher_topics", add("topics", listOf(topicId)))
            .putStringSet("teacher_vocabulary", add("vocabulary", stats.vocabulary))
            .putStringSet("teacher_structures", add("structures", stats.structures))
            .putStringSet("teacher_tricky", add("tricky", stats.trickyWords))
            .putInt("teacher_streak", Streak.after(prefs.getLong("teacher_day", 0), prefs.getInt("teacher_streak", 0), day))
            .putLong("teacher_day", day)
            .apply()
    }

    var subtitles: Boolean
        get() = prefs.getBoolean("subtitles", true)
        set(value) = prefs.edit().putBoolean("subtitles", value).apply()

    var onlineAgreed: Boolean
        get() = prefs.getBoolean("online_agreed", false)
        set(value) = prefs.edit().putBoolean("online_agreed", value).apply()

    var onlineUrl: String
        get() = prefs.getString("online_url", "")!!
        set(value) = prefs.edit().putString("online_url", value).apply()

    var onlineToken: String
        get() = prefs.getString("online_token", "")!!
        set(value) = prefs.edit().putString("online_token", value).apply()

    // --- time ---
    fun secondsOn(day: Long) = prefs.getInt("seconds_$day", 0)

    fun addSeconds(seconds: Int) {
        val day = today()
        prefs.edit().putInt("seconds_$day", secondsOn(day) + seconds).apply()
    }

    val timeIsUp get() = secondsLeftToday <= 0

    val secondsLeftToday get() = (limitMinutes + extraMinutesToday) * 60 - secondsOn(today())

    private val extraMinutesToday get() = prefs.getInt("extra_${today()}", 0)

    /** A parent lets her play a little longer today. */
    fun allowExtraMinutes(minutes: Int) {
        val used = secondsOn(today()) / 60
        prefs.edit().putInt("extra_${today()}", maxOf(0, used - limitMinutes) + minutes).apply()
    }

    // --- settings ---
    var limitMinutes: Int
        get() = prefs.getInt("limit", 40)
        set(value) = prefs.edit().putInt("limit", value).apply()

    var chineseHelp: Boolean
        get() = prefs.getBoolean("chinese", true)
        set(value) = prefs.edit().putBoolean("chinese", value).apply()

    var slowSpeech: Boolean
        get() = prefs.getBoolean("slow", true)
        set(value) = prefs.edit().putBoolean("slow", value).apply()

    var voiceName: String?
        get() = prefs.getString("voice", null)
        set(value) = prefs.edit().putString("voice", value).apply()

    /** Forgets learning history but keeps the parent's settings. */
    fun reset() {
        val edit = prefs.edit()
        prefs.all.keys
            .filter { it !in setOf("limit", "chinese", "slow", "voice", "subtitles", "online_agreed", "online_url", "online_token") }
            .forEach { edit.remove(it) }
        edit.apply()
    }
}
