package com.example.learningenglishapp.content

import com.example.learningenglishapp.R
import com.example.learningenglishapp.learn.SpeechJudge
import com.example.learningenglishapp.learn.Verdict

/** Something she might say, what Mimi says back, and perhaps what Mimi asks next. */
data class Reply(
    val say: String,
    val zh: String,
    val image: Int,
    val keys: List<String>,
    val answer: String,
    val answerZh: String,
    val followUp: Exchange? = null,
) {
    /** True if she said the whole sentence, not only its main word. */
    fun saidInFull(heard: List<String>) = SpeechJudge.judge(heard, listOf(say), keys) == Verdict.FULL
}

/**
 * One question from Mimi. [mine] is her own answer, for when the child asks
 * her back. The first three [replies] are shown as picture ideas, but any
 * answer of her own is welcome. [starter] helps her begin a sentence.
 */
data class Exchange(
    val ask: String,
    val askZh: String,
    val mine: String,
    val mineZh: String,
    val replies: List<Reply>,
    val starter: String,
) {
    /** Asks her for a whole sentence, English to Mandarin. */
    val frame get() = "Can you say a whole sentence? Start with: $starter..." to
        "可以用一整句話說嗎？開頭可以說：$starter..."

    /** The reply she most likely meant, or null if we could not tell. */
    fun match(heard: List<String>): Reply? =
        replies.firstOrNull { it.saidInFull(heard) }
            ?: replies.firstOrNull { SpeechJudge.judge(heard, listOf(it.say), it.keys) == Verdict.KEY }
}

/** Things a child may say at any point in a conversation. */
enum class Intent(private val phrases: List<String>, private val spare: Int = 2) {
    HELP(listOf("I do not know", "do not know", "no idea", "help")),
    BYE(listOf("bye", "goodbye", "stop")),
    ASK_BACK(listOf("and you", "about you", "how are you", "do you"), spare = 100),
    AGAIN(listOf("again", "what", "pardon", "sorry"));

    /**
     * Only a short utterance counts, apart from asking Mimi back: a sentence of
     * her own such as "I help my mom" is an answer, not a call for help.
     */
    fun saidIn(heard: List<String>) = phrases.any { phrase ->
        val most = SpeechJudge.tokens(phrase).size + spare
        SpeechJudge.judge(heard.filter { SpeechJudge.tokens(it).size <= most }, listOf(phrase), emptyList()) ==
            Verdict.FULL
    }
}

data class Chat(val id: String, val title: String, val icon: Int, val color: String, val exchanges: List<Exchange>)

/**
 * Everyday conversations. They branch on her answer, but every line Mimi can
 * ever say is written here: nothing is generated.
 */
object Chats {
    // What Mimi says to keep any conversation going: English to Mandarin.
    val anything = "Use your own words. There is no wrong answer!" to "用你自己的話說，沒有錯的答案喔！"
    val recast = "Nice! Try it like this:" to "很好！可以這樣說："
    val goodStart = "Good start!" to "開頭很棒！"
    val tellMore = "I like how you said that! Can you tell me more?" to "你說得很好！可以再多說一點嗎？"
    val greatTalking = "Thank you for telling me. Great talking!" to "謝謝你告訴我，說得真棒！"
    val waiting = "Take your time. Tap the microphone, or tap a picture." to "慢慢來。按麥克風，或點一張圖片。"
    val help = "That's okay! Choose a picture, and say it with me." to "沒關係！選一張圖片，跟我一起說。"
    val goodbye = "It was fun talking with you. Bye bye!" to "跟你聊天好開心，掰掰！"
    val phrases = listOf(anything, recast, goodStart, tellMore, greatTalking, waiting, help, goodbye)

    /** One or two words are not a sentence yet. */
    fun isShort(heard: List<String>) = heard.maxOfOrNull { SpeechJudge.tokens(it).size }.let { it == null || it < 3 }

    private val yesNoPet = { animal: String, zh: String, image: Int ->
        Exchange(
            "Do you have a $animal at home?", "你家有養${zh}嗎？",
            "No, but I have a toy bunny.", "沒有，不過我有一隻玩具兔子。",
            listOf(
                Reply("Yes, I do.", "有，我有。", image, listOf("yes", "yeah"),
                    "Lucky you! Be gentle with your pet.", "你好幸福！要溫柔地對寵物喔。"),
                Reply("No, I don't.", "沒有。", R.drawable.img_house, listOf("no", "not"),
                    "That's okay. You can draw one!", "沒關係，你可以畫一隻！"),
            ), starter = "I have",
        )
    }

    val all: List<Chat> = listOf(
        Chat(
            "today", "My Day", R.drawable.img_sun, "#FFF0C2",
            listOf(
                Exchange(
                    "Hi there! How are you today?", "哈囉！你今天好嗎？",
                    "I'm happy, because you are here!", "我很開心，因為你來了！",
                    listOf(
                        Reply("I'm great!", "我很棒！", R.drawable.img_happy,
                            listOf("great", "good", "happy", "fine", "okay"),
                            "Yay! I'm glad you feel great.", "耶！你心情好，我很開心。"),
                        Reply("I'm sleepy.", "我想睡覺。", R.drawable.img_sleepy, listOf("sleepy", "tired"),
                            "Oh, a big yawn!", "喔，打個大哈欠！",
                            Exchange(
                                "Did you go to bed late?", "你昨天很晚睡嗎？",
                                "No, I went to bed early.", "沒有，我很早就睡了。",
                                listOf(
                                    Reply("Yes, I did.", "對，很晚睡。", R.drawable.img_moon, listOf("yes", "yeah", "late"),
                                        "Try to sleep early tonight.", "今天晚上早點睡喔。"),
                                    Reply("No, I didn't.", "沒有。", R.drawable.img_bed, listOf("no", "not", "early"),
                                        "Good! Let's stretch and wake up.", "很好！我們伸個懶腰醒一醒。"),
                                ), starter = "I went to bed",
                            )),
                        Reply("I'm a bit sad.", "我有點難過。", R.drawable.img_sad, listOf("sad", "unhappy", "angry"),
                            "Oh, here's a big hug for you.", "喔，給你一個大大的抱抱。",
                            Exchange(
                                "What can make you feel better?", "什麼可以讓你心情好一點？",
                                "Singing makes me feel better.", "唱歌會讓我心情變好。",
                                listOf(
                                    Reply("A hug.", "抱抱。", R.drawable.img_heart, listOf("hug", "mom", "dad"),
                                        "Ask your family for a big warm hug.", "跟家人要一個溫暖的抱抱吧。"),
                                    Reply("A game.", "玩遊戲。", R.drawable.img_ball, listOf("game", "play"),
                                        "Playing is a great idea!", "玩遊戲是個好主意！"),
                                    Reply("A story.", "聽故事。", R.drawable.img_book, listOf("story", "book"),
                                        "Let's read a story soon.", "我們等一下來看故事。"),
                                ), starter = "I like",
                            )),
                    ), starter = "I am",
                ),
                Exchange(
                    "What did you have for breakfast?", "你早餐吃了什麼？",
                    "I had a carrot. Crunch, crunch!", "我吃了紅蘿蔔，咔滋咔滋！",
                    listOf(
                        Reply("I had bread.", "我吃了麵包。", R.drawable.img_bread,
                            listOf("bread", "toast", "sandwich"), "Mmm, warm bread is yummy!", "嗯，熱熱的麵包好好吃！"),
                        Reply("I had milk.", "我喝了牛奶。", R.drawable.img_milk, listOf("milk"),
                            "Milk helps you grow big and strong!", "牛奶讓你長高高、變強壯！"),
                        Reply("I had fruit.", "我吃了水果。", R.drawable.img_strawberry,
                            listOf("fruit", "apple", "banana", "strawberry", "orange"),
                            "Fruit is so sweet. Good choice!", "水果好甜，選得好！"),
                        Reply("I had an egg.", "我吃了蛋。", R.drawable.img_basket, listOf("egg", "eggs"),
                            "An egg makes you strong!", "吃蛋讓你有力氣！"),
                        Reply("I had noodles.", "我吃了麵。", R.drawable.img_basket,
                            listOf("noodle", "noodles", "rice", "porridge", "congee", "dumpling"),
                            "That sounds warm and tasty!", "聽起來熱呼呼又好吃！"),
                    ), starter = "I had",
                ),
                Exchange(
                    "What do you want to do now?", "你現在想做什麼？",
                    "I want to jump like a bunny!", "我想像小兔子一樣跳來跳去！",
                    listOf(
                        Reply("I want to play ball.", "我想玩球。", R.drawable.img_ball,
                            listOf("ball", "play", "game"), "Great! Catch!", "好啊！接住！"),
                        Reply("I want to read a book.", "我想看書。", R.drawable.img_book,
                            listOf("read", "book", "story"), "I love books too.", "我也很喜歡看書。"),
                        Reply("I want to draw.", "我想畫畫。", R.drawable.img_rainbow,
                            listOf("draw", "drawing", "paint"), "Draw me a rainbow, please!", "請幫我畫一道彩虹！"),
                    ), starter = "I want to",
                ),
            ),
        ),
        Chat(
            "favourites", "Favorites", R.drawable.img_heart, "#FFE3E8",
            listOf(
                Exchange(
                    "What color do you like?", "你喜歡什麼顏色？",
                    "I like pink, like my nose!", "我喜歡粉紅色，像我的鼻子一樣！",
                    listOf(
                        Reply("I like red.", "我喜歡紅色。", R.drawable.img_strawberry, listOf("red"),
                            "Red, like a strawberry!", "紅色，像草莓一樣！"),
                        Reply("I like blue.", "我喜歡藍色。", R.drawable.img_whale, listOf("blue"),
                            "Blue, like the big sea!", "藍色，像大海一樣！"),
                        Reply("I like pink.", "我喜歡粉紅色。", R.drawable.img_flower, listOf("pink"),
                            "Pink, like a pretty flower! We both like pink.", "粉紅色，像漂亮的花！我們都喜歡。"),
                        Reply("I like yellow.", "我喜歡黃色。", R.drawable.img_banana, listOf("yellow"),
                            "Yellow, like the sunny sun!", "黃色，像亮亮的太陽！"),
                        Reply("I like green.", "我喜歡綠色。", R.drawable.img_frog, listOf("green"),
                            "Green, like a jumping frog!", "綠色，像跳跳的青蛙！"),
                        Reply("I like purple.", "我喜歡紫色。", R.drawable.img_heart, listOf("purple"),
                            "Purple is so pretty!", "紫色好漂亮！"),
                    ), starter = "I like",
                ),
                Exchange(
                    "Which animal do you like best?", "你最喜歡哪一種動物？",
                    "I like bunnies best, of course!", "我當然最喜歡兔子！",
                    listOf(
                        Reply("I like cats.", "我喜歡貓咪。", R.drawable.img_cat, listOf("cat", "kitty"),
                            "Meow! Cats are so soft.", "喵！貓咪好柔軟。",
                            yesNoPet("cat", "貓", R.drawable.img_cat)),
                        Reply("I like dogs.", "我喜歡狗狗。", R.drawable.img_dog, listOf("dog", "puppy"),
                            "Woof! Dogs love to play.", "汪！狗狗最愛玩。",
                            yesNoPet("dog", "狗", R.drawable.img_dog)),
                        Reply("I like pandas.", "我喜歡熊貓。", R.drawable.img_panda, listOf("panda"),
                            "Pandas are round and cute!", "熊貓圓滾滾的，好可愛！"),
                        Reply("I like bunnies.", "我喜歡兔子。", R.drawable.img_rabbit, listOf("bunny", "bunnies", "rabbit"),
                            "Hooray! You like me!", "耶！你喜歡我！"),
                        Reply("I like dinosaurs.", "我喜歡恐龍。", R.drawable.img_dino, listOf("dinosaur", "dino"),
                            "Roar! Dinosaurs were very big.", "吼！恐龍好大好大。"),
                        Reply("I like fish.", "我喜歡魚。", R.drawable.img_fish, listOf("fish"),
                            "Fish can swim all day.", "魚可以游一整天。"),
                    ), starter = "I like",
                ),
                Exchange(
                    "Do you want to see my favorite thing?", "想看我最喜歡的東西嗎？",
                    "My favorite thing is a rainbow.", "我最喜歡的是彩虹。",
                    listOf(
                        Reply("Yes, please!", "好啊，拜託！", R.drawable.img_happy, listOf("yes", "sure", "okay", "yeah"),
                            "It's a rainbow! So many colors.", "是彩虹！有好多顏色。"),
                        Reply("No, thank you.", "不用了，謝謝。", R.drawable.img_wave, listOf("no"),
                            "That's okay. Maybe next time!", "沒關係，下次再看！"),
                    ), starter = "I want to",
                ),
            ),
        ),
        Chat(
            "bedtime", "Bedtime", R.drawable.img_moon, "#E4E0FF",
            listOf(
                Exchange(
                    "It's getting late. Are you sleepy?", "時間不早了。你想睡了嗎？",
                    "Yes, my ears are sleepy.", "對，我的耳朵都想睡了。",
                    listOf(
                        Reply("Yes, I'm sleepy.", "對，我想睡了。", R.drawable.img_sleepy,
                            listOf("yes", "sleepy", "tired"), "Let's get ready for bed.", "我們準備睡覺吧。"),
                        Reply("No, not yet!", "還沒有啦！", R.drawable.img_star, listOf("no", "not"),
                            "Okay, just a little longer.", "好吧，再一下下就好。"),
                    ), starter = "I am",
                ),
                Exchange(
                    "What do you do before bed?", "睡覺前你會做什麼？",
                    "I brush my teeth and hug a pillow.", "我會刷牙，然後抱著枕頭。",
                    listOf(
                        Reply("I take a bath.", "我會洗澡。", R.drawable.img_bath,
                            listOf("bath", "shower"), "Splash! Nice and clean.", "潑潑水！洗得香噴噴。"),
                        Reply("I read a book.", "我會看故事書。", R.drawable.img_book, listOf("read", "book", "story"),
                            "A bedtime story. How cozy!", "睡前故事，好溫馨喔！"),
                        Reply("I hug my bear.", "我會抱抱我的小熊。", R.drawable.img_bear, listOf("bear", "hug"),
                            "Your bear is a lucky bear!", "你的小熊真幸福！"),
                        Reply("I brush my teeth.", "我會刷牙。", R.drawable.img_happy, listOf("brush", "teeth"),
                            "Sparkly clean teeth! Well done.", "牙齒亮晶晶，好棒！"),
                    ), starter = "Before bed, I",
                ),
                Exchange(
                    "Time to say good night!", "該說晚安囉！",
                    "Good night, sleep tight!", "晚安，好好睡！",
                    listOf(
                        Reply("Good night!", "晚安！", R.drawable.img_moon, listOf("night"),
                            "Good night. Sweet dreams!", "晚安，祝你有個好夢！"),
                        Reply("See you tomorrow!", "明天見！", R.drawable.img_wave, listOf("tomorrow", "see you"),
                            "See you tomorrow, my friend!", "明天見，我的好朋友！"),
                    ), starter = "Good night,",
                ),
            ),
        ),
    )

    /** Every question, including the follow-ups hanging off replies. */
    val exchanges: List<Exchange>
        get() {
            fun withFollowUps(e: Exchange): List<Exchange> =
                listOf(e) + e.replies.mapNotNull { it.followUp }.flatMap(::withFollowUps)
            return all.flatMap { it.exchanges }.flatMap(::withFollowUps)
        }

    fun byId(id: String): Chat = all.first { it.id == id }
}
