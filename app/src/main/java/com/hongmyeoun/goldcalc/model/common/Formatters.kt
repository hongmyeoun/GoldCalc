package com.hongmyeoun.goldcalc.model.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import java.text.NumberFormat
import java.util.regex.Pattern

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
        .replace(Regex("(?i)<br\\s*/?>"), "\n")
}

fun htmlStyledText(htmlText: String): AnnotatedString {
    val cleanedHtml = cleanTooltipHtml(htmlText)
    val annotatedString = buildAnnotatedString {
        // 정규식 패턴: <FONT COLOR=...> 태그 찾기 (# 유무 상관없이 처리)
        val fontRegex = Pattern.compile("<FONT\\s+COLOR=['\"]?#?(.*?)['\"]?>(.*?)</FONT>", Pattern.CASE_INSENSITIVE)
        val matcher = fontRegex.matcher(cleanedHtml)

        var lastIndex = 0
        while (matcher.find()) {
            val colorHex = matcher.group(1) ?: "FFFFFF"
            val text = matcher.group(2) ?: ""

            // 매칭 전에 있는 텍스트 처리
            if (matcher.start() > lastIndex) {
                val beforeMatchText = cleanedHtml.substring(lastIndex, matcher.start())
                appendWithNewlineHandling(beforeMatchText)
            }

            // 매칭된 컬러 텍스트 처리
            val color = try {
                Color(android.graphics.Color.parseColor(if (colorHex.startsWith("#")) colorHex else "#$colorHex"))
            } catch (e: Exception) {
                Color.White
            }

            withStyle(style = SpanStyle(color = color)) {
                append(text)
            }

            lastIndex = matcher.end()
        }

        // 마지막 매칭 후 남은 텍스트 처리
        if (lastIndex < cleanedHtml.length) {
            val remainingText = cleanedHtml.substring(lastIndex)
            appendWithNewlineHandling(remainingText)
        }
    }

    return annotatedString
}

fun extractTextFromFontTag(tag: String): String {
    val regex = Regex("<FONT[^>]*>(.*?)</FONT>")
    return regex.find(tag)?.groupValues?.get(1) ?: ""
}

// 줄바꿈 태그(<BR> 및 ||<BR>) 처리 함수
fun AnnotatedString.Builder.appendWithNewlineHandling(text: String) {
    val newlineText = text
        .replace("||<BR>", "")
        .replace("<BR> ", "\n")
        .replace("<BR>", "\n")

    append(newlineText)
}
