package com.example.learningenglishapp.content

/** One step of her journey: either a story or a conversation level. */
data class Lesson(
    /** 1 is single words, 2 whole sentences, 3 answering questions. */
    val level: Int,
    val title: String,
    val story: String? = null,
    val topic: String? = null,
)

/**
 * The order she learns in, one maze step each. She never has to choose: new
 * words and new practice come in turn, and each level asks a bit more of her.
 */
object Curriculum {
    private fun story(level: Int, id: String) = Lesson(level, Stories.byId(id).title, story = id)
    private fun talk(level: Int, topic: String, title: String) = Lesson(level, title, topic = topic)

    val lessons: List<Lesson> = listOf(
        talk(1, "hello", "Hello Words"),
        story(1, "farm"),
        talk(1, "animals", "Animal Words"),
        story(1, "picnic"),
        talk(1, "food", "Food Words"),
        story(1, "toys"),
        talk(1, "feelings", "Feeling Words"),

        talk(2, "hello", "Hello Sentences"),
        story(2, "outside"),
        talk(2, "animals", "Animal Sentences"),
        story(2, "night"),
        talk(2, "food", "Food Sentences"),
        talk(2, "feelings", "Feeling Sentences"),

        talk(3, "hello", "Hello Questions"),
        talk(3, "animals", "Animal Questions"),
        talk(3, "food", "Food Questions"),
        talk(3, "feelings", "Feeling Questions"),
    )

    /** The lesson after [done] finished ones. After the last, the journey starts over. */
    fun next(done: Int): Lesson = lessons[done % lessons.size]
}
