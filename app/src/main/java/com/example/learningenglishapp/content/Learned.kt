package com.example.learningenglishapp.content

/**
 * What she has learned so far, for Review: the words of the stories and word
 * lessons she has finished, and the sentences she practised saying.
 */
object Learned {
    /** Something to look at and hear again. [lines] are said in turn; true means Mandarin. */
    data class Item(val en: String, val zh: String, val image: Int, val lines: List<Pair<String, Boolean>>)

    /** @param words picture words for the games; [turns] things to say again */
    data class All(val words: List<Word>, val items: List<Item>, val sentences: List<Turn>) {
        val isEmpty get() = items.isEmpty() && sentences.isEmpty()
    }

    fun of(journeySteps: Int, finishedStories: Set<String>, practisedWords: Set<String>): All {
        val done = Curriculum.lessons.take(journeySteps)
        val stories = done.mapNotNull { it.story } + finishedStories
        val words = (Stories.all.filter { it.id in stories }.flatMap { it.words } + practisedWords.sorted())
            .distinct().mapNotNull(Words::find)

        val turns = done.filter { it.topic != null }.flatMap { Talks.byId(it.topic!!).levels[it.level - 1] }
        val newWords = turns.filter { it.usage != null }
        val sentences = turns.filter { it.usage == null }

        val items = words.map { word ->
            val fact = Foods.facts[word.id]
            Item(
                word.en, word.zh, word.image,
                buildList {
                    add(Lines.wordAndPhrase(word.en, word.phrase) to false)
                    if (fact != null) {
                        add(fact.meaning to false)
                        add(fact.meaningZh to true)
                    }
                },
            )
        } + newWords.map { turn ->
            val usage = turn.usage!!
            Item(
                turn.targets.first(), turn.sayZh, turn.image,
                listOf(turn.targets.first() to false, usage.meaning to false, usage.meaningZh to true),
            )
        }
        return All(words, items.distinctBy { it.en.lowercase() }, sentences.distinctBy { it.example })
    }
}
