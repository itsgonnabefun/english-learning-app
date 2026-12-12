package com.example.learningenglishapp

import com.example.learningenglishapp.content.Curriculum
import com.example.learningenglishapp.content.Stories
import com.example.learningenglishapp.content.Talks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumTest {
    @Test fun everyStoryAndEveryConversationLevelIsOneStep() {
        val stories = Curriculum.lessons.mapNotNull { it.story }
        assertEquals(Stories.all.map { it.id }.sorted(), stories.sorted())

        val talks = Curriculum.lessons.filter { it.topic != null }.map { it.topic to it.level }
        val wanted = Talks.all.flatMap { topic -> topic.levels.indices.map { topic.id to it + 1 } }
        assertEquals(wanted.toSet(), talks.toSet())
        assertEquals(wanted.size, talks.size)
    }

    @Test fun stepsOnlyGetHarder() {
        assertEquals(1, Curriculum.next(0).level)
        assertTrue(Curriculum.lessons.zipWithNext().all { (a, b) -> a.level <= b.level })
        assertEquals(Curriculum.next(0), Curriculum.next(Curriculum.lessons.size))
    }
}
