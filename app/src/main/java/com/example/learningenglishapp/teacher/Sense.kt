package com.example.learningenglishapp.teacher

import com.example.learningenglishapp.learn.SpeechJudge

/**
 * Could this be an answer? The recogniser only knows English, so Mandarin or
 * babble comes out as unrelated English words. An answer counts when it has a
 * word of the kind the question asks for; anything else gets asked again, kindly.
 */
object Sense {
    private fun group(words: String) = words.split(" ").toSet()

    /** The kinds of things children talk about. Small words (the, is, you...) prove nothing. */
    private val kinds: List<Set<String>> = listOf(
        // colours and shapes
        group("red orange yellow green blue purple pink black white brown gold gray rainbow color circle square star heart"),
        // numbers
        group("one two three four five six seven eight nine ten eleven twelve twenty thirty zero hundred"),
        // people
        group("mom mommy mother dad daddy father sister brother grandma grandpa baby family friend teacher aunt uncle cousin parents"),
        // animals
        group(
            "dog puppy cat kitten fish rabbit bunny bird cow duck pig horse sheep chicken lion tiger bear elephant " +
                "monkey panda frog turtle snake butterfly dinosaur unicorn dragon whale shark penguin giraffe zebra mouse " +
                "hamster koala fox wolf deer dolphin bee ant animal pet"
        ),
        // food and drink
        group(
            "apple banana orange strawberry grape mango watermelon peach pear cherry berry pineapple guava papaya fruit rice noodle bread milk water juice " +
                "tea cake cookie candy pizza egg soup meat beef vegetable carrot tomato potato onion broccoli hamburger " +
                "sandwich chocolate ice cream dumpling fries sushi yogurt cheese fish chicken breakfast lunch dinner snack food"
        ),
        // feelings and describing
        group(
            "happy sad good great fine tired sleepy hungry thirsty angry scared excited fun funny cool nice kind cute " +
                "pretty beautiful big small little tall short long soft hard fast slow hot cold warm new old yummy favorite " +
                "best sweet strong smart brave love"
        ),
        // doing
        group(
            "play run jump swim sing dance draw paint read write eat drink sleep walk ride fly climb swing slide kick " +
                "throw catch cook clean wash brush help share hug visit watch learn study count build make buy go went see " +
                "saw ate drew feed take give ran swam sang slept played skate hike bake camp fish shop game"
        ),
        // places
        group(
            "school park zoo home house room bed bath kitchen garden forest sea beach mountain river lake pool library shop " +
                "store market supermarket bakery restaurant playground hospital city japan taiwan taipei america moon sky"
        ),
        // time and weather
        group(
            "sun rain rainy sunny cloudy windy snow weather summer winter spring fall morning afternoon evening night day " +
                "today tomorrow yesterday week weekend sunday monday saturday oclock"
        ),
        // things
        group(
            "ball car doll robot kite block balloon train plane airplane bus bike boat toy game book pencil pen bag desk " +
                "chair table window door phone computer music movie story piano soccer basketball baseball picture flower " +
                "tree tv television video lego puzzle sticker crayon clay scooter shirt dress pants shoe hat jacket coat umbrella raincoat sock tooth teeth hair hand face ear eye nose " +
                "mouth math english art class spoon gift magic"
        ),
    )

    private val small = setOf(
        "a", "an", "the", "it", "is", "i", "am", "my", "are", "and", "they", "me", "to", "of", "in", "at", "with",
        "you", "she", "he", "we", "that", "this", "so", "be", "do", "how", "much",
    )

    /** Questions that can rightly be answered with almost anything. */
    private val wideOpen = Regex("^(Why|How|Can you|What would|What did|What will|If you|What happens|What problem)")

    /** The word and what it may be a form of: "dancing" is "dance", "swimming" is "swim". */
    private fun forms(word: String): List<String> {
        val found = mutableListOf(word)
        if (word.length > 3 && word.endsWith("s")) found += word.dropLast(1)
        if (word.length > 4 && word.endsWith("es")) found += word.dropLast(2)
        if (word.length > 4 && word.endsWith("ies")) found += word.dropLast(3) + "y"
        for (ending in listOf("ing", "ed")) {
            if (word.length <= ending.length + 2 || !word.endsWith(ending)) continue
            val base = word.dropLast(ending.length)
            found += base
            found += base + "e"
            if (base.length > 2 && base.last() == base[base.lastIndex - 1]) found += base.dropLast(1)
        }
        return found
    }

    private const val PEOPLE = 2
    private const val ANIMALS = 3
    private const val DOING = 6

    /** The words that could answer [question]. */
    private fun fitting(question: Question, topic: Topic, again: Boolean): Set<String> {
        val own = (question.expected.orEmpty() + SpeechJudge.tokens(question.example))
            .flatMap { forms(it.lowercase()) }.filter { it !in small }.toSet()
        var kind = if (wideOpen.containsMatchIn(question.ask)) kinds
        else kinds.filter { group -> own.any { it in group } }.ifEmpty { kinds }
        // "I love my dog" answers "Who do you love?" too.
        if (question.ask.startsWith("Who")) kind = kind + listOf(kinds[PEOPLE], kinds[ANIMALS])
        // Asked a second time, any thing or describing word will do; verbs alone still prove nothing.
        if (again) kind = kind + kinds.filterIndexed { i, _ -> i != DOING }
        return own + topic.words + kind.flatten()
    }

    /** Short words that are a whole answer only to a yes-or-no question. */
    private val yesNo = setOf("yes", "no", "yeah", "yep", "nope", "sure", "okay", "ok", "maybe")

    /**
     * @param again she has already been asked again: be more forgiving, so a right
     * answer said unclearly is not turned down twice
     */
    fun makesSense(heard: List<String>, question: Question, topic: Topic, again: Boolean = false): Boolean {
        // Only the likeliest guesses at first: far-down ones can contain almost anything.
        val guesses = heard.take(if (again) 8 else 3).map(SpeechJudge::tokens).filter { it.isNotEmpty() }
        if (guesses.isEmpty()) return false
        // Any name is a good name.
        if (question.frame.startsWith("My name is") || question.frame.startsWith("I would call")) return true

        val here = fitting(question, topic, again)
        // Near misses are only forgiven against this question's and topic's own words.
        val close = (topic.words + question.expected.orEmpty() + SpeechJudge.tokens(question.example))
            .filter { it !in small }
        val askYesNo = Regex("^(Do|Does|Is|Are|Can|Would|Will|Did) ").containsMatchIn(question.ask)
        // "I like ..." said properly is English, whatever comes after it.
        val start = SpeechJudge.tokens(question.frame.substringBefore("{a}"))
        return guesses.any { words ->
            words.any { word ->
                (askYesNo && word in yesNo) || forms(word).any { it in here && it !in small } ||
                    // The usual slips of a small voice ("wabbit"), once she is trying again.
                    (again && word !in small && close.any { SpeechJudge.similar(word, it) })
            } || (start.size >= 2 && words.size > start.size && words.take(start.size) == start)
        }
    }
}
