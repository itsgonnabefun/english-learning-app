package com.example.learningenglishapp.content

/**
 * What a new food word comes with: not what the food looks like, but what it
 * does for her body. Short, true and positive; sweets are "sometimes" food.
 */
object Foods {
    private fun fact(meaning: String, meaningZh: String, daily: String, dailyZh: String) =
        Usage(meaning, meaningZh, daily, dailyZh, health = true)

    val facts: Map<String, Usage> = mapOf(
        "apple" to fact(
            "Apples have fiber, which helps your tummy work well.", "apple 有纖維，可以幫助肚子順順的。",
            "Eating fruit every day helps keep you healthy.", "每天吃水果，身體更健康。",
        ),
        "banana" to fact(
            "Bananas give you energy to run and play.", "banana 可以給你力氣跑跑跳跳。",
            "They have potassium, which helps your muscles work.", "香蕉裡的鉀，可以幫助肌肉活動。",
        ),
        "strawberry" to fact(
            "Strawberries have vitamin C, which helps your body fight germs.", "strawberry 有維他命 C，幫身體打敗細菌。",
            "Wash fruit before you eat it to stay healthy.", "水果洗乾淨再吃，才健康。",
        ),
        "bread" to fact(
            "Bread gives your body energy to play and learn.", "bread 給身體能量，可以玩也可以學習。",
            "Brown bread has more fiber, which is good for your tummy.", "全麥麵包纖維比較多，對肚子很好。",
        ),
        "milk" to fact(
            "Milk has calcium, which helps make your bones and teeth strong.", "milk 有鈣質，讓骨頭和牙齒更強壯。",
            "It also has protein, which helps you grow.", "牛奶還有蛋白質，幫助你長大。",
        ),
        "cake" to fact(
            "Cake is a sweet treat for special days.", "cake 是特別日子吃的甜點。",
            "Too much sugar can hurt your teeth, so eat a little and then brush.", "糖吃太多會傷牙齒，吃一點點，吃完要刷牙。",
        ),
    )
}
