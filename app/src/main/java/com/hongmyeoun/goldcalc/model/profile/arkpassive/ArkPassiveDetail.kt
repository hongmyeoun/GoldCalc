package com.hongmyeoun.goldcalc.model.profile.arkpassive

import com.google.gson.JsonParser
import com.hongmyeoun.goldcalc.model.constants.TooltipStrings
import com.hongmyeoun.goldcalc.model.profile.Common

class ArkPassiveDetail(private val arkPassive: ArkPassive) {
    fun getArkPassiveDetail(): List<ArkPassiveNode> {
        val arkPassives = mutableListOf<ArkPassiveNode>()

        arkPassive.styles?.forEach { style ->
            val tooltip = JsonParser.parseString(style.tooltip).asJsonObject
            val script = Common.safeGetAsJsonObject(tooltip, TooltipStrings.MemberName.ELEMENT_002)
                ?.get(TooltipStrings.MemberName.VALUE)?.asString ?: ""

            arkPassives.add(
                ArkPassiveNode(
                    type = "스타일",
                    tier = "",
                    name = style.name,
                    level = if (style.isLearned) "습득" else "미습득",
                    icon = style.icon,
                    script = script
                )
            )
        }

        arkPassive.stats?.forEach { stat ->
            val tooltip = JsonParser.parseString(stat.toolTip).asJsonObject
            val titleObj = Common.safeGetAsJsonObject(tooltip, TooltipStrings.MemberName.ELEMENT_001)
                ?.let { Common.safeGetAsJsonObject(it, TooltipStrings.MemberName.VALUE) }
            val levelStr = titleObj?.get("level")?.asString ?: "${stat.point} 포인트 투자"
            val script = Common.safeGetAsJsonObject(tooltip, TooltipStrings.MemberName.ELEMENT_002)
                ?.get(TooltipStrings.MemberName.VALUE)?.asString ?: ""

            arkPassives.add(
                ArkPassiveNode(
                    type = stat.name,
                    tier = levelStr,
                    name = stat.name,
                    level = "${stat.point}P",
                    icon = stat.icon,
                    script = script
                )
            )
        }

        return arkPassives
    }
}
