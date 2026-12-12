package com.example.learningenglishapp

import com.example.learningenglishapp.learn.Maze
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MazeTest {
    @Test fun routeFollowsOpenWallsFromStart() {
        repeat(20) { index ->
            val maze = Maze.number(index)
            assertEquals(0, maze.path.first())
            assertEquals(maze.path.size, maze.path.toSet().size)
            maze.path.zipWithNext().forEach { (a, b) -> assertTrue(maze.connected(a, b)) }
            assertTrue("maze $index is too short: ${maze.steps}", maze.steps >= 6)
        }
    }

    @Test fun eachSessionIsOneStepThenANewMaze() {
        val first = Maze.number(0).steps
        assertEquals(Maze.Position(0, 0), Maze.position(0))
        assertEquals(Maze.Position(0, 1), Maze.position(1))
        assertEquals(Maze.Position(0, first), Maze.position(first))
        assertEquals(Maze.Position(1, 1), Maze.position(first + 1))
    }
}
