package com.example.learningenglishapp.teacher

/**
 * What the teacher does next.
 *
 * @param say what she says, in English
 * @param zh the question in Taiwanese Mandarin, for the help button
 * @param explain say [zh] straight away because the child is stuck
 * @param done the lesson is over after this
 * @param wait she has been quiet for a while: let her tap the microphone when ready
 * @param step how far through the lesson, out of [of]
 * @param zhFirst Mandarin to say before [zh], e.g. "say it in English"
 */
data class TeacherTurn(
    val say: SafeText,
    val zh: SafeText?,
    val explain: Boolean = false,
    val done: Boolean = false,
    val wait: Boolean = false,
    val step: Int = 0,
    val of: Int = 1,
    val zhFirst: SafeText? = null,
)

/** Where the teacher's next words come from. Swap this to change the AI. */
interface Teacher {
    /** What was practised, for progress. Holds no sentences the child said. */
    val stats: LessonStats

    /** True while replies are written by the online AI. */
    val online: Boolean get() = false

    fun start(reply: (TeacherTurn) -> Unit)

    /** [heard] are the recogniser's guesses: empty for silence, [UNCLEAR] for speech with no words in it. */
    fun hear(heard: List<String>, reply: (TeacherTurn) -> Unit)

    /** She could not be heard and tapped "I said it", or wants to move on. */
    fun skip(reply: (TeacherTurn) -> Unit)

    /** Forget a reply that is still on its way. */
    fun cancel() {}
}

/** She said something, but no English words could be made of it. */
val UNCLEAR = listOf("")

/** Counts from one lesson. Only words and sentence patterns the lesson itself contains. */
class LessonStats {
    var answers = 0
        private set
    var wordsSpoken = 0
        private set
    val vocabulary = linkedSetOf<String>()
    val structures = linkedSetOf<String>()
    val trickyWords = linkedSetOf<String>()

    fun answered(words: List<String>, topic: Topic) {
        answers++
        wordsSpoken += words.size
        vocabulary += topic.words.filter { it in words }
    }

    val averageWords get() = if (answers == 0) 0f else wordsSpoken.toFloat() / answers
}
