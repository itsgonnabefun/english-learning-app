package com.example.learningenglishapp.teacher

import com.example.learningenglishapp.learn.SpeechJudge

/**
 * Could this be an answer? The recogniser only knows English, so Mandarin or
 * babble comes out as unrelated English words. An answer counts when it has a
 * word of the kind the question asks for; anything else gets asked again, kindly.
 */
object Sense {
    private fun group(words: String) = words.split(" ").map(::stem).toSet()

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
            "apple banana orange strawberry grape mango watermelon peach pear fruit rice noodle bread milk water juice " +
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
                "saw ate drew feed take give ran swam sang slept played"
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
                "tree shirt dress pants shoe hat jacket coat umbrella raincoat sock tooth teeth hair hand face ear eye nose " +
                "mouth math english art class spoon gift magic"
        ),
    )

    private val small = setOf(
        "a", "an", "the", "it", "is", "i", "am", "my", "are", "and", "they", "me", "to", "of", "in", "at", "with",
        "you", "she", "he", "we", "that", "this", "so", "be", "do", "how", "much",
    )

    /** Questions that can rightly be answered with almost anything. */
    private val wideOpen = Regex("^(Why|How|Can you|What would|What did|What will|If you|What happens|What problem)")

    /** The words that could answer [question]. */
    private fun fitting(question: Question, topic: Topic): Set<String> {
        val own = (question.expected.orEmpty() + SpeechJudge.tokens(question.example))
            .map { stem(it.lowercase()) }.filter { it !in small }.toSet()
        val kind = if (wideOpen.containsMatchIn(question.ask)) kinds else kinds.filter { group -> own.any { it in group } }
        val topicWords = topic.words.map { stem(it) }
        return own + topicWords + kind.ifEmpty { kinds }.flatten()
    }

    /** Short words that are a whole answer only to a yes-or-no question. */
    private val yesNo = setOf("yes", "no", "yeah", "yep", "nope", "sure", "okay", "ok", "maybe")

    /** "dogs", "playing" and "dog", "play" are the same word here. */
    private fun stem(word: String) = when {
        word.length > 4 && word.endsWith("ing") -> word.dropLast(3)
        word.length > 3 && word.endsWith("s") && !word.endsWith("ss") -> word.dropLast(1)
        else -> word
    }

    fun makesSense(heard: List<String>, question: Question, topic: Topic): Boolean {
        // Only the likeliest guesses: far-down ones can contain almost anything.
        val guesses = heard.take(3).map(SpeechJudge::tokens).filter { it.isNotEmpty() }
        if (guesses.isEmpty()) return false
        // Any name is a good name.
        if (question.frame.startsWith("My name is") || question.frame.startsWith("I would call")) return true

        val here = fitting(question, topic)
        val askYesNo = Regex("^(Do|Does|Is|Are|Can|Would|Will|Did) ").containsMatchIn(question.ask)
        // "I like ..." said properly is English, whatever comes after it.
        val start = SpeechJudge.tokens(question.frame.substringBefore("{a}"))
        return guesses.any { words ->
            words.any { (stem(it) in here && it !in small) || (askYesNo && it in yesNo) } ||
                (start.size >= 2 && words.size > start.size && words.take(start.size) == start)
        }
    }
}
