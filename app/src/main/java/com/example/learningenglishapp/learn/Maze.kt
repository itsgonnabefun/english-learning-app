package com.example.learningenglishapp.learn

import kotlin.random.Random

/**
 * A small maze. She starts top-left and walks to the cell that is farthest away,
 * one cell for every finished session. Cells are numbered row by row.
 */
class Maze(val cols: Int, val rows: Int, seed: Int) {
    private val open = HashSet<Pair<Int, Int>>()

    /** The route from start to goal, both included. */
    val path: List<Int>

    /** Moves needed to reach the goal. */
    val steps get() = path.size - 1

    init {
        carve(Random(seed))
        path = longestRouteFromStart()
    }

    fun connected(a: Int, b: Int) = (minOf(a, b) to maxOf(a, b)) in open

    private fun neighbours(cell: Int): List<Int> {
        val x = cell % cols
        val y = cell / cols
        return listOfNotNull(
            if (x > 0) cell - 1 else null,
            if (x < cols - 1) cell + 1 else null,
            if (y > 0) cell - cols else null,
            if (y < rows - 1) cell + cols else null,
        )
    }

    /** Depth-first carving: every cell is reachable and there are no loops. */
    private fun carve(random: Random) {
        val visited = hashSetOf(0)
        val stack = arrayListOf(0)
        while (stack.isNotEmpty()) {
            val cell = stack.last()
            val next = neighbours(cell).filter { it !in visited }.randomOrNull(random)
            if (next == null) {
                stack.removeAt(stack.lastIndex)
            } else {
                open.add(minOf(cell, next) to maxOf(cell, next))
                visited.add(next)
                stack.add(next)
            }
        }
    }

    private fun longestRouteFromStart(): List<Int> {
        val from = hashMapOf(0 to -1)
        val queue = arrayListOf(0)
        var head = 0
        while (head < queue.size) {
            val cell = queue[head++]
            neighbours(cell).filter { it !in from && connected(cell, it) }.forEach {
                from[it] = cell
                queue.add(it)
            }
        }
        // Breadth-first order ends at a cell as far from the start as any.
        return generateSequence(queue.last()) { from.getValue(it).takeIf { p -> p >= 0 } }.toList().reversed()
    }

    /** Where she is after a number of sessions: which maze, and how far along it. */
    data class Position(val number: Int, val step: Int)

    companion object {
        fun number(index: Int) = Maze(cols = 6, rows = 4, seed = 41 + index)

        fun position(sessions: Int): Position {
            var index = 0
            var left = sessions
            while (left > number(index).steps) {
                left -= number(index).steps
                index++
            }
            return Position(index, left)
        }
    }
}
