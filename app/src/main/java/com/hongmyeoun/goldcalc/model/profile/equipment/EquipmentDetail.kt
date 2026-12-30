package com.hongmyeoun.goldcalc.model.profile.equipment

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.constants.TooltipStrings
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts
import com.hongmyeoun.goldcalc.model.profile.Common

class EquipmentDetail(private val equipments: List<Equipment>) {
    private fun parserEquipmentTooltip(equipment: Equipment): JsonObject {
        return JsonParser.parseString(equipment.tooltip).asJsonObject
    }

    fun getCharacterEquipmentDetails(): List<CharacterItem> {
        val characterEquipmentList = mutableListOf<CharacterItem>()

        for (equipment in equipments) {
            when (equipment.type) {
                in EquipmentConsts.EQUIPMENT_LIST -> {
                    val characterEquipment = CharacterEquipment(
                        type = getEquipmentType(equipment),
                        grade = getEquipmentGrade(equipment),
                        enhanceLevel = equipment.enhanceLevel,
                        name = equipment.name,
                        itemLevel = getItemLevel(equipment),
                        itemIcon = getItemIcon(equipment),
                        enchantLevelText = getEnchantLevelText(equipment),
                        extraEffect = getExtraEffect(equipment),
                        basicEffect = getBasicEffect(equipment),
                        enhanceEffect = getEnhanceEffect(equipment),
                        enchantEffect = getEnchantEffect(equipment)
                    )
                    characterEquipmentList.add(characterEquipment)
                }

                in EquipmentConsts.ACCESSORY_LIST -> {
                    val tooltip = parserEquipmentTooltip(equipment)
                    val orbEff = getOrbEffect(equipment)
                    val characterAccessory = CharacterAccessory(
                        type = getEquipmentType(equipment),
                        grade = getEquipmentGrade(equipment),
                        name = getAccName(equipment),
                        itemIcon = getItemIcon(equipment),
                        itemLevel = getItemLevel(equipment),
                        basicEffect = extractItemPartBox(tooltip, "기본 효과"),
                        phaseEffect = extractItemPartBox(tooltip, "마력 주입"),
                        phaseLevelText = getAccessoryPhaseLevelText(tooltip),
                        magicInfusionEffects = parseMagicInfusionEffects(extractItemPartBox(tooltip, "마력 주입 효과")),
                        grindEffectText = getGrindEffectText(equipment),
                        grindEffectDetail = getGrindEffectDetail(equipment),
                        orbEffect = orbEff,
                        orbSeasonText = getOrbSeasonText(orbEff),
                        orbParadisePower = getOrbParadisePower(orbEff),
                        grindEffect = getGrindEffect(equipment),
                        arkPassivePoint = getArkPassivePoint(equipment)
                    )
                    characterEquipmentList.add(characterAccessory)
                }

                EquipmentConsts.BRACELET -> {
                    val (basic, combat) = getBraceletEffect(equipment)
                    val bracelet = Bracelet(
                        type = getEquipmentType(equipment),
                        grade = getEquipmentGrade(equipment),
                        name = getAccName(equipment),
                        itemIcon = getItemIcon(equipment),
                        combat = combat,
                        basic = basic
                    )
                    characterEquipmentList.add(bracelet)
                }
            }
        }

        return characterEquipmentList
    }

    private fun getEquipmentType(equipment: Equipment): String {
        return if (equipment.type == "어깨") EquipmentConsts.SHOULDER else equipment.type
    }

    private fun getEquipmentGrade(equipment: Equipment): String {
        return equipment.grade
    }

    private fun getItemLevel(equipment: Equipment): String {
        val tooltip = parserEquipmentTooltip(equipment)
        val itemTitleValue = Common.safeGetAsJsonObject(tooltip, TooltipStrings.MemberName.ELEMENT_001)
            ?.let { Common.safeGetAsJsonObject(it, TooltipStrings.MemberName.VALUE) }

        return itemTitleValue
            ?.get(TooltipStrings.MemberName.ITEM_LEVEL)
            ?.asString
            ?.split(TooltipStrings.Split.SPACE)
            ?.getOrNull(3) ?: ""
    }

    private fun getItemIcon(equipment: Equipment): String {
        return equipment.icon
    }

    private fun extractItemPartBox(tooltip: JsonObject, targetTitle: String): String {
        for (i in 0..15) {
            val key = Common.currentElementKey(i)
            if (tooltip.has(key)) {
                val element = tooltip.get(key)?.takeIf { it.isJsonObject }?.asJsonObject
                if (element != null && Common.itemPartBox(element)) {
                    val value = Common.safeGetAsJsonObject(element, TooltipStrings.MemberName.VALUE)
                    val title = value?.get(TooltipStrings.MemberName.ELEMENT_000)?.asString ?: ""
                    if (title.contains(targetTitle, ignoreCase = true)) {
                        return value?.get(TooltipStrings.MemberName.ELEMENT_001)?.asString ?: ""
                    }
                }
            }
        }
        return ""
    }

    private fun getAccessoryPhaseLevelText(tooltip: JsonObject): String {
        for (i in 0..15) {
            val key = Common.currentElementKey(i)
            if (tooltip.has(key)) {
                val element = tooltip.get(key)?.takeIf { it.isJsonObject }?.asJsonObject
                if (element != null && Common.itemPartBox(element)) {
                    val value = Common.safeGetAsJsonObject(element, TooltipStrings.MemberName.VALUE)
                    val title = value?.get(TooltipStrings.MemberName.ELEMENT_000)?.asString ?: ""
                    if (title.contains("위상", ignoreCase = true) || title.contains("마력 주입", ignoreCase = true)) {
                        val clean = title.replace(Regex("<.*?>"), "").trim()
                        val match = Regex("위상\\s*(\\d+)").find(clean)
                        if (match != null) {
                            return "위상 ${match.groupValues[1]}"
                        }
                    }
                }
            }
        }
        return ""
    }

    private fun parseMagicInfusionEffects(htmlContent: String): List<Triple<String, String, String>> {
        val result = mutableListOf<Triple<String, String, String>>()
        if (htmlContent.isBlank()) return result
        val lines = htmlContent.replace(Regex("(?i)<br\\s*/?>"), "\n").split("\n")
        for (line in lines) {
            if (line.isBlank()) continue
            val colorCode = Regex("COLOR=['\"]?#?([A-Fa-f0-9]{6})['\"]?", RegexOption.IGNORE_CASE).find(line)?.groupValues?.get(1)?.uppercase() ?: ""
            val gradeShort = when {
                colorCode in setOf("FE9600", "FFD200", "FA5D00") -> "최"
                colorCode == "CE43FC" -> "상"
                colorCode in setOf("91FE02", "00FF00") -> "중"
                colorCode == "00B5FF" -> "하"
                else -> ""
            }
            val gradeFull = when (gradeShort) {
                "최" -> "최상급"
                "상" -> "상급"
                "중" -> "중급"
                "하" -> "하급"
                else -> ""
            }
            val cleanText = line.replace(Regex("<.*?>"), "").trim()
            if (cleanText.isNotEmpty()) {
                result.add(Triple(cleanText, gradeFull, gradeShort))
            }
        }
        return result
    }

    private fun getGrindEffectText(equipment: Equipment): String {
        val raw = getGrindEffectDetail(equipment)
        if (raw.isBlank()) return ""
        val lines = raw.replace(Regex("(?i)<br\\s*/?>"), "\n")
            .split("\n")
            .map { it.replace(Regex("<.*?>"), "").trim() }
            .filter { it.isNotEmpty() }
        val count = lines.size
        return if (count > 0) "장비 연마 $count" else ""
    }

    private fun getGrindEffectDetail(equipment: Equipment): String {
        val tooltip = parserEquipmentTooltip(equipment)
        for (i in 0..15) {
            val key = Common.currentElementKey(i)
            if (tooltip.has(key)) {
                val element = tooltip.get(key)?.takeIf { it.isJsonObject }?.asJsonObject
                if (element != null && Common.itemPartBox(element)) {
                    val value = Common.safeGetAsJsonObject(element, TooltipStrings.MemberName.VALUE)
                    val title = value?.get(TooltipStrings.MemberName.ELEMENT_000)?.asString ?: ""
                    if (title.contains("연마", ignoreCase = true)) {
                        return value?.get(TooltipStrings.MemberName.ELEMENT_001)?.asString ?: ""
                    }
                }
            }
        }
        return ""
    }

    private fun getOrbEffect(equipment: Equipment): String {
        val tooltip = parserEquipmentTooltip(equipment)
        return extractItemPartBox(tooltip, "보주 효과")
    }

    private fun getOrbSeasonText(orbEffect: String): String {
        val match = Regex("시즌\\s*(\\d+)").find(orbEffect)
        return if (match != null) "시즌 ${match.groupValues[1]}" else "시즌 4"
    }

    private fun getOrbParadisePower(orbEffect: String): String {
        val cleaned = orbEffect.replace(",", "")
        val match = Regex("낙원력\\s*[:\\s]*([\\d,]+)").find(cleaned)
        if (match != null) {
            val numStr = match.groupValues[1].replace(",", "")
            val formatted = numStr.formatWithCommas()
            return "낙원력 $formatted"
        }
        val digitsMatch = Regex("(\\d{6,})").find(cleaned)
        if (digitsMatch != null) {
            val formatted = digitsMatch.groupValues[1].formatWithCommas()
            return "낙원력 $formatted"
        }
        return ""
    }

    private fun getBasicEffect(equipment: Equipment): String {
        val tooltip = parserEquipmentTooltip(equipment)
        return extractItemPartBox(tooltip, "기본 효과")
    }

    private fun getEnhanceEffect(equipment: Equipment): String {
        val tooltip = parserEquipmentTooltip(equipment)
        return extractItemPartBox(tooltip, "재련")
    }

    private fun getEnchantEffect(equipment: Equipment): String {
        val tooltip = parserEquipmentTooltip(equipment)
        return extractItemPartBox(tooltip, "연마")
    }

    private fun getEnchantLevelText(equipment: Equipment): String {
        val raw = getEnchantEffect(equipment)
        if (raw.isBlank()) return ""
        val lines = raw.replace(Regex("(?i)<br\\s*/?>"), "\n")
            .split("\n")
            .map { it.replace(Regex("<.*?>"), "").trim() }
            .filter { it.isNotEmpty() }
        val count = lines.size
        return if (count > 0) "장비 연마 $count" else ""
    }

    private fun getExtraEffect(equipment: Equipment): String {
        val tooltip = parserEquipmentTooltip(equipment)
        for (i in 0..15) {
            val key = Common.currentElementKey(i)
            if (tooltip.has(key)) {
                val element = tooltip.get(key)?.takeIf { it.isJsonObject }?.asJsonObject
                if (element != null && Common.indentStringGroup(element)) {
                    val value = Common.safeGetAsJsonObject(element, TooltipStrings.MemberName.VALUE)
                    val topStr = Common.safeGetAsJsonObject(value, TooltipStrings.MemberName.ELEMENT_000)?.get("topStr")?.asString ?: ""
                    if (topStr.contains("에스더", ignoreCase = true)) {
                        val contentObj = Common.safeGetAsJsonObject(value, TooltipStrings.MemberName.ELEMENT_000)
                            ?.let { Common.safeGetAsJsonObject(it, "contentStr") }
                        val contentStr = Common.safeGetAsJsonObject(contentObj, TooltipStrings.MemberName.ELEMENT_000)
                            ?.get("contentStr")?.asString ?: ""
                        return contentStr.replace(Regex("<.*?>"), "").trim()
                    }
                }
            }
        }
        return ""
    }

    private fun getAccName(equipment: Equipment): String {
        return equipment.name
    }

    private fun getGrindEffect(equipment: Equipment): String? {
        val tooltip = JsonParser.parseString(equipment.tooltip).asJsonObject

        for (index in 5..8) {
            val elementKey = Common.currentElementKey(index)

            if (tooltip.has(elementKey)) {
                val element = tooltip[elementKey]?.takeIf { it.isJsonObject }?.asJsonObject

                if (element != null && Common.itemPartBox(element)) {
                    val value = Common.safeGetAsJsonObject(element, TooltipStrings.MemberName.VALUE)

                    val isGrind = value
                        ?.get(TooltipStrings.MemberName.ELEMENT_000)
                        ?.asString
                        ?.contains(TooltipStrings.Contains.GRIND) == true

                    if (isGrind) {
                        val rawGrinding = value
                            ?.get(TooltipStrings.MemberName.ELEMENT_001)
                            ?.asString ?: ""

                        return accGrindingProcess(rawGrinding).ifEmpty { TooltipStrings.NoResult.GRIND }
                    }
                }
            }
        }

        return null
    }

    private fun getArkPassivePoint(equipment: Equipment): String? {
        val tooltip = JsonParser.parseString(equipment.tooltip).asJsonObject

        for (index in 5..8) {
            val elementKey = Common.currentElementKey(index)

            if (tooltip.has(elementKey)) {
                val element = tooltip[elementKey]?.takeIf { it.isJsonObject }?.asJsonObject

                if (element != null && Common.itemPartBox(element)) {
                    val value = Common.safeGetAsJsonObject(element, TooltipStrings.MemberName.VALUE)

                    val isGrind = value
                        ?.get(TooltipStrings.MemberName.ELEMENT_000)
                        ?.asString
                        ?.contains(TooltipStrings.Contains.ARK_PASSIVE_POINT) == true

                    if (isGrind) {
                        return value
                            ?.get(TooltipStrings.MemberName.ELEMENT_001)
                            ?.asString
                    }
                }
            }
        }

        return null
    }

    private fun getBraceletEffect(equipment: Equipment): Pair<List<Pair<String, String>>, List<Pair<String, String>>> {
        val tooltip = JsonParser.parseString(equipment.tooltip).asJsonObject

        for (index in 4..5) {
            val elementKey = Common.currentElementKey(index)

            if (tooltip.has(elementKey)) {
                val element = tooltip[elementKey]?.takeIf { it.isJsonObject }?.asJsonObject

                if (element != null && Common.itemPartBox(element)) {
                    val value = Common.safeGetAsJsonObject(element, TooltipStrings.MemberName.VALUE)

                    if (value?.get(TooltipStrings.MemberName.ELEMENT_000)?.asString?.contains(TooltipStrings.Contains.BRACELET) == true) {
                        val effect = value.get(TooltipStrings.MemberName.ELEMENT_001).asString
                        val (basic, combat) = braceletSpliter(effect)

                        return Pair(basic, combat)
                    }
                }
            }
        }

        return Pair(emptyList(), emptyList())
    }

    private fun braceletSpliter(input: String): Pair<List<Pair<String, String>>, List<Pair<String, String>>> {
        val newInput = input
            .replace(
                Regex("(?i)<br>\\s*<img\\s+src=['\"]emoticon_tooltip_bracelet_locked['\"][^>]*></img> "),
                "\n"
            )
            .replace(
                Regex("(?i)<br>\\s*<img\\s+src=['\"]emoticon_tooltip_bracelet_changeable['\"][^>]*></img>"),
                "\n"
            )
            .replace(
                Regex("<img\\s+src=['\"]emoticon_tooltip_bracelet_locked['\"][^>]*></img> "),
                ""
            )

        return parseAndFilter(newInput)
    }

    private fun parseAndFilter(input: String): Pair<List<Pair<String, String>>, List<Pair<String, String>>> {
        val basicStats = setOf("힘", "민첩", "지능", "체력")
        val combatStats = setOf("치명", "특화", "신속", "제압", "숙련", "인내")

        val basic = mutableListOf<Pair<String, String>>()
        val combat = mutableListOf<Pair<String, String>>()

        input.split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { line ->
                val firstWord = line.substringBefore(" ").trim()

                when {
                    basicStats.contains(firstWord) ->
                        basic += firstWord to line.removePrefix(firstWord).trim()

                    combatStats.contains(firstWord) ->
                        combat += firstWord to line.removePrefix(firstWord).trim()
                }
            }

        return Pair(basic, combat)
    }

    private fun accGrindingProcess(input: String): String {
        val regex = Regex(
            ">([^<]+?)<FONT COLOR=['\"]?#?([A-Fa-f0-9]{6})['\"]?>([+\\d\\.\\d%]+)</FONT>",
            RegexOption.IGNORE_CASE
        )

        return regex.findAll(input)
            .map { match ->
                val name = match.groupValues[1].trim()
                val value = match.groupValues[3]

                "$name $value"
            }
            .joinToString(", ")
    }
}
