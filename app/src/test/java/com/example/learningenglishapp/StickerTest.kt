package com.example.learningenglishapp

import com.example.learningenglishapp.content.Stickers
import org.junit.Assert.assertEquals
import org.junit.Test

class StickerTest {
    @Test fun everyFifthStickerIsATrophy() {
        assertEquals(listOf(5, 10, 15), (1..15).filter(Stickers::isTrophy))
        (1..15).forEach { assertEquals(Stickers.isTrophy(it), Stickers.icon(it) == R.drawable.img_trophy) }
    }

    @Test fun stickersLookDifferent() {
        val cute = (1..35).filterNot(Stickers::isTrophy).map(Stickers::icon)
        assertEquals(cute.size, cute.toSet().size)
    }

    @Test fun thereIsAlwaysSomethingLeftToEarn() {
        assertEquals(15, Stickers.places(0))
        assertEquals(20, Stickers.places(15))
    }
}
