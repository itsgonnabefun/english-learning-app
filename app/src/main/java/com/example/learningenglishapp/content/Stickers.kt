package com.example.learningenglishapp.content

import com.example.learningenglishapp.R

/** Every finished task earns the next sticker; every fifth one is a trophy. */
object Stickers {
    const val PER_ROW = 5

    private val cute = listOf(
        R.drawable.img_bunny, R.drawable.img_cat, R.drawable.img_panda, R.drawable.img_star,
        R.drawable.img_unicorn, R.drawable.img_frog, R.drawable.img_whale, R.drawable.img_rainbow,
        R.drawable.img_dino, R.drawable.img_dog, R.drawable.img_heart, R.drawable.img_rocket,
        R.drawable.img_bear, R.drawable.img_flower, R.drawable.img_duck, R.drawable.img_balloon,
        R.drawable.img_strawberry, R.drawable.img_fish, R.drawable.img_sun, R.drawable.img_castle,
        R.drawable.img_rabbit, R.drawable.img_cake, R.drawable.img_moon, R.drawable.img_princess,
        R.drawable.img_pig, R.drawable.img_kite, R.drawable.img_shell, R.drawable.img_planet,
    )

    fun isTrophy(number: Int) = number > 0 && number % 5 == 0

    /** The picture for sticker [number], counting from 1. */
    fun icon(number: Int): Int =
        if (isTrophy(number)) R.drawable.img_trophy else cute[(number - 1 - number / 5) % cute.size]

    /** How many places to show: whole rows, always with something left to earn. */
    fun places(earned: Int): Int = maxOf(3, earned / PER_ROW + 1) * PER_ROW
}
