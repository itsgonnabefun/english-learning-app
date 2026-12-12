package com.example.learningenglishapp.content

import com.example.learningenglishapp.teacher.OfflineTeacher
import com.example.learningenglishapp.teacher.Topics as TeacherTopics

/** The complete list of sentences the voice is allowed to speak. */
object Script {
    private val talkTurns get() = Talks.all.flatMap { it.levels.flatten() }
    private val exchanges get() = Chats.exchanges
    private val onboarding get() = with(Lines) { welcome + chooseFriend + chooseMap + journey }

    val english: Set<String> by lazy {
        buildSet {
            with(Lines) {
                onboarding.forEach { add(it.first) }
                addAll(
                    listOf(
                        I_AM_MIMI, REST, BREAK, ASK_TIME, NOT_TODAY, GREET, CHAT, STICKERS,
                        MAP_END, MAP_STEP, REMEMBER, LISTEN_AND_TAP, CHAT_HELLO, DRAG, REWARD,
                        TRY_SAYING, WHOLE_SENTENCE, GOOD_TALKING, NICE_TRY, YES, 
                        VOICE_SAMPLE,
                    )
                )
                places.forEach { add(welcomeTo(it)) }
                Curriculum.lessons.forEach { add(nextStep(it.title)) }
                (5..20 step 5).forEach { add(startTime(it)) }
                Journey.buddies.forEach { add(name(it.name)) }
                Journey.themes.forEach { add(name(it.name)) }
                listOf("Mimi", "basket", "gift").forEach { add(name(it)) }
                Words.all.forEach { word ->
                    add(word.en)
                    add(name(word.en))
                    add(word.phrase)
                    add(word.phrase.trimEnd('.'))
                    add(whereIs(word.en))
                    add(spell(word.en))
                    add(wordAndPhrase(word.en, word.phrase))
                    Words.all.forEach { other -> add(findIt(word.en, other.en)) }
                }
                ('a'..'z').forEach {
                    add(it.uppercase())
                    add(lookFor(it))
                }
                Stories.all.forEach { story ->
                    add(story.title)
                    add(readFor(story.title))
                    story.pages.forEach { add(it.text) }
                }
            }
            talkTurns.forEach {
                addAll(listOf(it.ask, it.praise, it.example, it.targets.first()))
                it.usage?.let { usage -> addAll(listOf(usage.meaning, usage.daily)) }
            }
            Foods.facts.values.forEach { addAll(listOf(it.meaning, it.daily)) }
            Chats.phrases.forEach { add(it.first) }
            exchanges.forEach { exchange ->
                addAll(listOf(exchange.ask, exchange.mine, exchange.frame.first))
                exchange.replies.forEach { addAll(listOf(it.say, it.answer)) }
            }
        }
    }

    val chinese: Set<String> by lazy {
        buildSet {
            onboarding.forEach { add(it.second) }
            addAll(listOf(Lines.DRAG_ZH, Lines.VOICE_SAMPLE_ZH))
            Words.all.forEach {
                add(Lines.findItZh(it.zh))
                add(it.phraseZh)
            }
            Journey.buddies.forEach { add(it.zh) }
            Journey.themes.forEach { add(it.zh) }
            Stories.all.forEach { story -> story.pages.forEach { add(it.zh) } }
            talkTurns.forEach {
                addAll(listOf(it.askZh, it.exampleZh))
                it.vocabZh?.let(::add)
                it.usage?.let { usage -> addAll(listOf(usage.meaningZh, usage.dailyZh)) }
            }
            Foods.facts.values.forEach { addAll(listOf(it.meaningZh, it.dailyZh)) }
            Chats.phrases.forEach { add(it.second) }
            // The speaking teacher's fixed lines, so they are recorded too.
            TeacherTopics.all.forEach { topic -> topic.levels.flatten().forEach { add(it.zh) } }
            add(OfflineTeacher.GOODBYE_ZH)
            add(OfflineTeacher.IN_ENGLISH_ZH)
            addAll(listOf(OfflineTeacher.QUIET_ZH, OfflineTeacher.TRY_AGAIN_ZH, OfflineTeacher.REPEAT_ZH))
            exchanges.forEach { exchange ->
                addAll(listOf(exchange.askZh, exchange.mineZh, exchange.frame.second))
                exchange.replies.forEach { addAll(listOf(it.zh, it.answerZh)) }
            }
        }
    }

    /** The Mandarin that needs a recording: [chinese] without the English words in it. */
    val recorded: Set<String> by lazy {
        chinese.flatMap { ChineseClips.segments(it) }.filter { !it.english }.map { it.text }.toSet()
    }
}
