package com.example.learningenglishapp.content

/**
 * Everything Mimi can say that is not story, word or conversation text.
 * The voice refuses any line that is not listed in [Script], so no other text
 * (least of all anything a microphone heard) can ever be spoken.
 * Mandarin appears only for onboarding and teaching.
 */
object Lines {
    // --- onboarding, English and Mandarin in turn ---
    val welcome = listOf(
        "Welcome to Jojo English, Jojo! I'm Mimi, your English teacher." to
            "歡迎來到 Jojo English，Jojo！我是 Mimi，你的英文老師。",
        "Let's learn English together!" to "我們一起學英文吧！",
    )
    val chooseFriend = listOf("Choose your friend!" to "選一個好朋友吧！")
    val chooseMap = listOf("Now choose your map!" to "現在選一張地圖吧！")
    val journey = listOf(
        "Every time you learn, your friend takes one step!" to "每次上完課，好朋友就會往前走一步！",
    )

    // --- welcoming Jojo, on every screen where she arrives somewhere ---
    const val APP = "Jojo English"
    const val STORY_PLACE = "Story Time"
    const val TALK_PLACE = "Let's Talk"
    const val REVIEW_PLACE = "Review Time"
    val places = listOf(APP, STORY_PLACE, TALK_PLACE, REVIEW_PLACE)
    fun welcomeTo(place: String) = "Welcome to $place, Jojo!"
    const val I_AM_MIMI = "I'm Mimi, your English teacher."

    // --- home, map and pickers (English only) ---
    const val REST = "Time to rest your eyes. See you tomorrow!"
    const val BREAK = "Great learning! Now it's time for a break."
    const val ASK_TIME = "How long shall we learn today?"
    const val NOT_TODAY = "Not today. Please choose a shorter time."
    const val GREET = "Hello!"
    const val STICKERS = "Your stickers!"
    const val MAP_END = "You reached the end! Amazing! A new maze is waiting."
    const val MAP_STEP = "One step forward! Well done."
    fun startTime(minutes: Int) = "$minutes minutes. Let's go!"
    fun name(of: String) = "$of!"
    const val LOCKED_STICKER = "Finish a task to get this sticker."
    const val TROPHY = "Wow! You won a trophy!"
    fun nextStep(title: String) = "Next is $title. Tap the green arrow!"

    // --- review ---
    const val REVIEW = "Look what you learned! Tap one to hear it."
    const val REVIEW_EMPTY = "Finish your first step, then we can review it!"
    const val REVIEW_DONE = "Great remembering! I'm so proud of you."

    // --- lessons ---
    const val REMEMBER = "First, do you remember these?"
    const val LISTEN_AND_TAP = "Now listen, and tap the picture."
    const val CHAT_HELLO = "Let's talk together."
    const val DRAG = "Put each picture on its shadow."
    const val DRAG_ZH = "把圖片拖到它的影子上。"
    const val REWARD = "You did it! I'm so proud of you. Here is your sticker."
    const val TRY_SAYING = "Try saying:"
    const val WHOLE_SENTENCE = "Good! Let's say it all together."
    const val GOOD_TALKING = "Good talking!"
    const val NICE_TRY = "Nice try! We'll practice again."
    const val YES = "Yes!"
    fun whereIs(word: String) = "Where is the $word?"
    fun findIt(wrong: String, wanted: String) = "That is the $wrong. Find the $wanted."
    fun findItZh(wanted: String) = "找找看，哪一個是$wanted？"
    fun spell(word: String) = "Let's spell $word."
    fun lookFor(letter: Char) = "Look for ${letter.uppercaseChar()}."
    fun wordAndPhrase(word: String, phrase: String) = "$word! $phrase"

    // --- for the grown-up ---
    const val VOICE_SAMPLE = "Hello! I am your English teacher. Shall we play?"
    const val VOICE_SAMPLE_ZH = "哈囉，我們一起學英文吧！"
}
