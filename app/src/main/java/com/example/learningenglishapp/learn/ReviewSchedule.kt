package com.example.learningenglishapp.learn

/** Leitner-style spaced repetition: a word she remembers comes back less often. */
object ReviewSchedule {
    private val daysUntilDue = intArrayOf(0, 1, 3, 7, 14)

    data class Card(val box: Int = 0, val dueDay: Long = 0)

    fun answer(card: Card, remembered: Boolean, today: Long): Card {
        val box = if (remembered) minOf(card.box + 1, daysUntilDue.lastIndex) else 1
        return Card(box, today + daysUntilDue[box])
    }

    /** The weakest overdue words first. */
    fun due(cards: Map<String, Card>, today: Long, limit: Int): List<String> =
        cards.entries
            .filter { it.value.dueDay <= today }
            .sortedWith(compareBy({ it.value.box }, { it.value.dueDay }))
            .take(limit)
            .map { it.key }
}
