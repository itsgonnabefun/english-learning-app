package com.example.learningenglishapp.teacher

import com.example.learningenglishapp.R

enum class Level(val number: Int, val ages: String, val label: String, val onlineTurns: Int) {
    ONE(1, "4–6", "Beginner", 6),
    TWO(2, "7–8", "Elementary", 8),
    THREE(3, "9–10", "Explorer", 10);

    companion object {
        fun of(number: Int) = entries.firstOrNull { it.number == number } ?: ONE
    }
}

/**
 * One question of the offline teacher.
 *
 * @param frame the whole sentence to practise; {a} is what she answered
 * @param expected if the question has a right answer, the words that count
 * @param example an answer to offer when she has none, for questions without a right one
 */
data class Question(
    val ask: String,
    val zh: String,
    val frame: String,
    val expected: List<String>? = null,
    val example: String = expected?.first().orEmpty(),
) {
    fun eg(answer: String) = copy(example = answer)
}

/** @param words vocabulary of the topic, used for progress */
data class Topic(
    val id: String,
    val title: String,
    val image: Int,
    val words: List<String>,
    val levels: List<List<Question>>,
) {
    fun questions(level: Level) = levels[level.number - 1]
}

private fun q(ask: String, zh: String, frame: String, vararg expected: String) =
    Question(ask, zh, frame, expected.toList().ifEmpty { null })

private fun topic(id: String, title: String, image: Int, words: String, one: List<Question>, two: List<Question>, three: List<Question>) =
    Topic(id, title, image, words.split(" "), listOf(one, two, three))

object Topics {
    val all: List<Topic> = listOf(
        topic(
            "me", "All About Me", R.drawable.img_happy, "name happy sad good five six seven boy girl",
            listOf(
                q("What's your name?", "你叫什麼名字？", "My name is {a}.").eg("Amy"),
                q("How are you today?", "你今天好嗎？", "I am {a}.").eg("happy"),
                q("How old are you?", "你幾歲？", "I am {a} years old.").eg("five"),
            ),
            listOf(
                q("How do you feel today?", "你今天覺得怎麼樣？", "I feel {a}.").eg("good"),
                q("What do you like to do?", "你喜歡做什麼？", "I like to {a}.").eg("draw"),
                q("What are you good at?", "你很會做什麼？", "I am good at {a}.").eg("singing"),
            ),
            listOf(
                q("Can you tell me about yourself?", "可以介紹一下你自己嗎？", "I am a kid who likes {a}.").eg("drawing"),
                q("What makes you happy?", "什麼事讓你開心？", "I feel happy when I {a}.").eg("play"),
                q("What do you want to learn?", "你想學什麼？", "I want to learn {a}.").eg("English"),
            ),
        ),
        topic(
            "family", "My Family", R.drawable.img_heart, "mom dad sister brother grandma grandpa baby family",
            listOf(
                q("Who is in your family?", "你家裡有誰？", "I have a {a}.").eg("mom"),
                q("Who do you love?", "你愛誰？", "I love my {a}.").eg("mom"),
                q("Who cooks at home?", "家裡誰煮飯？", "My {a} cooks.").eg("dad"),
            ),
            listOf(
                q("Who do you play with at home?", "你在家跟誰玩？", "I play with my {a}.").eg("sister"),
                q("What does your mom like?", "你媽媽喜歡什麼？", "My mom likes {a}.").eg("flowers"),
                q("What do you do with your family?", "你跟家人一起做什麼？", "We {a} together.").eg("cook"),
            ),
            listOf(
                q("What did your family do last weekend?", "你們家上週末做了什麼？", "We {a} last weekend.").eg("went to the park"),
                q("How do you help at home?", "你在家怎麼幫忙？", "I help by {a}.").eg("cleaning"),
                q("Why is your family special?", "你的家人為什麼很特別？", "My family is special because {a}.").eg("they love me"),
            ),
        ),
        topic(
            "pets", "My Pets", R.drawable.img_dog, "dog cat fish rabbit bird pet big small black white",
            listOf(
                q("Do you like dogs or cats?", "你喜歡狗還是貓？", "I like {a}.").eg("cats"),
                q("What animal says woof?", "什麼動物汪汪叫？", "A {a} says woof.", "dog", "puppy"),
                q("What pet do you want?", "你想養什麼寵物？", "I want a {a}.").eg("dog"),
            ),
            listOf(
                q("What pet would you like to have?", "你想養哪一種寵物？", "I would like a {a}.").eg("rabbit"),
                q("What color is your pet?", "你的寵物是什麼顏色？", "My pet is {a}.").eg("white"),
                q("What does your pet eat?", "你的寵物吃什麼？", "My pet eats {a}.").eg("fish"),
            ),
            listOf(
                q("How do you take care of a pet?", "要怎麼照顧寵物？", "I can {a} my pet.").eg("feed"),
                q("What would you name a new puppy?", "新的小狗你要叫牠什麼？", "I would call my puppy {a}.").eg("Lucky"),
                q("Why do people love pets?", "大家為什麼喜歡寵物？", "People love pets because {a}.").eg("they are cute"),
            ),
        ),
        topic(
            "food", "Yummy Food", R.drawable.img_apple, "apple banana pizza rice noodles milk cake bread juice water",
            listOf(
                q("What do you like to eat?", "你喜歡吃什麼？", "I like {a}.").eg("rice"),
                q("What do you want to drink?", "你想喝什麼？", "I want {a}.").eg("water"),
                q("What fruit is long and yellow?", "什麼水果長長黃黃的？", "A {a} is yellow.", "banana"),
            ),
            listOf(
                q("What did you eat for breakfast?", "你早餐吃了什麼？", "I ate {a} for breakfast.").eg("bread"),
                q("What food don't you like?", "你不喜歡吃什麼？", "I don't like {a}.").eg("onions"),
                q("What is your favorite snack?", "你最喜歡的點心是什麼？", "My favorite snack is {a}.").eg("cookies"),
            ),
            listOf(
                q("What would you cook for your family?", "你會煮什麼給家人？", "I would cook {a}.").eg("noodles"),
                q("What did you eat for dinner yesterday?", "你昨天晚餐吃什麼？", "I ate {a} yesterday.").eg("rice"),
                q("Which food is good for your body?", "哪種食物對身體好？", "{a} is good for my body.").eg("an apple"),
            ),
        ),
        topic(
            "colors", "Colors and Shapes", R.drawable.img_rainbow, "red blue green yellow pink purple circle square star heart",
            listOf(
                q("What color do you like?", "你喜歡什麼顏色？", "I like {a}.").eg("blue"),
                q("What color is a banana?", "香蕉是什麼顏色？", "A banana is {a}.", "yellow"),
                q("What color is the grass?", "草是什麼顏色？", "The grass is {a}.", "green"),
            ),
            listOf(
                q("What color are your clothes?", "你的衣服是什麼顏色？", "My clothes are {a}.").eg("pink"),
                q("What shape is a ball?", "球是什麼形狀？", "A ball is a {a}.", "circle", "round", "sphere"),
                q("What can you see that is red?", "你看到什麼是紅色的？", "I can see a red {a}.").eg("apple"),
            ),
            listOf(
                q("Which color makes you feel happy, and why?", "哪個顏色讓你開心？為什麼？", "{a} makes me happy.").eg("yellow"),
                q("What has a square shape at home?", "家裡什麼東西是正方形？", "The {a} is a square.").eg("window"),
                q("What color do you get from red and yellow?", "紅色加黃色變什麼顏色？", "Red and yellow make {a}.", "orange"),
            ),
        ),
        topic(
            "numbers", "Numbers", R.drawable.img_balloon, "one two three four five six seven eight nine ten",
            listOf(
                q("How many ears do you have?", "你有幾個耳朵？", "I have {a} ears.", "two", "2"),
                q("How many noses do you have?", "你有幾個鼻子？", "I have {a} nose.", "one", "1"),
                q("Can you count to three?", "你可以數到三嗎？", "I can count: {a}.").eg("one two three"),
            ),
            listOf(
                q("How many fingers are on one hand?", "一隻手有幾根手指？", "One hand has {a} fingers.", "five", "5"),
                q("What is two and two?", "二加二是多少？", "Two and two is {a}.", "four", "4"),
                q("How many people are in your home?", "你家有幾個人？", "There are {a} people.").eg("four"),
            ),
            listOf(
                q("How many days are in a week?", "一星期有幾天？", "A week has {a} days.", "seven", "7"),
                q("What is ten take away three?", "十減三是多少？", "Ten take away three is {a}.", "seven", "7"),
                q("What time do you go to bed?", "你幾點睡覺？", "I go to bed at {a}.").eg("nine"),
            ),
        ),
        topic(
            "animals", "Animals", R.drawable.img_panda, "cat dog cow duck pig lion elephant monkey panda fish bird",
            listOf(
                q("What animal says moo?", "什麼動物哞哞叫？", "A {a} says moo.", "cow"),
                q("What animal says quack?", "什麼動物呱呱叫？", "A {a} says quack.", "duck"),
                q("What animal do you like?", "你喜歡什麼動物？", "I like {a}.").eg("dogs"),
            ),
            listOf(
                q("What is your favorite animal?", "你最喜歡什麼動物？", "My favorite animal is the {a}.").eg("panda"),
                q("What animal has a very long nose?", "什麼動物鼻子很長？", "An {a} has a long nose.", "elephant"),
                q("Where does a fish live?", "魚住在哪裡？", "A fish lives in {a}.", "water", "sea", "ocean", "river", "tank"),
            ),
            listOf(
                q("Which animal would you like to be?", "你想變成哪種動物？", "I would like to be a {a}.").eg("bird"),
                q("What can a monkey do?", "猴子會做什麼？", "A monkey can {a}.").eg("climb"),
                q("What animals did you see at the zoo?", "你在動物園看過什麼？", "I saw {a} at the zoo.").eg("lions"),
            ),
        ),
        topic(
            "school", "My School", R.drawable.img_books, "teacher friend book pencil class desk play read draw math",
            listOf(
                q("Do you like school?", "你喜歡上學嗎？", "{a}, I like school.").eg("yes"),
                q("What do you have in your bag?", "你書包裡有什麼？", "I have a {a}.").eg("book"),
                q("What do you do at school?", "你在學校做什麼？", "I {a} at school.").eg("read"),
            ),
            listOf(
                q("What is your favorite class?", "你最喜歡什麼課？", "My favorite class is {a}.").eg("music"),
                q("What did you do at school today?", "你今天在學校做什麼？", "Today I {a}.").eg("played"),
                q("Who helps you at school?", "在學校誰會幫你？", "My {a} helps me.").eg("teacher"),
            ),
            listOf(
                q("What did you learn this week?", "你這星期學了什麼？", "This week I learned {a}.").eg("English"),
                q("What is hard for you at school?", "學校什麼事對你比較難？", "{a} is hard for me.").eg("math"),
                q("What would a great school have?", "很棒的學校應該有什麼？", "A great school has {a}.").eg("a big playground"),
            ),
        ),
        topic(
            "friends", "My Friends", R.drawable.img_bear, "friend play share help fun game ball kind",
            listOf(
                q("Do you have a friend?", "你有朋友嗎？", "{a}, I have a friend.").eg("yes"),
                q("What do you play with friends?", "你跟朋友玩什麼？", "We play {a}.").eg("ball"),
                q("What do you say when you meet a friend?", "遇到朋友要說什麼？", "I say {a}.", "hello", "hi"),
            ),
            listOf(
                q("What do you like to do with friends?", "你喜歡跟朋友做什麼？", "We like to {a}.").eg("play games"),
                q("How can you help a friend?", "你可以怎麼幫朋友？", "I can {a}.").eg("share"),
                q("What makes a good friend?", "好朋友是什麼樣子？", "A good friend is {a}.").eg("kind"),
            ),
            listOf(
                q("Can you tell me about a fun day with friends?", "說一件跟朋友開心的事好嗎？", "We had fun when we {a}.").eg("played games"),
                q("What would you do if a friend was sad?", "朋友難過的話，你會怎麼做？", "I would {a}.").eg("give a hug"),
                q("Why is sharing important?", "分享為什麼很重要？", "Sharing is important because {a}.").eg("it makes friends happy"),
            ),
        ),
        topic(
            "routine", "My Day", R.drawable.img_clock, "wake eat brush wash play read sleep morning night",
            listOf(
                q("What do you do in the morning?", "早上你會做什麼？", "I {a} in the morning.").eg("eat"),
                q("When do you sleep, day or night?", "你什麼時候睡覺，白天還是晚上？", "I sleep at {a}.", "night"),
                q("What do you brush?", "你會刷什麼？", "I brush my {a}.").eg("teeth"),
            ),
            listOf(
                q("What do you do after school?", "放學後你做什麼？", "After school I {a}.").eg("play"),
                q("What time do you wake up?", "你幾點起床？", "I wake up at {a}.").eg("seven"),
                q("What do you do before bed?", "睡覺前做什麼？", "Before bed I {a}.").eg("read"),
            ),
            listOf(
                q("Can you tell me about your morning?", "說說你的早上好嗎？", "First I {a}.").eg("eat breakfast"),
                q("What is the best part of your day?", "一天裡最棒的是什麼？", "The best part is {a}.").eg("playing"),
                q("What did you do yesterday?", "你昨天做了什麼？", "Yesterday I {a}.").eg("drew a picture"),
            ),
        ),
        topic(
            "hobbies", "My Hobbies", R.drawable.img_kite, "draw sing dance swim run read play music soccer",
            listOf(
                q("Do you like to draw or sing?", "你喜歡畫畫還是唱歌？", "I like to {a}.").eg("draw"),
                q("What can you do?", "你會做什麼？", "I can {a}.").eg("jump"),
                q("What toy is fun to kick?", "什麼玩具踢起來很好玩？", "I kick a {a}.", "ball", "soccer"),
            ),
            listOf(
                q("What is your hobby?", "你的興趣是什麼？", "My hobby is {a}.").eg("drawing"),
                q("What sport do you like?", "你喜歡什麼運動？", "I like {a}.").eg("swimming"),
                q("Who do you do it with?", "你跟誰一起做？", "I do it with my {a}.").eg("dad"),
            ),
            listOf(
                q("What do you want to get better at?", "你想在哪方面更厲害？", "I want to get better at {a}.").eg("dancing"),
                q("How often do you practice it?", "你多久練習一次？", "I practice {a}.").eg("every day"),
                q("Why do you enjoy your hobby?", "你為什麼喜歡這個興趣？", "I enjoy it because {a}.").eg("it is fun"),
            ),
        ),
        topic(
            "weather", "Weather", R.drawable.img_sun, "sunny rainy cloudy windy hot cold rain sun snow",
            listOf(
                q("Is it hot or cold today?", "今天熱還是冷？", "It is {a}.").eg("hot"),
                q("What shines in the sky in the day?", "白天天空什麼在發亮？", "The {a} shines.", "sun"),
                q("What do you use in the rain?", "下雨要用什麼？", "I use an {a}.", "umbrella", "raincoat"),
            ),
            listOf(
                q("What is the weather like today?", "今天天氣怎麼樣？", "Today is {a}.").eg("sunny"),
                q("What weather do you like?", "你喜歡什麼天氣？", "I like {a} days.").eg("sunny"),
                q("What do you wear on a cold day?", "天冷的時候穿什麼？", "I wear a {a}.").eg("jacket"),
            ),
            listOf(
                q("What do you do on a rainy day?", "下雨天你做什麼？", "On rainy days I {a}.").eg("read books"),
                q("Which season do you like best, and why?", "你最喜歡哪個季節？為什麼？", "I like {a} best.").eg("summer"),
                q("What happens before a big storm?", "大風雨來之前會怎樣？", "Before a storm, {a}.").eg("the sky gets dark"),
            ),
        ),
        topic(
            "shopping", "Shopping", R.drawable.img_basket, "buy shop money apple toy milk bread please thank",
            listOf(
                q("What do you want to buy?", "你想買什麼？", "I want a {a}.").eg("ball"),
                q("What do you say when you get your bag?", "拿到袋子要說什麼？", "I say {a}.", "thank", "thanks"),
                q("Do you want an apple or a banana?", "你要蘋果還是香蕉？", "I want a {a}.").eg("banana"),
            ),
            listOf(
                q("What would you like to buy today?", "你今天想買什麼？", "I would like {a}.").eg("a toy"),
                q("Where do you buy bread?", "麵包要去哪裡買？", "I buy bread at the {a}.", "bakery", "shop", "store", "supermarket"),
                q("How many apples do you need?", "你需要幾顆蘋果？", "I need {a} apples.").eg("two"),
            ),
            listOf(
                q("If you had ten dollars, what would you buy?", "如果你有十塊錢，會買什麼？", "I would buy {a}.").eg("a book"),
                q("How do you ask the price politely?", "要怎麼有禮貌地問價錢？", "Excuse me, {a}?").eg("how much is the ball"),
                q("What was the last thing your family bought?", "你們家最近買了什麼？", "We bought {a}.").eg("milk"),
            ),
        ),
        topic(
            "restaurant", "At a Restaurant", R.drawable.img_cake, "menu water juice rice noodles soup pizza please yummy",
            listOf(
                q("What would you like to eat?", "你想吃什麼？", "{a}, please.").eg("Noodles"),
                q("What would you like to drink?", "你想喝什麼？", "{a}, please.").eg("Juice"),
                q("Is it yummy?", "好吃嗎？", "{a}, it is yummy.").eg("Yes"),
            ),
            listOf(
                q("Can I take your order?", "可以幫你點餐了嗎？", "I would like {a}, please.").eg("rice"),
                q("What do you want for dessert?", "甜點想吃什麼？", "I want {a} for dessert.").eg("cake"),
                q("How is your food?", "你的餐點好吃嗎？", "My food is {a}.").eg("yummy"),
            ),
            listOf(
                q("How would you order a meal for your family?", "你會怎麼幫家人點餐？", "Could we have {a}, please?").eg("four bowls of noodles"),
                q("What is your favorite restaurant food?", "在餐廳最喜歡吃什麼？", "My favorite is {a}.").eg("pizza"),
                q("What do you say if you need a spoon?", "需要湯匙時要怎麼說？", "Could I have a {a}, please?", "spoon"),
            ),
        ),
        topic(
            "playground", "At the Playground", R.drawable.img_ball, "slide swing run jump climb ball play fun push",
            listOf(
                q("Do you like the slide or the swing?", "你喜歡溜滑梯還是盪鞦韆？", "I like the {a}.").eg("slide"),
                q("What can you do at the playground?", "在遊樂場可以做什麼？", "I can {a}.").eg("run"),
                q("What do you throw and catch?", "什麼東西可以丟和接？", "I throw a {a}.", "ball"),
            ),
            listOf(
                q("What do you like to play outside?", "你喜歡在外面玩什麼？", "I like to play {a}.").eg("ball"),
                q("How do you ask to join a game?", "想一起玩要怎麼說？", "Can I {a}?").eg("play with you"),
                q("What do you say after someone helps you?", "別人幫你之後要說什麼？", "I say {a}.", "thank", "thanks"),
            ),
            listOf(
                q("Can you explain your favorite game?", "可以說明你最喜歡的遊戲嗎？", "In my game, we {a}.").eg("run and hide"),
                q("What would you build at a new playground?", "新的遊樂場你想蓋什麼？", "I would build {a}.").eg("a big slide"),
                q("How can we stay safe while playing?", "玩的時候怎麼保持安全？", "We should {a}.").eg("be careful"),
            ),
        ),
        topic(
            "vacation", "Going on Vacation", R.drawable.img_island, "beach mountain plane train car swim sea trip hotel",
            listOf(
                q("Do you like the beach?", "你喜歡海邊嗎？", "{a}, I like the beach.").eg("Yes"),
                q("What can fly in the sky and take us far?", "什麼會在天上飛、帶我們去很遠？", "A {a} can fly.", "plane", "airplane"),
                q("What do you see at the sea?", "在海邊看到什麼？", "I see a {a}.").eg("fish"),
            ),
            listOf(
                q("Where do you want to go?", "你想去哪裡？", "I want to go to {a}.").eg("Japan"),
                q("What will you bring on a trip?", "旅行你會帶什麼？", "I will bring my {a}.").eg("bear"),
                q("How will you get there?", "你要怎麼去？", "I will go by {a}.").eg("plane"),
            ),
            listOf(
                q("Can you tell me about a trip you took?", "說一次你去旅行的事好嗎？", "On my trip, I {a}.").eg("saw the sea"),
                q("What would you do on a beach holiday?", "去海邊度假你會做什麼？", "I would {a}.").eg("swim"),
                q("Which is better, mountains or the sea?", "山上和海邊哪個好？", "I think {a} is better.").eg("the sea"),
            ),
        ),
        topic(
            "toys", "My Toys", R.drawable.img_gift, "ball car bear doll robot kite blocks balloon train",
            listOf(
                q("What toy do you like?", "你喜歡什麼玩具？", "I like my {a}.").eg("doll"),
                q("What toy can bounce?", "什麼玩具會彈？", "A {a} can bounce.", "ball"),
                q("What color is your toy?", "你的玩具是什麼顏色？", "My toy is {a}.").eg("brown"),
            ),
            listOf(
                q("What is your favorite toy?", "你最喜歡的玩具是什麼？", "My favorite toy is my {a}.").eg("robot"),
                q("Is your toy big or small?", "你的玩具大還是小？", "My toy is {a}.").eg("small"),
                q("What can your toy do?", "你的玩具會做什麼？", "My toy can {a}.").eg("fly"),
            ),
            listOf(
                q("If you could invent a toy, what would it do?", "如果你發明玩具，它會做什麼？", "My toy would {a}.").eg("sing"),
                q("Who gave you your favorite toy?", "最喜歡的玩具是誰給你的？", "My {a} gave it to me.").eg("grandma"),
                q("Why do you like that toy?", "為什麼喜歡那個玩具？", "I like it because {a}.").eg("it is soft"),
            ),
        ),
        topic(
            "weekend", "My Weekend", R.drawable.img_balloon, "park zoo home play visit watch ride draw family",
            listOf(
                q("Do you like the park?", "你喜歡公園嗎？", "{a}, I like the park.").eg("Yes"),
                q("What do you do on Sunday?", "星期天你做什麼？", "I {a}.").eg("play"),
                q("Who do you go out with?", "你跟誰出去玩？", "I go with my {a}.").eg("dad"),
            ),
            listOf(
                q("What do you do on the weekend?", "週末你做什麼？", "On the weekend I {a}.").eg("draw"),
                q("Where do you like to go?", "你喜歡去哪裡？", "I like to go to the {a}.").eg("zoo"),
                q("What do you play there?", "在那裡玩什麼？", "I play {a} there.").eg("ball"),
            ),
            listOf(
                q("What did you do last weekend?", "你上週末做了什麼？", "Last weekend I {a}.").eg("went to the park"),
                q("Who did you go with?", "你跟誰一起去？", "I went with my {a}.").eg("mom"),
                q("What will you do next weekend?", "下週末你要做什麼？", "Next weekend I will {a}.").eg("visit grandma"),
            ),
        ),
        topic(
            "if", "What Would You Do?", R.drawable.img_unicorn, "fly swim help share find give magic",
            listOf(
                q("If you were a bird, would you fly?", "如果你是小鳥，你會飛嗎？", "{a}, I would fly.").eg("Yes"),
                q("If you are hungry, what do you eat?", "肚子餓的時候吃什麼？", "I eat {a}.").eg("bread"),
                q("If it rains, what do you take?", "下雨的話帶什麼？", "I take an {a}.", "umbrella", "raincoat"),
            ),
            listOf(
                q("What would you do if you could fly?", "如果你會飛，要做什麼？", "I would {a}.").eg("visit the clouds"),
                q("What would you do if you found a puppy?", "如果你發現一隻小狗呢？", "I would {a}.").eg("take care of it"),
                q("What would you do with a magic wand?", "有魔法棒你會做什麼？", "I would make {a}.").eg("a big cake"),
            ),
            listOf(
                q("If you could go anywhere, where would you go?", "如果哪裡都能去，你去哪？", "I would go to {a}.").eg("the moon"),
                q("What would you do if you were the teacher?", "如果你是老師，會做什麼？", "If I were the teacher, I would {a}.").eg("read a story"),
                q("If you had a robot, how would it help you?", "有機器人的話，它怎麼幫你？", "My robot would {a}.").eg("clean my room"),
            ),
        ),
        topic(
            "story", "Story Time", R.drawable.img_book, "bunny bear forest house friend find run happy end",
            listOf(
                q("Let's make a story! Who is in it?", "我們來編故事！裡面有誰？", "There is a {a}.").eg("bunny"),
                q("Where does the story happen?", "故事在哪裡發生？", "It is in the {a}.").eg("forest"),
                q("Is your story happy or sad?", "你的故事開心還是難過？", "It is a {a} story.").eg("happy"),
            ),
            listOf(
                q("Who is the hero of your story?", "你故事裡的主角是誰？", "The hero is a {a}.").eg("bear"),
                q("What does the hero find?", "主角發現了什麼？", "The hero finds a {a}.").eg("star"),
                q("What happens next?", "接下來發生什麼事？", "Then the hero {a}.").eg("goes home"),
            ),
            listOf(
                q("Once upon a time, who lived in the forest?", "很久很久以前，森林裡住著誰？", "Once upon a time, a {a} lived there.").eg("rabbit"),
                q("What problem did they have?", "他們遇到什麼問題？", "The problem was {a}.").eg("the rain"),
                q("How does your story end?", "你的故事怎麼結束？", "In the end, {a}.").eg("they are happy"),
            ),
        ),
    )

    fun byId(id: String) = all.first { it.id == id }
}
