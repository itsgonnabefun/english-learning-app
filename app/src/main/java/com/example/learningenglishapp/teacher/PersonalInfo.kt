package com.example.learningenglishapp.teacher

/** Keeps a child's private details from going anywhere. */
object PersonalInfo {
    private val private = Regex(
        "\\b(address|password|phone|email|i live (at|on|in)|my school is|school name|street|road|avenue)\\b|" +
            "@|\\d[\\d\\s-]{3,}\\d",
        RegexOption.IGNORE_CASE,
    )
    private val name = Regex("\\b(my name is|i am called|call me)\\s+.+", RegexOption.IGNORE_CASE)

    /** The nickname the app greets her with. */
    private val nickname = Regex("\\bjo ?jo\\b", RegexOption.IGNORE_CASE)

    /** True if what was heard must not be sent or remembered. */
    fun isPrivate(heard: List<String>) = heard.any { private.containsMatchIn(it) }

    /** Removes her name before anything is sent: the teacher does not need it. */
    fun withoutName(heard: String, askedForName: Boolean): String =
        if (askedForName) "[name]"
        else nickname.replace(name.replace(heard) { "${it.groupValues[1]} [name]" }, "[name]")
}
