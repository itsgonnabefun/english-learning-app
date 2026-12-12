package com.example.learningenglishapp.teacher

import com.example.learningenglishapp.learn.SpeechJudge
import com.example.learningenglishapp.learn.Verdict

/** The teaching rules: how to read an answer and what to correct. */
object Coach {
    private val helpPhrases = listOf("I do not know", "do not know", "no idea", "help", "I do not understand", "Chinese")
    private val againPhrases = listOf("again", "what", "pardon", "sorry", "say that again")
    private val byePhrases = listOf("bye", "goodbye", "bye bye", "stop", "finish")

    /** True if a short utterance is one of [phrases]; a long sentence is an answer, not a command. */
    private fun isCommand(heard: List<String>, phrases: List<String>) = phrases.any { phrase ->
        val most = SpeechJudge.tokens(phrase).size + 2
        SpeechJudge.judge(heard.filter { SpeechJudge.tokens(it).size <= most }, listOf(phrase), emptyList()) ==
            Verdict.FULL
    }

    fun wantsHelp(heard: List<String>) = isCommand(heard, helpPhrases)
    fun wantsAgain(heard: List<String>) = isCommand(heard, againPhrases)
    fun wantsToStop(heard: List<String>) = isCommand(heard, byePhrases)

    private val leadIns = Regex("^(um+ |uh+ |it is |it's |i am |i'm |i like |i have |a |an |the |my |some )+")

    /** The heart of a short answer: "um a dog" gives "dog". */
    fun core(answer: String): String =
        leadIns.replace(answer.lowercase().trim().trimEnd('.', '!', '?') + " ", "").trim()
            .ifEmpty { answer.lowercase().trim() }

    /** The practice sentence for [frame] with her answer in it. */
    fun sentence(frame: String, answer: String): String {
        val filled = frame.replace("{a}", core(answer))
        return filled.replaceFirstChar { it.uppercase() }
            .replace(Regex("\\b([Aa]) (?=[aeiou])"), "$1n ")
            .replace(Regex("\\b([Aa])n (?=[^aeiouAEIOU\\s])"), "$1 ")
            // "My name is tom" reads better as "Tom".
            .replace(Regex("(?<=My name is )\\w")) { it.value.uppercase() }
    }

    private val verbs = mapOf(
        "go" to "goes", "like" to "likes", "play" to "plays", "have" to "has", "eat" to "eats", "want" to "wants",
        "run" to "runs", "read" to "reads", "sleep" to "sleeps", "swim" to "swims", "love" to "loves",
    )
    private val pasts = mapOf(
        "goed" to "went", "eated" to "ate", "runned" to "ran", "drinked" to "drank", "swimmed" to "swam",
        "seed" to "saw", "buyed" to "bought",
    )
    private val thirdPerson = Regex("\\b(he|she|my mom|my dad) (${verbs.keys.joinToString("|")})\\b")

    /** A better way to say [answer], or null if no mistake we are sure about was found. */
    fun grammarFix(answer: String): String? {
        val lower = answer.lowercase().trim()
        var fixed = thirdPerson.replace(lower) { "${it.groupValues[1]} ${verbs.getValue(it.groupValues[2])}" }
        // "seed" is only a mistake right after "I".
        fixed = Regex("\\b(i|we|he|she) (${pasts.keys.joinToString("|")})\\b")
            .replace(fixed) { "${it.groupValues[1]} ${pasts.getValue(it.groupValues[2])}" }
        fixed = fixed.replace(Regex("\\ba (?=(apple|egg|orange|elephant|ant|umbrella)\\b)"), "an ")
        if (fixed == lower) return null
        return fixed.replace(Regex("\\bi\\b"), "I").replaceFirstChar { it.uppercase() } + "."
    }

    /**
     * A word of [target] that came out as a typical slip ("sank" for "thank"), or null.
     * Only when no guess heard the word properly: an unsure recogniser is not a mistake.
     */
    fun trickyWord(heard: List<String>, target: String): String? {
        val said = heard.flatMap { SpeechJudge.tokens(it) }.toSet()
        return SpeechJudge.tokens(target).firstOrNull { word ->
            word.length > 2 && word !in said && slips(word).any { it in said }
        }
    }

    private fun slips(word: String) = listOf("th" to "f", "th" to "s", "th" to "t", "th" to "d", "r" to "w", "r" to "l", "v" to "w", "l" to "w")
        .filter { it.first in word }
        .map { word.replaceFirst(it.first, it.second) }
}
