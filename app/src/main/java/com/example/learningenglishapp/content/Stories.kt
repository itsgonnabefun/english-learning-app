package com.example.learningenglishapp.content

import com.example.learningenglishapp.R

/** @param pictures word ids, or "bunny" (Mimi), "basket", "gift" */
data class Page(val text: String, val zh: String, val pictures: List<String>)

/**
 * @param words the new words this story teaches
 * @param spell two short words for the letter-building game
 */
data class Story(
    val id: String,
    val title: String,
    val cover: Int,
    val sticker: Int,
    val color: String,
    val words: List<String>,
    val spell: List<String>,
    val pages: List<Page>,
)

/** To add a story, add an entry here (and any new words in [Words]). */
object Stories {
    val all: List<Story> = listOf(
        Story(
            "farm", "Mimi's Farm Friends", R.drawable.img_cow, R.drawable.img_trophy, "#DDF4D2",
            words = listOf("cat", "dog", "duck", "cow", "pig"),
            spell = listOf("cat", "pig"),
            pages = listOf(
                Page("This is Mimi. Mimi goes to the farm.", "這是 Mimi。Mimi 要去農場囉！", listOf("bunny")),
                Page("Mimi sees a cat. The cat says meow.", "Mimi 看到一隻小貓。小貓喵喵叫。", listOf("bunny", "cat")),
                Page("Mimi sees a dog. The dog says woof.", "Mimi 看到一隻小狗。小狗汪汪叫。", listOf("bunny", "dog")),
                Page("Mimi sees a duck. The duck says quack.", "Mimi 看到一隻鴨子。鴨子呱呱叫。", listOf("bunny", "duck")),
                Page("A big cow says moo. A pink pig says oink.", "大乳牛哞哞叫。粉紅小豬齁齁叫。", listOf("cow", "pig")),
                Page("Bye bye, cat, dog, duck, cow and pig!", "小貓、小狗、鴨子、乳牛、小豬，掰掰！", listOf("cat", "dog", "duck", "cow", "pig")),
            ),
        ),
        Story(
            "picnic", "The Yummy Picnic", R.drawable.img_basket, R.drawable.img_cake, "#FFE3E8",
            words = listOf("apple", "banana", "strawberry", "bread", "milk"),
            spell = listOf("milk", "apple"),
            pages = listOf(
                Page("Mimi has a picnic. Yummy!", "Mimi 去野餐。好好吃喔！", listOf("bunny", "basket")),
                Page("Here is a red apple.", "這裡有一顆紅蘋果。", listOf("apple")),
                Page("Here is a yellow banana.", "這裡有一根黃香蕉。", listOf("banana")),
                Page("I like the sweet strawberry.", "我喜歡甜甜的草莓。", listOf("bunny", "strawberry")),
                Page("Mimi eats bread and drinks milk.", "Mimi 吃麵包，喝牛奶。", listOf("bread", "milk")),
                Page("Apple, banana, strawberry. Thank you!", "蘋果、香蕉、草莓，謝謝！", listOf("apple", "banana", "strawberry")),
            ),
        ),
        Story(
            "toys", "The Toy Box", R.drawable.img_bear, R.drawable.img_gift, "#E4E0FF",
            words = listOf("ball", "car", "bear", "balloon", "kite"),
            spell = listOf("car", "ball"),
            pages = listOf(
                Page("Mimi opens the toy box.", "Mimi 打開玩具箱。", listOf("bunny", "gift")),
                Page("I can see a ball. Bounce, bounce!", "我看到一顆球。咚咚咚，彈起來！", listOf("ball")),
                Page("I can see a car. Vroom, vroom!", "我看到一台小汽車。噗噗！", listOf("car")),
                Page("Hello, bear. You are soft.", "哈囉，小熊！你好軟喔。", listOf("bunny", "bear")),
                Page("A red balloon goes up, up, up!", "紅氣球飛呀飛，飛好高！", listOf("balloon")),
                Page("Mimi flies a kite. It is fun!", "Mimi 在放風箏。好好玩喔！", listOf("bunny", "kite")),
            ),
        ),
        Story(
            "outside", "A Day Outside", R.drawable.img_rainbow, R.drawable.img_flower, "#D8EEFF",
            words = listOf("sun", "rain", "tree", "flower", "rainbow"),
            spell = listOf("sun", "tree"),
            pages = listOf(
                Page("The sun is up. Good morning!", "太陽出來了。早安！", listOf("sun", "bunny")),
                Page("Mimi sits under a big tree.", "Mimi 坐在大樹下。", listOf("tree", "bunny")),
                Page("Look! A pink flower.", "你看！一朵粉紅色的花。", listOf("flower")),
                Page("Oh no, here comes the rain!", "哎呀，下雨了！", listOf("rain", "bunny")),
                Page("The rain stops. The sun comes back.", "雨停了，太陽又出來了。", listOf("sun")),
                Page("Wow! I see a rainbow!", "哇！我看到彩虹了！", listOf("rainbow", "bunny")),
            ),
        ),
        Story(
            "night", "Good Night, Mimi", R.drawable.img_moon, R.drawable.img_sparkle, "#E0E6FF",
            words = listOf("moon", "star", "bath", "book", "bed"),
            spell = listOf("bed", "star"),
            pages = listOf(
                Page("It is night. I see the moon.", "天黑了，我看到月亮了。", listOf("moon")),
                Page("One little star says hello.", "一顆小星星跟你說哈囉。", listOf("star")),
                Page("Mimi takes a warm bath.", "Mimi 洗了一個舒服的熱水澡。", listOf("bath", "bunny")),
                Page("Mimi reads a book.", "Mimi 在看書。", listOf("bunny", "book")),
                Page("Mimi jumps into bed.", "Mimi 跳上床。", listOf("bunny", "bed")),
                Page("Good night, moon. Good night, star.", "月亮晚安，星星晚安。", listOf("moon", "star")),
            ),
        ),
    )

    fun byId(id: String): Story = all.first { it.id == id }
}
