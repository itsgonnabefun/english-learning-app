package com.example.learningenglishapp.content

import com.example.learningenglishapp.R

/** What a word means and how people use it, explained for a young child. */
data class Usage(val meaning: String, val meaningZh: String, val daily: String, val dailyZh: String)

/**
 * One exchange in a speaking practice. Everything here is shown or spoken.
 *
 * @param ask what the teacher says, with [askZh] as its Mandarin help
 * @param targets accepted full answers; the first is the one we model
 * @param keys words that show she understood, even without the full sentence
 * @param example a simple sentence she can copy, shown with [exampleZh]
 * @param sayFirst model the answer before listening (imitation), otherwise let her try first
 * @param anyAnswer any speech counts, e.g. telling us her name
 */
data class Turn(
    val ask: String,
    val askZh: String,
    val image: Int,
    val targets: List<String>,
    val keys: List<String>,
    val praise: String,
    val example: String,
    val exampleZh: String,
    val sayFirst: Boolean = true,
    val anyAnswer: Boolean = false,
    /** Mandarin for what she is asked to say. */
    val sayZh: String = exampleZh,
    /** Explained once she has said a new word. */
    val usage: Usage? = null,
    /** The vocabulary in a sentence or question, explained in Mandarin. */
    val vocabZh: String? = null,
) {
    /** What the teacher explains in Mandarin right after a good answer. */
    val explainZh get() = usage?.meaningZh ?: vocabZh
}

/** [levels] go from single words, to short sentences, to answering questions. */
data class Topic(val id: String, val title: String, val icon: Int, val color: String, val levels: List<List<Turn>>)

object Talks {
    // Written for this app in plain words, like a picture dictionary.
    private val usages = mapOf(
        "Hello" to Usage(
            "Hello is a friendly word for when we meet someone.", "Hello 是看到別人時打招呼的話。",
            "When you see your friend, wave and say hello!", "看到朋友的時候，揮揮手說 hello！",
        ),
        "Bye bye" to Usage(
            "Bye bye is what we say when we go away.", "Bye bye 是要離開時說的話。",
            "When you leave school, say bye bye to your teacher.", "放學的時候，跟老師說 bye bye。",
        ),
        "Yes" to Usage(
            "Yes means you agree, or you want it.", "Yes 表示「好」、「對」或「我要」。",
            "Mom asks, do you want some juice? You say yes!", "媽媽問你要不要果汁，你就說 yes！",
        ),
        "Thank you" to Usage(
            "Thank you tells someone you are glad they helped.", "Thank you 是謝謝別人的幫忙。",
            "When someone gives you a present, say thank you.", "有人送你禮物時，要說 thank you。",
        ),
        "cat" to Usage(
            "A cat is a small furry animal that says meow.", "cat 是毛茸茸、會喵喵叫的小動物。",
            "Many families have a cat at home.", "很多人家裡有養貓。",
        ),
        "dog" to Usage(
            "A dog is a friendly animal that says woof.", "dog 是很親人、會汪汪叫的動物。",
            "People take their dog for a walk in the park.", "大家會帶狗狗去公園散步。",
        ),
        "fish" to Usage(
            "A fish lives in water and swims.", "fish 住在水裡，會游泳。",
            "You can watch fish swimming in a tank.", "你可以看魚缸裡的魚游來游去。",
        ),
        "frog" to Usage(
            "A frog is a little green animal that jumps.", "frog 是會跳的綠色小動物。",
            "After the rain, you may hear a frog by the pond.", "下雨以後，可能會在池塘邊聽到青蛙叫。",
        ),
        "apple" to Usage(
            "An apple is a round, sweet fruit that grows on a tree.", "apple 是長在樹上、圓圓甜甜的水果。",
            "You can eat an apple for a snack.", "點心時間可以吃蘋果。",
        ),
        "banana" to Usage(
            "A banana is a long yellow fruit.", "banana 是長長的黃色水果。",
            "Peel the banana before you eat it.", "香蕉要先剝皮再吃。",
        ),
        "milk" to Usage(
            "Milk is a white drink that comes from cows.", "milk 是乳牛產的白色飲料。",
            "Many children drink milk at breakfast.", "很多小朋友早餐喝牛奶。",
        ),
        "cake" to Usage(
            "A cake is a soft, sweet food.", "cake 是軟軟甜甜的點心。",
            "We eat cake and sing on a birthday.", "生日的時候我們會唱歌、吃蛋糕。",
        ),
        "happy" to Usage(
            "Happy means you feel good and want to smile.", "happy 是心情好、想笑的感覺。",
            "When you play with your friends, you feel happy.", "跟朋友一起玩的時候，你會很開心。",
        ),
        "sad" to Usage(
            "Sad means you feel unhappy and may want to cry.", "sad 是不開心、有時想哭的感覺。",
            "If your friend is sad, you can give a hug.", "朋友難過時，可以抱抱他。",
        ),
        "sleepy" to Usage(
            "Sleepy means you want to sleep.", "sleepy 是想睡覺的感覺。",
            "At night you yawn because you are sleepy.", "晚上想睡覺時，會打哈欠。",
        ),
        "love" to Usage(
            "Love means you care about someone very much.", "love 是很喜歡、很在乎一個人。",
            "You can say I love you to your family.", "你可以跟家人說 I love you。",
        ),
    )

    private fun word(say: String, zh: String, image: Int, praise: String, example: String, exampleZh: String) = Turn(
        "Can you say: $say?", "你會說「$zh」嗎？跟我說。", image, listOf(say), listOf(say), praise, example, exampleZh,
        sayZh = zh, usage = usages.getValue(say),
    )

    private fun sentence(say: String, zh: String, image: Int, key: String, praise: String, vocab: String) =
        Turn(
            "Let's say it together!", "我們一起說。", image, listOf(say.trimEnd('.', '!', '?')), listOf(key), praise, say, zh,
            vocabZh = vocab,
        )

    private fun question(
        ask: String, askZh: String, image: Int, example: String, exampleZh: String,
        keys: List<String>, praise: String, others: List<String> = emptyList(), anyAnswer: Boolean = false,
        vocab: String,
    ) = Turn(
        ask, askZh, image, listOf(example.trimEnd('.', '!', '?')) + others, keys, praise, example, exampleZh,
        sayFirst = false, anyAnswer = anyAnswer, vocabZh = vocab,
    )

    val all: List<Topic> = listOf(
        Topic(
            "hello", "Hello!", R.drawable.img_wave, "#FFF0C2",
            listOf(
                listOf(
                    word("Hello", "哈囉", R.drawable.img_wave, "Hello, my friend!", "Hello, Mimi!", "哈囉，Mimi！"),
                    word("Bye bye", "掰掰", R.drawable.img_wave, "Bye bye! Well done.", "Bye bye, see you!", "掰掰，下次見！"),
                    word("Yes", "好", R.drawable.img_happy, "Yes! Super.", "Yes, please!", "好呀，麻煩你！"),
                    word("Thank you", "謝謝", R.drawable.img_gift, "You're welcome!", "Thank you, Mom!", "謝謝媽媽！"),
                ),
                listOf(
                    sentence("Good morning!", "早安！", R.drawable.img_sun, "morning", "Good morning to you!", vocab = "morning 是早上。早上看到人，就說 good morning。"),
                    sentence("Good night!", "晚安！", R.drawable.img_moon, "night", "Sweet dreams!", vocab = "night 是晚上。睡覺前要說 good night。"),
                    sentence("Nice to meet you!", "很高興認識你！", R.drawable.img_bunny, "meet", "Nice to meet you too!", vocab = "meet 是認識、見面。第一次見到新朋友時用。"),
                    sentence("See you soon!", "待會見！", R.drawable.img_wave, "see you", "See you!", vocab = "soon 是很快。see you soon 就是很快再見面。"),
                ),
                listOf(
                    question(
                        "What's your name?", "你叫什麼名字？", R.drawable.img_bunny,
                        "My name is Jojo.", "我叫 Jojo。", listOf("my name", "i am"),
                        "What a lovely name!", anyAnswer = true, vocab = "name 是名字。My name is 就是「我的名字叫」。",
                    ),
                    question(
                        "How are you today?", "你今天好嗎？", R.drawable.img_happy,
                        "I'm good, thank you!", "我很好，謝謝！", listOf("happy", "good", "fine"),
                        "I'm happy to hear that!", listOf("I am happy", "I am good", "I am fine"), vocab = "good 是很好。thank you 是謝謝。",
                    ),
                    question(
                        "How old are you?", "你幾歲了？", R.drawable.img_cake,
                        "I'm five years old.", "我五歲了。",
                        listOf("five", "six", "seven", "eight", "nine", "ten", "four"),
                        "Wow, what a big kid!", listOf("I am five"), vocab = "years old 是幾歲。five years old 就是五歲。",
                    ),
                    question(
                        "Do you want to be my friend?", "你想跟我當朋友嗎？", R.drawable.img_heart,
                        "Yes, I do!", "好啊，我想！", listOf("yes", "no", "sure"), "Thank you for telling me!", vocab = "friend 是朋友。",
                    ),
                ),
            ),
        ),
        Topic(
            "animals", "Animals", R.drawable.img_cat, "#DDF4D2",
            listOf(
                listOf(
                    word("cat", "小貓", R.drawable.img_cat, "Meow! Good job.", "I have a cat.", "我有一隻貓。"),
                    word("dog", "小狗", R.drawable.img_dog, "Woof! Well done.", "I love my dog.", "我好愛我的狗狗。"),
                    word("fish", "小魚", R.drawable.img_fish, "Splash! Great.", "The fish can swim.", "小魚會游泳。"),
                    word("frog", "青蛙", R.drawable.img_frog, "Ribbit! Super.", "The frog can jump.", "青蛙會跳。"),
                ),
                listOf(
                    sentence("Look, a yellow duck!", "你看，黃色小鴨！", R.drawable.img_duck, "duck", "Quack quack! Lovely.", vocab = "yellow 是黃色，duck 是鴨子。"),
                    sentence("That cow is so big!", "那頭乳牛好大喔！", R.drawable.img_cow, "cow", "Moo! So good.", vocab = "cow 是乳牛，big 是大大的。"),
                    sentence("The pig is pink.", "小豬是粉紅色的。", R.drawable.img_pig, "pig", "Oink! Great.", vocab = "pig 是小豬，pink 是粉紅色。"),
                    sentence("The frog is green.", "青蛙是綠色的。", R.drawable.img_frog, "frog", "Ribbit! Nice.", vocab = "frog 是青蛙，green 是綠色。"),
                ),
                listOf(
                    question(
                        "What's this?", "這是什麼？", R.drawable.img_cat,
                        "It's a cat.", "是一隻小貓。", listOf("cat"), "Yes! A cute cat.", vocab = "cat 是貓咪。",
                    ),
                    question(
                        "What's this?", "這是什麼？", R.drawable.img_dog,
                        "It's a dog.", "是一隻小狗。", listOf("dog"), "Yes! A happy dog.", vocab = "dog 是狗狗。",
                    ),
                    question(
                        "Who says moo?", "誰會哞哞叫？", R.drawable.img_cow,
                        "The cow says moo.", "乳牛會哞哞叫。", listOf("cow"), "Yes, the cow!", vocab = "cow 是乳牛，moo 是牛的叫聲。",
                    ),
                    question(
                        "Do you like bunnies?", "你喜歡兔子嗎？", R.drawable.img_rabbit,
                        "Yes, I love them!", "喜歡，我超愛！", listOf("yes", "no", "like", "love"),
                        "Thank you for telling me!", listOf("Yes I do", "No I do not"), vocab = "love 是很喜歡。bunny 是小兔子。",
                    ),
                ),
            ),
        ),
        Topic(
            "food", "Yummy Food", R.drawable.img_apple, "#FFE3E8",
            listOf(
                listOf(
                    word("apple", "蘋果", R.drawable.img_apple, "Crunch! Good.", "I want an apple.", "我想要一顆蘋果。"),
                    word("banana", "香蕉", R.drawable.img_banana, "Yummy! Great.", "I like bananas.", "我喜歡香蕉。"),
                    word("milk", "牛奶", R.drawable.img_milk, "Gulp! Super.", "Milk, please.", "請給我牛奶。"),
                    word("cake", "蛋糕", R.drawable.img_cake, "So sweet! Well done.", "I love cake!", "我最愛蛋糕了！"),
                ),
                listOf(
                    sentence("I like apples.", "我喜歡吃蘋果。", R.drawable.img_apple, "apple", "I like apples too!", vocab = "like 是喜歡，apple 是蘋果。"),
                    sentence("I'm hungry.", "我肚子餓了。", R.drawable.img_bread, "hungry", "Let's have a snack!", vocab = "hungry 是肚子餓。"),
                    sentence("Can I have some milk?", "我可以喝牛奶嗎？", R.drawable.img_milk, "milk", "Sure, here you are!", vocab = "Can I have 是「我可以要嗎」，milk 是牛奶。"),
                    sentence("This is so yummy!", "這個好好吃喔！", R.drawable.img_strawberry, "yummy", "I think so too!", vocab = "yummy 是好好吃。"),
                ),
                listOf(
                    question(
                        "Do you like bananas?", "你喜歡吃香蕉嗎？", R.drawable.img_banana,
                        "Yes, I do!", "喜歡！", listOf("yes", "no", "like"),
                        "Thank you for telling me!", listOf("No I do not"), vocab = "banana 是香蕉。Yes, I do 是「喜歡、要」的回答。",
                    ),
                    question(
                        "What do you want to drink?", "你想喝什麼？", R.drawable.img_milk,
                        "Water, please.", "請給我水。", listOf("milk", "water", "juice"), "Here you are!",
                        listOf("Milk please"), vocab = "water 是水。please 是「請」，要東西時很有禮貌。",
                    ),
                    question(
                        "What's this?", "這是什麼？", R.drawable.img_cake,
                        "It's a cake.", "是蛋糕。", listOf("cake"), "Yes! A birthday cake.", vocab = "cake 是蛋糕。",
                    ),
                    question(
                        "What food do you like?", "你喜歡吃什麼？", R.drawable.img_basket,
                        "I like noodles.", "我喜歡吃麵。",
                        listOf("like", "apple", "banana", "cake", "bread", "rice", "noodle"), "Yummy! Good answer.", vocab = "noodles 是麵。I like 就是「我喜歡」。",
                    ),
                ),
            ),
        ),
        Topic(
            "feelings", "Feelings", R.drawable.img_happy, "#D8EEFF",
            listOf(
                listOf(
                    word("happy", "開心", R.drawable.img_happy, "I'm happy too!", "I'm so happy!", "我好開心！"),
                    word("sad", "難過", R.drawable.img_sad, "Good. A big hug!", "Don't be sad.", "不要難過。"),
                    word("sleepy", "想睡", R.drawable.img_sleepy, "Yawn! Well done.", "I'm a little sleepy.", "我有點想睡。"),
                    word("love", "愛", R.drawable.img_heart, "Love! Beautiful.", "I love my family.", "我愛我的家人。"),
                ),
                listOf(
                    sentence("I'm happy today.", "我今天很開心。", R.drawable.img_happy, "happy", "Hooray!", vocab = "happy 是開心，today 是今天。"),
                    sentence("I feel sad.", "我覺得難過。", R.drawable.img_sad, "sad", "It's okay. I'm here.", vocab = "feel 是覺得，sad 是難過。"),
                    sentence("I want to sleep.", "我想睡覺了。", R.drawable.img_sleepy, "sleep", "Time for a nap!", vocab = "sleep 是睡覺。I want to 就是「我想要」。"),
                    sentence("I love you!", "我愛你！", R.drawable.img_heart, "love", "I love you too!", vocab = "love 是愛。I love you 就是「我愛你」。"),
                ),
                listOf(
                    question(
                        "How do you feel today?", "你今天心情怎麼樣？", R.drawable.img_bunny,
                        "I feel happy.", "我很開心。", listOf("happy", "sad", "sleepy", "good", "fine", "tired"),
                        "Thank you for telling me!", listOf("I am happy", "I am sad", "I am sleepy"), vocab = "feel 是覺得。I feel happy 就是「我覺得開心」。",
                    ),
                    question(
                        "Is this face happy, or sad?", "這張臉是開心還是難過？", R.drawable.img_happy,
                        "It's happy.", "是開心。", listOf("happy"), "Yes, very happy!", vocab = "happy 是開心。看到笑臉就可以說 happy。",
                    ),
                    question(
                        "And this one. Happy, or sad?", "那這一張呢？開心還是難過？", R.drawable.img_sad,
                        "It's sad.", "是難過。", listOf("sad", "cry"), "Yes, sad. Let's give a hug.", vocab = "sad 是難過。看到哭臉就可以說 sad。",
                    ),
                    question(
                        "Who do you love?", "你愛誰？", R.drawable.img_heart,
                        "I love my mom.", "我愛媽媽。",
                        listOf("mom", "dad", "family", "love", "grandma", "grandpa"), "That's so sweet!",
                        listOf("I love my family"), vocab = "mom 是媽媽，love 是愛。",
                    ),
                ),
            ),
        ),
    )

    fun byId(id: String): Topic = all.first { it.id == id }
}
