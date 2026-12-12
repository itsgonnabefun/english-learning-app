package com.example.learningenglishapp.content

import com.example.learningenglishapp.R

/** The character she picks; it walks the maze for her. */
data class Buddy(val id: String, val name: String, val zh: String, val image: Int)

/** The look of the maze: colours, what waits at the end, and things along the way. */
data class MapTheme(
    val id: String,
    val name: String,
    val zh: String,
    val color: String,
    val wall: String,
    val goal: Int,
    val scenery: List<Int>,
)

object Journey {
    val buddies = listOf(
        Buddy("princess", "Princess", "公主", R.drawable.img_princess),
        Buddy("panda", "Panda", "熊貓", R.drawable.img_panda),
        Buddy("unicorn", "Unicorn", "獨角獸", R.drawable.img_unicorn),
        Buddy("dino", "Dinosaur", "恐龍", R.drawable.img_dino),
        Buddy("rocket", "Rocket", "火箭", R.drawable.img_rocket),
    )

    val themes = listOf(
        MapTheme(
            "forest", "Forest", "森林", "#DDF4D2", "#5E9E4E", R.drawable.img_castle,
            listOf(R.drawable.img_tree, R.drawable.img_flower, R.drawable.img_frog),
        ),
        MapTheme(
            "ocean", "Ocean", "海洋", "#D3EEFF", "#3D8FC4", R.drawable.img_island,
            listOf(R.drawable.img_fish, R.drawable.img_shell, R.drawable.img_whale),
        ),
        MapTheme(
            "space", "Space", "太空", "#E4E0FF", "#6A5ACD", R.drawable.img_planet,
            listOf(R.drawable.img_star, R.drawable.img_moon, R.drawable.img_sparkle),
        ),
    )

    fun buddy(id: String?) = buddies.firstOrNull { it.id == id } ?: buddies.first()

    fun theme(id: String?) = themes.firstOrNull { it.id == id } ?: themes.first()
}
