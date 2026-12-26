package com.hongmyeoun.goldcalc.model.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import java.text.NumberFormat

fun Int.formatWithCommas(): String {
    val numberFormat = NumberFormat.getNumberInstance()
    return numberFormat.format(this)
}

fun Long.formatWithCommas(): String {
    val numberFormat = NumberFormat.getNumberInstance()
    return numberFormat.format(this)
}

fun String.formatWithCommas(): String {
    val number = this.toIntOrNull() ?: return this
    val numberFormat = NumberFormat.getNumberInstance()
    return numberFormat.format(number)
}

fun Float.toPercentage(): String {
    return "${(this * 100).toInt()}%"
}

fun cleanTooltipHtml(htmlText: String): String {
    return htmlText
        .replace(Regex("(?i)<img[^>]*emoticon_sign_greenDot[^>]*>.*?</img>"), "• ")
        .replace(Regex("(?i)<img[^>]*emoticon_sign_greenDot[^>]*>"), "• ")
        .replace(Regex("(?i)<img[^>]*>.*?</img>"), "")
        .replace(Regex("(?i)<img[^>]*>"), "")
        .replace(Regex("(?i)</?FONT[^>]*?>"), "")
        .replace(Regex("(?i)</?[a-zA-Z](?!FONT)[^>]*?>"), "")
        .replace(Regex("(?i)<br\\s*/?>"), "\n")
}

fun htmlStyledText(htmlText: String): AnnotatedString {
    val cleanedHtml = htmlText
        .replace(Regex("(?i)<img[^>]*emoticon_sign_greenDot[^>]*>.*?</img>"), "• ")
        .replace(Regex("(?i)<img[^>]*emoticon_sign_greenDot[^>]*>"), "• ")
        .replace(Regex("(?i)<img[^>]*>.*?</img>"), "")
        .replace(Regex("(?i)<img[^>]*>"), "")
        .replace(Regex("(?i)<br\\s*/?>"), "\n")

    val annotatedString = buildAnnotatedString {
        val fontRegex = Regex("(?i)<FONT\\s+[^>]*COLOR=['\"]?#?([A-Fa-f0-9]{6})['\"]?[^>]*>(.*?)</FONT>", setOf(RegexOption.DOT_MATCHES_ALL))
        val matches = fontRegex.findAll(cleanedHtml)

        var lastIndex = 0
        for (match in matches) {
            val colorHex = match.groupValues.getOrNull(1) ?: "FFFFFF"
            val text = match.groupValues.getOrNull(2) ?: ""

            if (match.range.first > lastIndex) {
                val beforeMatchText = cleanedHtml.substring(lastIndex, match.range.first)
                appendWithCleanedText(beforeMatchText)
            }

            val color = try {
                Color(android.graphics.Color.parseColor(if (colorHex.startsWith("#")) colorHex else "#$colorHex"))
            } catch (e: Exception) {
                Color.White
            }

            withStyle(style = SpanStyle(color = color)) {
                append(text.replace(Regex("(?i)</?[a-zA-Z]+[^>]*>"), ""))
            }

            lastIndex = match.range.last + 1
        }

        if (lastIndex < cleanedHtml.length) {
            val remainingText = cleanedHtml.substring(lastIndex)
            appendWithCleanedText(remainingText)
        }
    }

    return annotatedString
}

fun extractTextFromFontTag(tag: String): String {
    val regex = Regex("<FONT[^>]*>(.*?)</FONT>")
    return regex.find(tag)?.groupValues?.get(1) ?: ""
}

// 텍스트 정리 및 줄바꿈 처리 함수
fun AnnotatedString.Builder.appendWithCleanedText(text: String) {
    val cleanedText = text
        .replace(Regex("(?i)</?FONT[^>]*?>"), "")
        .replace("||<BR>", "")
        .replace("<BR> ", "\n")
        .replace("<BR>", "\n")

    append(cleanedText)
}
