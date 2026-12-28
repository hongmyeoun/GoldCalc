package com.hongmyeoun.goldcalc.model.profile.arkGrid

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.hongmyeoun.goldcalc.model.constants.TooltipStrings
import com.hongmyeoun.goldcalc.model.profile.Common

data class CoreMilestone(
    val point: String,
    val description: String
)

data class GemEffectLine(
    val name: String,
    val level: String,
    val value: String
)

data class ParsedGemInfo(
    val name: String,
    val icon: String,
    val grade: String,
    val willPower: String,
    val typeName: String,
    val point: String,
    val effects: List<GemEffectLine>
)

class ArkGridDetail(private val arkGrid: ArkGrid) {
    fun getArkGridDetail(): List<ArkGridCoreAndGemsTooltips> {
        val arkGridSlots = mutableListOf<ArkGridCoreAndGemsTooltips>()

        if (arkGrid.slots != null) {
            for (slot in arkGrid.slots) {
                val (gemBasicInfo, gemPoint, gemOption) = getGemsInfo(slot)
                val arkGridCoreAndGemsTooltips = ArkGridCoreAndGemsTooltips(
                    coreOption = getCoreOption(slot),
                    coreTrigger = getCoreTrigger(slot),
                    gemBasicInfo = gemBasicInfo,
                    gemPoint = gemPoint,
                    gemOption = gemOption
                )

                arkGridSlots.add(arkGridCoreAndGemsTooltips)
            }
        }

        return arkGridSlots
    }

    fun parseCoreMilestonesAndCondition(tooltipStr: String): Pair<List<CoreMilestone>, String> {
        val milestones = mutableListOf<CoreMilestone>()
        var condition = ""
        try {
            val json = JsonParser.parseString(tooltipStr).asJsonObject
            for (i in 0..15) {
                val key = Common.currentElementKey(i)
                if (json.has(key)) {
                    val element = json.get(key)?.takeIf { it.isJsonObject }?.asJsonObject
                    val value = element?.get("value")
                    if (value != null && value.isJsonObject) {
                        val sub = value.asJsonObject
                        val t0 = sub.get("Element_000")?.asString ?: ""
                        val t1 = sub.get("Element_001")?.asString ?: ""
                        val cleanT0 = t0.replace(Regex("<.*?>"), "").trim()

                        if (cleanT0.contains("코어 옵션") && !cleanT0.contains("조건")) {
                            val cleaned = t1.replace(Regex("(?i)<br\\s*/?>"), "\n")
                            cleaned.split("\n").forEach { line ->
                                val rawLine = line.trim()
                                val match = Regex("(?i)\\[?(\\d+P)\\]?").find(rawLine)
                                if (match != null) {
                                    val pt = match.groupValues[1]
                                    val matchRange = match.range
                                    var descWithHtml = rawLine.substring(matchRange.last + 1).trim()
                                    descWithHtml = descWithHtml.replace(Regex("(?i)^</?font[^>]*>"), "").trim()

                                    if (descWithHtml.isNotEmpty()) {
                                        milestones.add(CoreMilestone(if (pt.endsWith("P")) pt else "${pt}P", descWithHtml))
                                    }
                                } else if (rawLine.isNotEmpty()) {
                                    if (milestones.isNotEmpty()) {
                                        val last = milestones.last()
                                        milestones[milestones.size - 1] = last.copy(description = "${last.description}\n$rawLine")
                                    }
                                }
                            }
                        } else if (cleanT0.contains("조건")) {
                            condition = t1
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }
        return Pair(milestones.distinctBy { it.point + it.description }, condition)
    }

    fun parseGemDetailInfo(gem: ArkGridGem): ParsedGemInfo {
        var name = ""
        var willPower = "3"
        var typeName = "질서 +5"
        val effects = mutableListOf<GemEffectLine>()
        try {
            val json = JsonParser.parseString(gem.tooltip).asJsonObject
            for (i in 0..15) {
                val key = Common.currentElementKey(i)
                if (json.has(key)) {
                    val element = json.get(key)?.takeIf { it.isJsonObject }?.asJsonObject
                    val value = element?.get("value")
                    if (value != null && value.isJsonObject) {
                        val sub = value.asJsonObject
                        val t0 = sub.get("Element_000")?.asString ?: ""
                        val t1 = sub.get("Element_001")?.asString ?: ""
                        val cleanT0 = t0.replace(Regex("<.*?>"), "").trim()

                        if (cleanT0.contains("젬 효과")) {
                            val cleaned = t1.replace(Regex("(?i)<br\\s*/?>"), "\n")
                            val wpMatch = Regex("필요\\s*의지력\\s*[:\\s]+\\s*(?:<[^>]+>)*(\\d+)").find(cleaned)
                                ?: Regex("의지력\\s*[:+]?\\s*(\\d+)").find(cleaned)
                            if (wpMatch != null) willPower = wpMatch.groupValues[1]

                            val typeMatch = Regex("(질서|혼돈)\\s*포인트\\s*[:+]?\\s*(?:<[^>]+>)*(\\d+)").find(cleaned)
                                ?: Regex("(질서|혼돈)\\s*[:+]?\\s*(?:<[^>]+>)*(\\d+)").find(cleaned)
                            if (typeMatch != null) {
                                typeName = "${typeMatch.groupValues[1]} +${typeMatch.groupValues.last()}"
                            }

                            val lines = cleaned.split("\n")
                            var currentEffName = ""
                            var currentLvl = ""
                            lines.forEach { line ->
                                val cleanLine = line.replace(Regex("<.*?>"), "").trim()
                                val bracketMatch = Regex("\\[(.*?)\\]").find(cleanLine)
                                val lvlMatch = Regex("Lv\\.\\s*(\\d+)").find(cleanLine)
                                val valMatch = Regex("([+\\d.]+%)").find(cleanLine)

                                if (bracketMatch != null) {
                                    currentEffName = bracketMatch.groupValues[1]
                                    currentLvl = lvlMatch?.value ?: ""
                                } else if (valMatch != null && currentEffName.isNotEmpty()) {
                                    effects.add(GemEffectLine(name = currentEffName, level = currentLvl.ifEmpty { "Lv.4" }, value = valMatch.value))
                                    currentEffName = ""
                                    currentLvl = ""
                                }
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }

        try {
            val json = JsonParser.parseString(gem.tooltip).asJsonObject
            val nameBox = json.getAsJsonObject("Element_000")?.get("value")?.asString ?: ""
            name = nameBox.replace(Regex("<.*?>"), "").trim().substringAfter(":").trim()
        } catch (_: Exception) {
        }

        val pointVal = gem.tooltip.let {
            val ptMatch = Regex("젬 포인트\\s*[:+]?\\s*(\\d+)").find(it)
            ptMatch?.groupValues?.get(1) ?: "19"
        }

        return ParsedGemInfo(
            name = name.ifEmpty { "젬" },
            icon = gem.icon,
            grade = gem.grade,
            willPower = willPower,
            typeName = typeName,
            point = pointVal,
            effects = effects.ifEmpty { listOf(GemEffectLine("공격력", "Lv.4", "+0.21%")) }
        )
    }

    private fun getCoreType(tooltips: JsonObject): Boolean {
        return Common.safeGetAsJsonObject(tooltips, TooltipStrings.MemberName.ELEMENT_000)
            ?.get(TooltipStrings.MemberName.VALUE)
            ?.asString
            ?.contains("질서") == true
    }

    private fun getCoreOption(slot: ArkGridSlot): String {
        val tooltips = JsonParser.parseString(slot.tooltip).asJsonObject

        val isCosmos = getCoreType(tooltips)

        val coreType = if (isCosmos) TooltipStrings.MemberName.ELEMENT_006 else TooltipStrings.MemberName.ELEMENT_005

        val coreOption = Common.safeGetAsJsonObject(tooltips, coreType)
            ?.let { Common.safeGetAsJsonObject(it, TooltipStrings.MemberName.VALUE) }
            ?.get(TooltipStrings.MemberName.ELEMENT_001)
            ?.asString ?: ""

        return coreOption
    }

    private fun getCoreTrigger(slot: ArkGridSlot): String {
        val tooltips = JsonParser.parseString(slot.tooltip).asJsonObject

        val isCosmos = getCoreType(tooltips)

        return if (isCosmos) {
            Common.safeGetAsJsonObject(tooltips, TooltipStrings.MemberName.ELEMENT_007)
                ?.let { Common.safeGetAsJsonObject(it, TooltipStrings.MemberName.VALUE) }
                ?.get(TooltipStrings.MemberName.ELEMENT_001)
                ?.asString ?: ""
        } else {
            ""
        }
    }

    private fun getGemsInfo(slot: ArkGridSlot): Triple<List<String>, List<String>, List<String>> {
        val basicInfoList = mutableListOf<String>()
        val pointList = mutableListOf<String>()
        val optionList = mutableListOf<String>()

        if (slot.gems != null) {

            for (gem in slot.gems) {
                basicInfoList.add(getGemBasicInfo(gem))
                pointList.add(getGemPoint(gem))
                optionList.add(getGemOption(gem))
            }

            return Triple(basicInfoList, pointList, optionList)
        }
        return Triple(basicInfoList, pointList, optionList)
    }

    private fun getGemBasicInfo(gem: ArkGridGem): String {
        val tooltips = JsonParser.parseString(gem.tooltip).asJsonObject

        val basicInfo = Common.safeGetAsJsonObject(tooltips, TooltipStrings.MemberName.ELEMENT_004)
            ?.let { Common.safeGetAsJsonObject(it, TooltipStrings.MemberName.VALUE) }
            ?.get(TooltipStrings.MemberName.ELEMENT_001)
            ?.asString ?: ""

        return basicInfo
    }

    private fun getGemPoint(gem: ArkGridGem): String {
        val tooltips = JsonParser.parseString(gem.tooltip).asJsonObject

        val point = Common.safeGetAsJsonObject(tooltips, TooltipStrings.MemberName.ELEMENT_005)
            ?.let { Common.safeGetAsJsonObject(it, TooltipStrings.MemberName.VALUE) }
            ?.get(TooltipStrings.MemberName.ELEMENT_001)
            ?.asString ?: ""

        return point
    }

    private fun getGemOption(gem: ArkGridGem): String {
        val tooltips = JsonParser.parseString(gem.tooltip).asJsonObject

        val option = Common.safeGetAsJsonObject(tooltips, TooltipStrings.MemberName.ELEMENT_005)
            ?.let { Common.safeGetAsJsonObject(it, TooltipStrings.MemberName.VALUE) }
            ?.get(TooltipStrings.MemberName.ELEMENT_001)
            ?.asString ?: ""

        return option
    }
}
