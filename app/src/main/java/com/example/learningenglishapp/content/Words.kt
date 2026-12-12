package com.example.learningenglishapp.content

import com.example.learningenglishapp.R

/**
 * One vocabulary word.
 *
 * @param phrase the whole sentence we want the child to learn with this word
 * @param zh the word in Mandarin (Traditional)
 * @param phraseZh the sentence in natural Mandarin
 */
data class Word(val id: String, val en: String, val zh: String, val image: Int, val phrase: String, val phraseZh: String)

object Words {
    private fun word(en: String, zh: String, image: Int, phrase: String, phraseZh: String) =
        Word(en, en, zh, image, phrase, phraseZh)

    val all: List<Word> = listOf(
        word("cat", "小貓", R.drawable.img_cat, "It's a cat.", "是一隻小貓。"),
        word("dog", "小狗", R.drawable.img_dog, "It's a dog.", "是一隻小狗。"),
        word("duck", "鴨子", R.drawable.img_duck, "It's a duck.", "是一隻鴨子。"),
        word("cow", "乳牛", R.drawable.img_cow, "It's a cow.", "是一頭乳牛。"),
        word("pig", "小豬", R.drawable.img_pig, "It's a pig.", "是一隻小豬。"),

        word("apple", "蘋果", R.drawable.img_apple, "It's an apple.", "是一顆蘋果。"),
        word("banana", "香蕉", R.drawable.img_banana, "It's a banana.", "是一根香蕉。"),
        word("strawberry", "草莓", R.drawable.img_strawberry, "It's a strawberry.", "是一顆草莓。"),
        word("bread", "麵包", R.drawable.img_bread, "It's bread.", "是麵包。"),
        word("milk", "牛奶", R.drawable.img_milk, "It's milk.", "是牛奶。"),

        word("ball", "球", R.drawable.img_ball, "It's a ball.", "是一顆球。"),
        word("car", "小汽車", R.drawable.img_car, "It's a car.", "是一台小汽車。"),
        word("bear", "小熊", R.drawable.img_bear, "It's a bear.", "是一隻小熊。"),
        word("balloon", "氣球", R.drawable.img_balloon, "It's a balloon.", "是一顆氣球。"),
        word("kite", "風箏", R.drawable.img_kite, "It's a kite.", "是一個風箏。"),

        word("sun", "太陽", R.drawable.img_sun, "It's the sun.", "是太陽。"),
        word("rain", "雨", R.drawable.img_rain, "It's raining.", "下雨了。"),
        word("tree", "樹", R.drawable.img_tree, "It's a tree.", "是一棵樹。"),
        word("flower", "花", R.drawable.img_flower, "It's a flower.", "是一朵花。"),
        word("rainbow", "彩虹", R.drawable.img_rainbow, "It's a rainbow.", "是彩虹。"),

        word("moon", "月亮", R.drawable.img_moon, "It's the moon.", "是月亮。"),
        word("star", "星星", R.drawable.img_star, "It's a star.", "是一顆星星。"),
        word("bed", "床", R.drawable.img_bed, "It's a bed.", "是一張床。"),
        word("book", "書", R.drawable.img_book, "It's a book.", "是一本書。"),
        word("bath", "洗澡", R.drawable.img_bath, "It's bath time.", "洗澡時間到了。"),
    )

    private val byId = all.associateBy { it.id }

    operator fun get(id: String): Word = byId.getValue(id)

    fun find(id: String): Word? = byId[id]
}
