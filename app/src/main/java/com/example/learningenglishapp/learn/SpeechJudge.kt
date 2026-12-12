package com.example.learningenglishapp.learn

/** How close what we heard is to what we hoped for. There is no "wrong". */
enum class Verdict { FULL, KEY, MISS }

/**
 * Lenient matching for a young non-native speaker. Speech recognisers struggle with
 * small voices, so we forgive the usual slips (l/r, th, v/w, plural s, homophones)
 * and look at every guess the recogniser offers.
 */
object SpeechJudge {
    private val contractions = mapOf(
        "i'm" to "i am", "it's" to "it is", "that's" to "that is", "what's" to "what is",
        "let's" to "let us", "don't" to "do not", "name's" to "name is",
    )

    private val sameSound = listOf(
        setOf("to", "two", "too", "2"), setOf("for", "four", "4"), setOf("sun", "son"),
        setOf("bee", "be", "b"), setOf("red", "read"), setOf("bye", "by", "buy"),
        setOf("five", "5"), setOf("six", "6"), setOf("mom", "mum", "mommy", "mama"),
        setOf("dad", "daddy", "papa"), setOf("hello", "hallo", "hi"),
    )

    fun tokens(text: String): List<String> =
        text.lowercase()
            .replace('’', '\'')
            .split(Regex("[^a-z0-9']+"))
            .filter { it.isNotEmpty() }
            .flatMap { (contractions[it] ?: it).split(' ') }

    fun similar(heard: String, wanted: String): Boolean {
        if (heard == wanted) return true
        if (sameSound.any { heard in it && wanted in it }) return true
        val a = singular(heard)
        val b = singular(wanted)
        if (a == b) return true
        if (a.length >= 3 && b.length >= 3 && fold(a) == fold(b)) return true
        // One letter off, but only in longer words so "cat" never becomes "car".
        return a.length >= 4 && b.length >= 4 && distance(a, b) <= 1
    }

    fun judge(
        heard: List<String>,
        targets: List<String>,
        keys: List<String>,
        anyAnswer: Boolean = false,
    ): Verdict {
        val guesses = heard.map(::tokens).filter { it.isNotEmpty() }
        if (guesses.isEmpty()) return Verdict.MISS
        if (guesses.any { g -> targets.any { containsInOrder(g, tokens(it)) } }) return Verdict.FULL
        if (anyAnswer) return Verdict.FULL
        if (guesses.any { g -> keys.any { containsInOrder(g, tokens(it)) } }) return Verdict.KEY
        return Verdict.MISS
    }

    /** True if every wanted word appears in [said], in order (extra words are fine). */
    private fun containsInOrder(said: List<String>, wanted: List<String>): Boolean {
        var next = 0
        for (word in said) if (next < wanted.size && similar(word, wanted[next])) next++
        return wanted.isNotEmpty() && next == wanted.size
    }

    private fun singular(w: String) = if (w.length > 3 && w.endsWith("s")) w.dropLast(1) else w

    private fun fold(w: String) = w.replace("th", "s").replace('v', 'w').replace('r', 'l')

    private fun distance(a: String, b: String): Int {
        var previous = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val row = IntArray(b.length + 1)
            row[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                row[j] = minOf(row[j - 1] + 1, previous[j] + 1, previous[j - 1] + cost)
            }
            previous = row
        }
        return previous[b.length]
    }
}
