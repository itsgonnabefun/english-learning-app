package com.example.learningenglishapp.ui

import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.widget.TextView

private val wordColor = Color.parseColor("#E8457A")
private val spokenColor = Color.parseColor("#FFE27A")

/** [sentence] with the words being learned in pink. */
fun withKeywords(sentence: String, keywords: List<String>): SpannableString {
    val result = SpannableString(sentence)
    keywords.filter { it.isNotBlank() }.forEach { keyword ->
        Regex("\\b${Regex.escape(keyword)}\\b", RegexOption.IGNORE_CASE).findAll(sentence).forEach {
            result.setSpan(
                ForegroundColorSpan(wordColor), it.range.first, it.range.last + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
        }
    }
    return result
}

/**
 * Shows [text] in [view] and says it, lighting up each word as it is spoken.
 * The light goes out when the line ends or is interrupted.
 */
fun BaseActivity.sayAlong(
    view: TextView,
    text: String,
    chinese: Boolean = false,
    keywords: List<String> = emptyList(),
    onDone: (() -> Unit)? = null,
) {
    val onWord = highlighter(view, text, keywords)
    if (chinese) voice.sayChinese(text, onWord, onDone) else voice.say(text, onWord, onDone)
}

/** Shows [text] in [view] and returns what lights up the word being spoken. */
fun highlighter(view: TextView, text: String, keywords: List<String> = emptyList()): (Int, Int) -> Unit {
    val plain = withKeywords(text, keywords)
    view.text = plain
    // An empty range means "stop highlighting".
    return { from, to ->
        if (view.text.toString() == text) {
            view.text = if (from >= to || to > text.length) plain else SpannableString(plain).apply {
                setSpan(BackgroundColorSpan(spokenColor), from, to, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(ForegroundColorSpan(wordColor), from, to, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }
}
