package com.hongmyeoun.goldcalc.viewModel.homework

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.ITEM_DIC_CDN
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.constants.raid.RaidClearRewardData
import com.hongmyeoun.goldcalc.model.constants.raid.RaidRewardDialogUiState

class RaidRewardVM(
    private val raidName: String,
    initialCompanionMode: Boolean = true
) {
    var isCompanionMode by mutableStateOf(initialCompanionMode)
        private set

    var selectedDifficulty by mutableStateOf(Raid.Difficulty.KR_NORMAL)
        private set

    val uiState: RaidRewardDialogUiState
        get() = RaidClearRewardData.getDialogUiState(
            raidName = raidName,
            isCompanionMode = isCompanionMode,
            requestedDifficulty = selectedDifficulty
        )

    fun selectMode(companionMode: Boolean) {
        isCompanionMode = companionMode
    }

    fun selectDifficulty(difficulty: String) {
        selectedDifficulty = difficulty
    }

    fun getRewardIconUrls(name: String): List<String> {
        val baseUrl = ITEM_DIC_CDN
        return when {
            name.contains("파괴석") -> listOf("$baseUrl/use/use_15_232.png")
            name.contains("수호석") -> listOf("$baseUrl/use/use_15_233.png")
            name.contains("코어") -> listOf("$baseUrl/use/use_13_96.png")
            name.contains("보구 조율석") -> listOf("$baseUrl/use/use_15_230.png")
            name.contains("장신구 조율석") -> listOf("$baseUrl/use/use_15_231.png")
            name.contains("무기 조율석") -> listOf("$baseUrl/use/use_15_228.png")
            name.contains("방어구 조율석") -> listOf("$baseUrl/use/use_15_229.png")
            name.contains("클리어 메달") -> listOf("$baseUrl/tokenitem/tokenitem_88.png")
            name.contains("장비") && name.contains("장신구") -> listOf(
                "$baseUrl/bracer/bracer_34.png",
                "$baseUrl/acc/acc_215.png"
            )
            name.contains("장비") -> listOf("$baseUrl/bracer/bracer_34.png")
            name.contains("장신구") -> listOf("$baseUrl/acc/acc_215.png")
            else -> emptyList()
        }
    }

    fun getColoredRewardName(name: String): AnnotatedString {
        val gradeColors = mapOf(
            "희귀" to Color(0xFF4FC3F7),
            "영웅" to Color(0xFFBA68C8),
            "전설" to Color(0xFFFFB74D),
            "유물" to Color(0xFFFF7043),
            "고대" to Color(0xFFE6CE9C)
        )

        val isGradeRangeItem = name.contains("코어") || name.contains("장비") || name.contains("장신구")
        if (isGradeRangeItem && !name.contains("조율석")) {
            val tildeIndex = name.indexOf("~")
            if (tildeIndex != -1) {
                val firstPart = name.substring(0, tildeIndex)
                val secondPart = name.substring(tildeIndex + 1)

                val firstColor = gradeColors.entries.firstOrNull { firstPart.contains(it.key) }?.value ?: Color.White
                val secondColor = gradeColors.entries.firstOrNull { secondPart.contains(it.key) }?.value ?: Color.White

                return buildAnnotatedString {
                    withStyle(SpanStyle(color = firstColor)) { append(firstPart) }
                    withStyle(SpanStyle(color = Color.White)) { append("~") }
                    withStyle(SpanStyle(color = secondColor)) { append(secondPart) }
                }
            }
        }

        val singleColor = when {
            name.contains("파괴석") || name.contains("무기 조율석") -> Color(0xFFFF6B6B)
            name.contains("수호석") || name.contains("방어구 조율석") -> Color(0xFF4FC3F7)
            name.contains("보구 조율석") -> Color(0xFFBA68C8)
            name.contains("장신구 조율석") -> Color(0xFF81C784)
            else -> Color.White
        }

        return buildAnnotatedString {
            withStyle(SpanStyle(color = singleColor)) { append(name) }
        }
    }
}


//package com.hongmyeoun.goldcalc.viewModel.homework
//
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.AnnotatedString
//import androidx.compose.ui.text.SpanStyle
//import androidx.compose.ui.text.buildAnnotatedString
//import androidx.compose.ui.text.withStyle
//import com.hongmyeoun.goldcalc.model.constants.raid.RaidClearRewardData
//import com.hongmyeoun.goldcalc.model.constants.raid.RaidRewardDialogUiState
//
//class RaidRewardVM(
//    private val raidName: String,
//    initialCompanionMode: Boolean = true
//) {
//    var isCompanionMode by mutableStateOf(initialCompanionMode)
//        private set
//
//    var selectedDifficulty by mutableStateOf("")
//        private set
//
//    val uiState: RaidRewardDialogUiState
//        get() {
//            val state = RaidClearRewardData.getDialogUiState(raidName, isCompanionMode, selectedDifficulty)
//            if (selectedDifficulty.isEmpty() || selectedDifficulty !in state.availableDifficulties) {
//                selectedDifficulty = state.selectedDifficulty
//            }
//            return state
//        }
//
//    fun selectMode(companionMode: Boolean) {
//        if (isCompanionMode != companionMode) {
//            isCompanionMode = companionMode
//            selectedDifficulty = ""
//        }
//    }
//
//    fun selectDifficulty(difficulty: String) {
//        selectedDifficulty = difficulty
//    }
//
//    fun getColoredRewardName(name: String): AnnotatedString {
//        val rarities = listOf("희귀", "영웅", "전설", "유물", "고대")
//        val rarityColors = mapOf(
//            "희귀" to Color(0xFF4FC3F7),
//            "영웅" to Color(0xFFBA68C8),
//            "전설" to Color(0xFFFFB74D),
//            "유물" to Color(0xFFFF7043),
//            "고대" to Color(0xFFE6CE9C)
//        )
//
//        if (name.contains("~")) {
//            val tildeIndex = name.indexOf("~")
//            val firstPart = name.substring(0, tildeIndex)
//            val secondPart = name.substring(tildeIndex + 1)
//
//            val firstRarity = rarities.firstOrNull { firstPart.contains(it) }
//            val secondRarity = rarities.firstOrNull { secondPart.contains(it) }
//
//            return buildAnnotatedString {
//                if (firstRarity != null) {
//                    val idx = firstPart.indexOf(firstRarity)
//                    if (idx > 0) {
//                        withStyle(SpanStyle(color = Color.White)) { append(firstPart.substring(0, idx)) }
//                    }
//                    withStyle(SpanStyle(color = rarityColors[firstRarity] ?: Color.White)) {
//                        append(firstRarity)
//                    }
//                    val endIdx = idx + firstRarity.length
//                    if (endIdx < firstPart.length) {
//                        withStyle(SpanStyle(color = Color.White)) { append(firstPart.substring(endIdx)) }
//                    }
//                } else {
//                    withStyle(SpanStyle(color = Color.White)) { append(firstPart) }
//                }
//
//                withStyle(SpanStyle(color = Color.White)) { append("~") }
//
//                if (secondRarity != null) {
//                    val secColor = rarityColors[secondRarity] ?: Color.White
//                    withStyle(SpanStyle(color = secColor)) {
//                        append(secondPart)
//                    }
//                } else {
//                    withStyle(SpanStyle(color = Color.White)) { append(secondPart) }
//                }
//            }
//        }
//
//        val baseColor = when {
//            name.contains("파괴석") || name.contains("무기 조율석") -> Color(0xFFFF6B6B)
//            name.contains("수호석") || name.contains("방어구 조율석") -> Color(0xFF4FC3F7)
//            name.contains("보구 조율석") -> Color(0xFFBA68C8)
//            name.contains("장신구 조율석") -> Color(0xFF81C784)
//            else -> Color.White
//        }
//        return AnnotatedString(name, spanStyle = SpanStyle(color = baseColor))
//    }
//}
