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
 */
data class Question(val ask: String, val zh: String, val frame: String, val expected: List<String>? = null)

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
                q("What's your name?", "你叫什麼名字？", "My name is {a}."),
                q("How are you today?", "你今天好嗎？", "I am {a}."),
                q("How old are you?", "你幾歲？", "I am {a} years old."),
            ),
            listOf(
                q("How do you feel today?", "你今天覺得怎麼樣？", "I feel {a}."),
                q("What do you like to do?", "你喜歡做什麼？", "I like to {a}."),
                q("What are you good at?", "你很會做什麼？", "I am good at {a}."),
            ),
            listOf(
                q("Can you tell me about yourself?", "可以介紹一下你自己嗎？", "I am a kid who likes {a}."),
                q("What makes you happy?", "什麼事讓你開心？", "I feel happy when I {a}."),
                q("What do you want to learn?", "你想學什麼？", "I want to learn {a}."),
            ),
        ),
        topic(
            "family", "My Family", R.drawable.img_heart, "mom dad sister brother grandma grandpa baby family",
            listOf(
                q("Who is in your family?", "你家裡有誰？", "I have a {a}."),
                q("Who do you love?", "你愛誰？", "I love my {a}."),
                q("Who cooks at home?", "家裡誰煮飯？", "My {a} cooks."),
            ),
            listOf(
                q("Who do you play with at home?", "你在家跟誰玩？", "I play with my {a}."),
                q("What does your mom like?", "你媽媽喜歡什麼？", "My mom likes {a}."),
                q("What do you do with your family?", "你跟家人一起做什麼？", "We {a} together."),
            ),
            listOf(
                q("What did your family do last weekend?", "你們家上週末做了什麼？", "We {a} last weekend."),
                q("How do you help at home?", "你在家怎麼幫忙？", "I help by {a}."),
                q("Why is your family special?", "你的家人為什麼很特別？", "My family is special because {a}."),
            ),
        ),
        topic(
            "pets", "My Pets", R.drawable.img_dog, "dog cat fish rabbit bird pet big small black white",
            listOf(
                q("Do you like dogs or cats?", "你喜歡狗還是貓？", "I like {a}."),
                q("What animal says woof?", "什麼動物汪汪叫？", "A {a} says woof.", "dog", "puppy"),
                q("What pet do you want?", "你想養什麼寵物？", "I want a {a}."),
            ),
            listOf(
                q("What pet would you like to have?", "你想養哪一種寵物？", "I would like a {a}."),
                q("What color is your pet?", "你的寵物是什麼顏色？", "My pet is {a}."),
                q("What does your pet eat?", "你的寵物吃什麼？", "My pet eats {a}."),
            ),
            listOf(
                q("How do you take care of a pet?", "要怎麼照顧寵物？", "I can {a} my pet."),
                q("What would you name a new puppy?", "新的小狗你要叫牠什麼？", "I would call my puppy {a}."),
                q("Why do people love pets?", "大家為什麼喜歡寵物？", "People love pets because {a}."),
            ),
        ),
        topic(
            "food", "Yummy Food", R.drawable.img_apple, "apple banana pizza rice noodles milk cake bread juice water",
            listOf(
                q("What do you like to eat?", "你喜歡吃什麼？", "I like {a}."),
                q("What do you want to drink?", "你想喝什麼？", "I want {a}."),
                q("What fruit is long and yellow?", "什麼水果長長黃黃的？", "A {a} is yellow.", "banana"),
            ),
            listOf(
                q("What did you eat for breakfast?", "你早餐吃了什麼？", "I ate {a} for breakfast."),
                q("What food don't you like?", "你不喜歡吃什麼？", "I don't like {a}."),
                q("What is your favorite snack?", "你最喜歡的點心是什麼？", "My favorite snack is {a}."),
            ),
            listOf(
                q("What would you cook for your family?", "你會煮什麼給家人？", "I would cook {a}."),
                q("What did you eat for dinner yesterday?", "你昨天晚餐吃什麼？", "I ate {a} yesterday."),
                q("Which food is good for your body?", "哪種食物對身體好？", "{a} is good for my body."),
            ),
        ),
        topic(
            "colors", "Colors and Shapes", R.drawable.img_rainbow, "red blue green yellow pink purple circle square star heart",
            listOf(
                q("What color do you like?", "你喜歡什麼顏色？", "I like {a}."),
                q("What color is a banana?", "香蕉是什麼顏色？", "A banana is {a}.", "yellow"),
                q("What color is the grass?", "草是什麼顏色？", "The grass is {a}.", "green"),
            ),
            listOf(
                q("What color are your clothes?", "你的衣服是什麼顏色？", "My clothes are {a}."),
                q("What shape is a ball?", "球是什麼形狀？", "A ball is a {a}.", "circle", "round", "sphere"),
                q("What can you see that is red?", "你看到什麼是紅色的？", "I can see a red {a}."),
            ),
            listOf(
                q("Which color makes you feel happy, and why?", "哪個顏色讓你開心？為什麼？", "{a} makes me happy."),
                q("What has a square shape at home?", "家裡什麼東西是正方形？", "The {a} is a square."),
                q("What color do you get from red and yellow?", "紅色加黃色變什麼顏色？", "Red and yellow make {a}.", "orange"),
            ),
        ),
        topic(
            "numbers", "Numbers", R.drawable.img_balloon, "one two three four five six seven eight nine ten",
            listOf(
                q("How many ears do you have?", "你有幾個耳朵？", "I have {a} ears.", "two", "2"),
                q("How many noses do you have?", "你有幾個鼻子？", "I have {a} nose.", "one", "1"),
                q("Can you count to three?", "你可以數到三嗎？", "I can count: {a}."),
            ),
            listOf(
                q("How many fingers are on one hand?", "一隻手有幾根手指？", "One hand has {a} fingers.", "five", "5"),
                q("What is two and two?", "二加二是多少？", "Two and two is {a}.", "four", "4"),
                q("How many people are in your home?", "你家有幾個人？", "There are {a} people."),
            ),
            listOf(
                q("How many days are in a week?", "一星期有幾天？", "A week has {a} days.", "seven", "7"),
                q("What is ten take away three?", "十減三是多少？", "Ten take away three is {a}.", "seven", "7"),
                q("What time do you go to bed?", "你幾點睡覺？", "I go to bed at {a}."),
            ),
        ),
        topic(
            "animals", "Animals", R.drawable.img_panda, "cat dog cow duck pig lion elephant monkey panda fish bird",
            listOf(
                q("What animal says moo?", "什麼動物哞哞叫？", "A {a} says moo.", "cow"),
                q("What animal says quack?", "什麼動物呱呱叫？", "A {a} says quack.", "duck"),
                q("What animal do you like?", "你喜歡什麼動物？", "I like {a}."),
            ),
            listOf(
                q("What is your favorite animal?", "你最喜歡什麼動物？", "My favorite animal is the {a}."),
                q("What animal has a very long nose?", "什麼動物鼻子很長？", "An {a} has a long nose.", "elephant"),
                q("Where does a fish live?", "魚住在哪裡？", "A fish lives in {a}.", "water", "sea", "ocean", "river", "tank"),
            ),
            listOf(
                q("Which animal would you like to be?", "你想變成哪種動物？", "I would like to be a {a}."),
                q("What can a monkey do?", "猴子會做什麼？", "A monkey can {a}."),
                q("What animals did you see at the zoo?", "你在動物園看過什麼？", "I saw {a} at the zoo."),
            ),
        ),
        topic(
            "school", "My School", R.drawable.img_books, "teacher friend book pencil class desk play read draw math",
            listOf(
                q("Do you like school?", "你喜歡上學嗎？", "{a}, I like school."),
                q("What do you have in your bag?", "你書包裡有什麼？", "I have a {a}."),
                q("What do you do at school?", "你在學校做什麼？", "I {a} at school."),
            ),
            listOf(
                q("What is your favorite class?", "你最喜歡什麼課？", "My favorite class is {a}."),
                q("What did you do at school today?", "你今天在學校做什麼？", "Today I {a}."),
                q("Who helps you at school?", "在學校誰會幫你？", "My {a} helps me."),
            ),
            listOf(
                q("What did you learn this week?", "你這星期學了什麼？", "This week I learned {a}."),
                q("What is hard for you at school?", "學校什麼事對你比較難？", "{a} is hard for me."),
                q("What would a great school have?", "很棒的學校應該有什麼？", "A great school has {a}."),
            ),
        ),
        topic(
            "friends", "My Friends", R.drawable.img_bear, "friend play share help fun game ball kind",
            listOf(
                q("Do you have a friend?", "你有朋友嗎？", "{a}, I have a friend."),
                q("What do you play with friends?", "你跟朋友玩什麼？", "We play {a}."),
                q("What do you say when you meet a friend?", "遇到朋友要說什麼？", "I say {a}.", "hello", "hi"),
            ),
            listOf(
                q("What do you like to do with friends?", "你喜歡跟朋友做什麼？", "We like to {a}."),
                q("How can you help a friend?", "你可以怎麼幫朋友？", "I can {a}."),
                q("What makes a good friend?", "好朋友是什麼樣子？", "A good friend is {a}."),
            ),
            listOf(
                q("Can you tell me about a fun day with friends?", "說一件跟朋友開心的事好嗎？", "We had fun when we {a}."),
                q("What would you do if a friend was sad?", "朋友難過的話，你會怎麼做？", "I would {a}."),
                q("Why is sharing important?", "分享為什麼很重要？", "Sharing is important because {a}."),
            ),
        ),
        topic(
            "routine", "My Day", R.drawable.img_clock, "wake eat brush wash play read sleep morning night",
            listOf(
                q("What do you do in the morning?", "早上你會做什麼？", "I {a} in the morning."),
                q("When do you sleep, day or night?", "你什麼時候睡覺，白天還是晚上？", "I sleep at {a}.", "night"),
                q("What do you brush?", "你會刷什麼？", "I brush my {a}."),
            ),
            listOf(
                q("What do you do after school?", "放學後你做什麼？", "After school I {a}."),
                q("What time do you wake up?", "你幾點起床？", "I wake up at {a}."),
                q("What do you do before bed?", "睡覺前做什麼？", "Before bed I {a}."),
            ),
            listOf(
                q("Can you tell me about your morning?", "說說你的早上好嗎？", "First I {a}."),
                q("What is the best part of your day?", "一天裡最棒的是什麼？", "The best part is {a}."),
                q("What did you do yesterday?", "你昨天做了什麼？", "Yesterday I {a}."),
            ),
        ),
        topic(
            "hobbies", "My Hobbies", R.drawable.img_kite, "draw sing dance swim run read play music soccer",
            listOf(
                q("Do you like to draw or sing?", "你喜歡畫畫還是唱歌？", "I like to {a}."),
                q("What can you do?", "你會做什麼？", "I can {a}."),
                q("What toy is fun to kick?", "什麼玩具踢起來很好玩？", "I kick a {a}.", "ball", "soccer"),
            ),
            listOf(
                q("What is your hobby?", "你的興趣是什麼？", "My hobby is {a}."),
                q("What sport do you like?", "你喜歡什麼運動？", "I like {a}."),
                q("Who do you do it with?", "你跟誰一起做？", "I do it with my {a}."),
            ),
            listOf(
                q("What do you want to get better at?", "你想在哪方面更厲害？", "I want to get better at {a}."),
                q("How often do you practice it?", "你多久練習一次？", "I practice {a}."),
                q("Why do you enjoy your hobby?", "你為什麼喜歡這個興趣？", "I enjoy it because {a}."),
            ),
        ),
        topic(
            "weather", "Weather", R.drawable.img_sun, "sunny rainy cloudy windy hot cold rain sun snow",
            listOf(
                q("Is it hot or cold today?", "今天熱還是冷？", "It is {a}."),
                q("What shines in the sky in the day?", "白天天空什麼在發亮？", "The {a} shines.", "sun"),
                q("What do you use in the rain?", "下雨要用什麼？", "I use an {a}.", "umbrella", "raincoat"),
            ),
            listOf(
                q("What is the weather like today?", "今天天氣怎麼樣？", "Today is {a}."),
                q("What weather do you like?", "你喜歡什麼天氣？", "I like {a} days."),
                q("What do you wear on a cold day?", "天冷的時候穿什麼？", "I wear a {a}."),
            ),
            listOf(
                q("What do you do on a rainy day?", "下雨天你做什麼？", "On rainy days I {a}."),
                q("Which season do you like best, and why?", "你最喜歡哪個季節？為什麼？", "I like {a} best."),
                q("What happens before a big storm?", "大風雨來之前會怎樣？", "Before a storm, {a}."),
            ),
        ),
        topic(
            "shopping", "Shopping", R.drawable.img_basket, "buy shop money apple toy milk bread please thank",
            listOf(
                q("What do you want to buy?", "你想買什麼？", "I want a {a}."),
                q("What do you say when you get your bag?", "拿到袋子要說什麼？", "I say {a}.", "thank", "thanks"),
                q("Do you want an apple or a banana?", "你要蘋果還是香蕉？", "I want a {a}."),
            ),
            listOf(
                q("What would you like to buy today?", "你今天想買什麼？", "I would like {a}."),
                q("Where do you buy bread?", "麵包要去哪裡買？", "I buy bread at the {a}.", "bakery", "shop", "store", "supermarket"),
                q("How many apples do you need?", "你需要幾顆蘋果？", "I need {a} apples."),
            ),
            listOf(
                q("If you had ten dollars, what would you buy?", "如果你有十塊錢，會買什麼？", "I would buy {a}."),
                q("How do you ask the price politely?", "要怎麼有禮貌地問價錢？", "Excuse me, {a}?"),
                q("What was the last thing your family bought?", "你們家最近買了什麼？", "We bought {a}."),
            ),
        ),
        topic(
            "restaurant", "At a Restaurant", R.drawable.img_cake, "menu water juice rice noodles soup pizza please yummy",
            listOf(
                q("What would you like to eat?", "你想吃什麼？", "{a}, please."),
                q("What would you like to drink?", "你想喝什麼？", "{a}, please."),
                q("Is it yummy?", "好吃嗎？", "{a}, it is yummy."),
            ),
            listOf(
                q("Can I take your order?", "可以幫你點餐了嗎？", "I would like {a}, please."),
                q("What do you want for dessert?", "甜點想吃什麼？", "I want {a} for dessert."),
                q("How is your food?", "你的餐點好吃嗎？", "My food is {a}."),
            ),
            listOf(
                q("How would you order a meal for your family?", "你會怎麼幫家人點餐？", "Could we have {a}, please?"),
                q("What is your favorite restaurant food?", "在餐廳最喜歡吃什麼？", "My favorite is {a}."),
                q("What do you say if you need a spoon?", "需要湯匙時要怎麼說？", "Could I have a {a}, please?", "spoon"),
            ),
        ),
        topic(
            "playground", "At the Playground", R.drawable.img_ball, "slide swing run jump climb ball play fun push",
            listOf(
                q("Do you like the slide or the swing?", "你喜歡溜滑梯還是盪鞦韆？", "I like the {a}."),
                q("What can you do at the playground?", "在遊樂場可以做什麼？", "I can {a}."),
                q("What do you throw and catch?", "什麼東西可以丟和接？", "I throw a {a}.", "ball"),
            ),
            listOf(
                q("What do you like to play outside?", "你喜歡在外面玩什麼？", "I like to play {a}."),
                q("How do you ask to join a game?", "想一起玩要怎麼說？", "Can I {a}?"),
                q("What do you say after someone helps you?", "別人幫你之後要說什麼？", "I say {a}.", "thank", "thanks"),
            ),
            listOf(
                q("Can you explain your favorite game?", "可以說明你最喜歡的遊戲嗎？", "In my game, we {a}."),
                q("What would you build at a new playground?", "新的遊樂場你想蓋什麼？", "I would build {a}."),
                q("How can we stay safe while playing?", "玩的時候怎麼保持安全？", "We should {a}."),
            ),
        ),
        topic(
            "vacation", "Going on Vacation", R.drawable.img_island, "beach mountain plane train car swim sea trip hotel",
            listOf(
                q("Do you like the beach?", "你喜歡海邊嗎？", "{a}, I like the beach."),
                q("What can fly in the sky and take us far?", "什麼會在天上飛、帶我們去很遠？", "A {a} can fly.", "plane", "airplane"),
                q("What do you see at the sea?", "在海邊看到什麼？", "I see a {a}."),
            ),
            listOf(
                q("Where do you want to go?", "你想去哪裡？", "I want to go to {a}."),
                q("What will you bring on a trip?", "旅行你會帶什麼？", "I will bring my {a}."),
                q("How will you get there?", "你要怎麼去？", "I will go by {a}."),
            ),
            listOf(
                q("Can you tell me about a trip you took?", "說一次你去旅行的事好嗎？", "On my trip, I {a}."),
                q("What would you do on a beach holiday?", "去海邊度假你會做什麼？", "I would {a}."),
                q("Which is better, mountains or the sea?", "山上和海邊哪個好？", "I think {a} is better."),
            ),
        ),
        topic(
            "toys", "My Toys", R.drawable.img_gift, "ball car bear doll robot kite blocks balloon train",
            listOf(
                q("What toy do you like?", "你喜歡什麼玩具？", "I like my {a}."),
                q("What toy can bounce?", "什麼玩具會彈？", "A {a} can bounce.", "ball"),
                q("What color is your toy?", "你的玩具是什麼顏色？", "My toy is {a}."),
            ),
            listOf(
                q("What is your favorite toy?", "你最喜歡的玩具是什麼？", "My favorite toy is my {a}."),
                q("Is your toy big or small?", "你的玩具大還是小？", "My toy is {a}."),
                q("What can your toy do?", "你的玩具會做什麼？", "My toy can {a}."),
            ),
            listOf(
                q("If you could invent a toy, what would it do?", "如果你發明玩具，它會做什麼？", "My toy would {a}."),
                q("Who gave you your favorite toy?", "最喜歡的玩具是誰給你的？", "My {a} gave it to me."),
                q("Why do you like that toy?", "為什麼喜歡那個玩具？", "I like it because {a}."),
            ),
        ),
        topic(
            "weekend", "My Weekend", R.drawable.img_balloon, "park zoo home play visit watch ride draw family",
            listOf(
                q("Do you like the park?", "你喜歡公園嗎？", "{a}, I like the park."),
                q("What do you do on Sunday?", "星期天你做什麼？", "I {a}."),
                q("Who do you go out with?", "你跟誰出去玩？", "I go with my {a}."),
            ),
            listOf(
                q("What do you do on the weekend?", "週末你做什麼？", "On the weekend I {a}."),
                q("Where do you like to go?", "你喜歡去哪裡？", "I like to go to the {a}."),
                q("What do you play there?", "在那裡玩什麼？", "I play {a} there."),
            ),
            listOf(
                q("What did you do last weekend?", "你上週末做了什麼？", "Last weekend I {a}."),
                q("Who did you go with?", "你跟誰一起去？", "I went with my {a}."),
                q("What will you do next weekend?", "下週末你要做什麼？", "Next weekend I will {a}."),
            ),
        ),
        topic(
            "if", "What Would You Do?", R.drawable.img_unicorn, "fly swim help share find give magic",
            listOf(
                q("If you were a bird, would you fly?", "如果你是小鳥，你會飛嗎？", "{a}, I would fly."),
                q("If you are hungry, what do you eat?", "肚子餓的時候吃什麼？", "I eat {a}."),
                q("If it rains, what do you take?", "下雨的話帶什麼？", "I take an {a}.", "umbrella", "raincoat"),
            ),
            listOf(
                q("What would you do if you could fly?", "如果你會飛，要做什麼？", "I would {a}."),
                q("What would you do if you found a puppy?", "如果你發現一隻小狗呢？", "I would {a}."),
                q("What would you do with a magic wand?", "有魔法棒你會做什麼？", "I would make {a}."),
            ),
            listOf(
                q("If you could go anywhere, where would you go?", "如果哪裡都能去，你去哪？", "I would go to {a}."),
                q("What would you do if you were the teacher?", "如果你是老師，會做什麼？", "If I were the teacher, I would {a}."),
                q("If you had a robot, how would it help you?", "有機器人的話，它怎麼幫你？", "My robot would {a}."),
            ),
        ),
        topic(
            "story", "Story Time", R.drawable.img_book, "bunny bear forest house friend find run happy end",
            listOf(
                q("Let's make a story! Who is in it?", "我們來編故事！裡面有誰？", "There is a {a}."),
                q("Where does the story happen?", "故事在哪裡發生？", "It is in the {a}."),
                q("Is your story happy or sad?", "你的故事開心還是難過？", "It is a {a} story."),
            ),
            listOf(
                q("Who is the hero of your story?", "你故事裡的主角是誰？", "The hero is a {a}."),
                q("What does the hero find?", "主角發現了什麼？", "The hero finds a {a}."),
                q("What happens next?", "接下來發生什麼事？", "Then the hero {a}."),
            ),
            listOf(
                q("Once upon a time, who lived in the forest?", "很久很久以前，森林裡住著誰？", "Once upon a time, a {a} lived there."),
                q("What problem did they have?", "他們遇到什麼問題？", "The problem was {a}."),
                q("How does your story end?", "你的故事怎麼結束？", "In the end, {a}."),
            ),
        ),
    )

    fun byId(id: String) = all.first { it.id == id }
}
