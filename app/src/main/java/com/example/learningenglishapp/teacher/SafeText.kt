package com.example.learningenglishapp.teacher

/**
 * Text the teacher may say although it is not written in the app's script.
 * The only way to make one is [check], so nothing unchecked can be spoken.
 */
class SafeText private constructor(val text: String) {
    override fun toString() = text

    companion object {
        private const val LONGEST = 260

        /** Things a teacher of young children never says, or never asks for. */
        private val blockedEnglish = listOf(
            "http", "www", "@", "kill", "die", "dead", "blood", "gun", "knife", "sex", "drug", "beer", "wine",
            "stupid", "dumb", "idiot", "hate you", "password", "address", "phone number", "where do you live",
            "what school", "your school called", "our secret", "keep a secret", "don't tell", "meet me",
            "send me", "photo of you",
        ).map { if (it.first().isLetter()) Regex("\\b${Regex.escape(it)}\\b") else Regex(Regex.escape(it)) }

        private val blockedChinese = listOf("地址", "密碼", "電話號碼", "住哪", "哪一間學校", "哪間學校", "秘密", "不要告訴")

        /** Characters only used in Simplified Chinese: the teacher speaks Taiwanese Mandarin. */
        private const val SIMPLIFIED = "\u8fd9\u4e2a\u4eec\u8bf4\u8bdd\u6c49\u8bed\u65f6\u5bf9\u4f1a\u7231\u5b66\u4e60\u95ee\u9898\u6837\u73b0\u4e48\u5417\u8ba9\u8fd8\u8fc7\u6765\u89c1\u5f00\u5173\u95e8\u52a8\u5934\u53d1\u542c\u8bfb\u5199\u4e66\u8f66\u9a6c\u9e1f\u9c7c\u9f99"

        /** Null if [text] may not be spoken. */
        fun check(text: String): SafeText? {
            val clean = text.replace(Regex("\\s+"), " ").trim()
            val lower = clean.lowercase()
            val fine = clean.isNotEmpty() && clean.length <= LONGEST &&
                blockedEnglish.none { it.containsMatchIn(lower) } &&
                blockedChinese.none { it in clean } &&
                clean.none { it in SIMPLIFIED } &&
                !Regex("\\d{5,}").containsMatchIn(clean)
            return if (fine) SafeText(clean) else null
        }

        /** For lines that must be speakable: falls back to a plain encouragement. */
        fun orPraise(text: String): SafeText = check(text) ?: SafeText("Good try! Let's keep going.")
    }
}
