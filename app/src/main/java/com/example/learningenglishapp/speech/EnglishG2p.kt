package com.example.learningenglishapp.speech

/**
 * Turns English text into the sound symbols PrimeTTS v2.1 was trained on. It does
 * the same as the English part of PrimeTTS's own Python front end, looking each
 * word up in a dictionary made from the same data.
 *
 * @param dictionary gives a word's sounds, e.g. "hello" -> "HH AH0 L OW1"
 */
class EnglishG2p(private val dictionary: (String) -> String?) {
    class Sounds(val ids: IntArray, val tones: IntArray, val langs: IntArray)

    /** Null if some word is not in the dictionary, so it must not be guessed at. */
    fun sounds(text: String): Sounds? {
        val ids = ArrayList<Int>()
        val tones = ArrayList<Int>()
        val langs = ArrayList<Int>()
        fun add(id: Int, tone: Int, lang: Int) {
            ids += id
            tones += tone
            langs += lang
        }

        val clean = spellNumbers(text.replace('’', '\''))
        var i = 0
        while (i < clean.length) {
            val c = clean[i]
            if (c.isAsciiLetter()) {
                var end = i
                while (end < clean.length && (clean[end].isAsciiLetter() || clean[end] == '\'')) end++
                val phones = lookUp(clean.substring(i, end).lowercase()) ?: return null
                for (phone in phones.split(' ')) {
                    val stress = phone.last().digitToIntOrNull()
                    val symbol = ARPABET.indexOf(if (stress == null) phone else phone.dropLast(1))
                    if (symbol >= 0) add(FIRST_ARPABET + symbol, stress ?: 0, ENGLISH)
                }
                add(SPACE, 0, ENGLISH)
                i = end
            } else {
                val mark = PUNCTUATION.indexOf(c)
                if (mark >= 0) add(FIRST_PUNCTUATION + mark, 0, OTHER)
                else if (c.isWhitespace() && ids.isNotEmpty() && ids.last() != SPACE) add(SPACE, 0, OTHER)
                i++
            }
        }
        return Sounds(ids.toIntArray(), tones.toIntArray(), langs.toIntArray())
    }

    private fun lookUp(word: String): String? {
        dictionary(word)?.let { return it }
        if (word.endsWith("'s")) {
            val base = lookUp(word.dropLast(2)) ?: return null
            return "$base ${dictionary("'s") ?: "Z"}"
        }
        val bare = word.trim('\'')
        return if (bare != word && bare.isNotEmpty()) lookUp(bare) else null
    }

    private fun Char.isAsciiLetter() = this in 'a'..'z' || this in 'A'..'Z'

    private fun spellNumbers(text: String) = Regex("\\d+").replace(text) { match ->
        val number = match.value.toIntOrNull()
        if (number != null && number <= 100) words(number)
        else match.value.map { words(it.digitToInt()) }.joinToString(" ")
    }

    private fun words(number: Int): String = when {
        number < 20 -> ONES[number]
        number == 100 -> "one hundred"
        number % 10 == 0 -> TENS[number / 10]
        else -> "${TENS[number / 10]} ${ONES[number % 10]}"
    }

    private companion object {
        // The model's symbol table: 4 special symbols, 37 zhuyin, then these.
        val ARPABET = ("AA AE AH AO AW AY B CH D DH EH ER EY F G HH IH IY JH K L M N NG OW OY P R S SH T TH " +
            "UH UW V W Y Z ZH").split(" ")
        const val SPACE = 3
        const val FIRST_ARPABET = 41
        const val PUNCTUATION = ",.?!…-'"
        val FIRST_PUNCTUATION = FIRST_ARPABET + ARPABET.size
        const val ENGLISH = 1
        const val OTHER = 0

        val ONES = ("zero one two three four five six seven eight nine ten eleven twelve thirteen fourteen " +
            "fifteen sixteen seventeen eighteen nineteen").split(" ")
        val TENS = "_ _ twenty thirty forty fifty sixty seventy eighty ninety".split(" ")
    }
}
