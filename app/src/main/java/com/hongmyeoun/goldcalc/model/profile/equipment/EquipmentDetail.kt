package com.hongmyeoun.goldcalc.model.profile.equipment

import com.google.gson.JsonObject
import com.google.gson.JsonParser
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
                    val characterAccessory = CharacterAccessory(
                        type = getEquipmentType(equipment),
                        grade = getEquipmentGrade(equipment),
                        name = getAccName(equipment),
                        itemIcon = getItemIcon(equipment),
                        grindEffect = getGrindEffect(equipment),
                        arkPassivePoint = getArkPassivePoint(equipment)
                    )
                    characterEquipmentList.add(characterAccessory)
                }

                EquipmentConsts.ABILITY_STONE -> {
                    val (eng1Op, eng1Lv) = getABStoneFirstEngraving(equipment)
                    val (eng2Op, eng2Lv) = getABStoneSecondEngraving(equipment)
                    val (eng3Op, eng3Lv) = getABStoneThirdEngraving(equipment)

                    val abilityStone = AbilityStone(
                        type = getEquipmentType(equipment),
                        grade = getEquipmentGrade(equipment),
                        name = getAccName(equipment),
                        itemIcon = getItemIcon(equipment),
                        hpBonus = getABStoneHPBonus(equipment),
                        engraving1Lv = eng1Lv,
                        engraving1Op = eng1Op,
                        engraving2Lv = eng2Lv,
                        engraving2Op = eng2Op,
                        engraving3Lv = eng3Lv,
                        engraving3Op = eng3Op,
                    )
                    characterEquipmentList.add(abilityStone)
                }

                EquipmentConsts.BRACELET -> {
                    val (basic, combat, special) = getBraceletEffect(equipment)
                    val bracelet = Bracelet(
                        type = getEquipmentType(equipment),
                        grade = getEquipmentGrade(equipment),
                        name = getAccName(equipment),
                        itemIcon = getItemIcon(equipment),
                        combat = combat,
                        basic = basic,
                        special = special,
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
                    val testValue = element.get(TooltipStrings.MemberName.VALUE)

                    if (testValue == null || !testValue.isJsonObject) {
                        continue
                    }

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
                    val testValue = element.get(TooltipStrings.MemberName.VALUE)

                    if (testValue == null || !testValue.isJsonObject) {
                        continue
                    }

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

    private fun getABStoneHPBonus(equipment: Equipment): String {
        val tooltip = JsonParser.parseString(equipment.tooltip).asJsonObject

        for (index in 5..6) {
            val elementKey = Common.currentElementKey(index)

            if (tooltip.has(elementKey)) {
                val element = tooltip[elementKey]?.takeIf { it.isJsonObject }?.asJsonObject

                if (element != null && Common.itemPartBox(element)) {
                    val value = Common.safeGetAsJsonObject(element, TooltipStrings.MemberName.VALUE)

                    val bonusText = value
                        ?.get(TooltipStrings.MemberName.ELEMENT_000)?.asString ?: ""

                    if (bonusText.contains(TooltipStrings.Contains.ABILITY_STONE_BONUS)) {
                        return value?.get(TooltipStrings.MemberName.ELEMENT_001)?.asString ?: ""
                    }
                }
            }
        }

        return ""
    }

    private fun getABStoneFirstEngraving(equipment: Equipment): Pair<String, Int?> {
        val contentStr = abStoneEngravingContentSTR(equipment, TooltipStrings.MemberName.ELEMENT_000)

        if (contentStr.isNotEmpty()) {
            return testAbilityStone(contentStr)
        }

        return Pair("", null)
    }

    private fun getABStoneSecondEngraving(equipment: Equipment): Pair<String, Int?> {
        val contentStr = abStoneEngravingContentSTR(equipment, TooltipStrings.MemberName.ELEMENT_001)

        if (contentStr.isNotEmpty()) {
            return testAbilityStone(contentStr)
        }

        return Pair("", null)
    }

    private fun getABStoneThirdEngraving(equipment: Equipment): Pair<String, Int?> {
        val contentStr = abStoneEngravingContentSTR(equipment, TooltipStrings.MemberName.ELEMENT_002)

        if (contentStr.isNotEmpty()) {
            return testAbilityStone(contentStr)
        }

        return Pair("", null)
    }

    private fun abStoneEngravingContentSTR(equipment: Equipment, memberName: String): String {
        val tooltip = JsonParser.parseString(equipment.tooltip).asJsonObject

        for (index in 5..7) {
            val elementKey = Common.currentElementKey(index)

            if (tooltip.has(elementKey)) {
                val element = tooltip[elementKey]?.takeIf { it.isJsonObject }?.asJsonObject

                if (element != null && Common.indentStringGroup(element)) {
                    val testValue = element
                        .get(TooltipStrings.MemberName.VALUE)

                    if (testValue == null || !testValue.isJsonObject) {
                        continue
                    }

                    val value = Common.safeGetAsJsonObject(element, TooltipStrings.MemberName.VALUE)
                    val topStr = value?.let { Common.safeGetAsJsonObject(it, TooltipStrings.MemberName.ELEMENT_000) }
                        ?.get(TooltipStrings.MemberName.TOP)?.asString ?: ""

                    if (topStr.contains(TooltipStrings.Contains.ABILITY_STONE_ENGRAVING)) {
                        return value?.let { Common.safeGetAsJsonObject(it, TooltipStrings.MemberName.ELEMENT_000) }
                            ?.let { Common.safeGetAsJsonObject(it, TooltipStrings.MemberName.CONTENT) }
                            ?.let { Common.safeGetAsJsonObject(it, memberName) }
                            ?.get(TooltipStrings.MemberName.CONTENT)?.asString ?: ""
                    }
                }
            }
        }

        return ""
    }

    private fun testAbilityStone(input: String): Pair<String, Int?> {
        val option = input
            .substringAfter(TooltipStrings.SubStringAfter.FONT_END_SPACE)
            .substringBefore(TooltipStrings.SubStringBefore.SPACE_FONT_ELIXIR_COLOR_LEVEL)

        val level = input
            .substringAfter(TooltipStrings.SubStringAfter.FONT_START_ELIXIR_COLOR_LEVEL_DOT)
            .substringBeforeLast(TooltipStrings.SubStringBefore.FONT_END)
            .toIntOrNull()

        return Pair(option, level)
    }

    private fun getBraceletEffect(equipment: Equipment): Triple<List<Pair<String, String>>, List<Pair<String, String>>, List<Pair<String, String>>> {
        val tooltip = JsonParser.parseString(equipment.tooltip).asJsonObject

        for (index in 4..5) {
            val elementKey = Common.currentElementKey(index)

            if (tooltip.has(elementKey)) {
                val element = tooltip[elementKey]?.takeIf { it.isJsonObject }?.asJsonObject

                if (element != null && Common.itemPartBox(element)) {
                    val testValue = element
                        .get(TooltipStrings.MemberName.VALUE)

                    if (testValue == null || !testValue.isJsonObject) {
                        continue
                    }

                    val value = Common.safeGetAsJsonObject(element, TooltipStrings.MemberName.VALUE)

                    if (value?.get(TooltipStrings.MemberName.ELEMENT_000)?.asString?.contains(TooltipStrings.Contains.BRACELET) == true) {
                        val effect = value.get(TooltipStrings.MemberName.ELEMENT_001).asString
                        val (basic, combat, special) = braceletSpliter(effect)

                        return Triple(basic, combat, special)
                    }
                }
            }
        }

        return Triple(emptyList(), emptyList(), emptyList())
    }

    private fun braceletSpliter(input: String): Triple<List<Pair<String, String>>, List<Pair<String, String>>, List<Pair<String, String>>> {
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

    private fun parseAndFilter(input: String): Triple<List<Pair<String, String>>, List<Pair<String, String>>, List<Pair<String, String>>> {
        val basicStats = setOf("힘", "민첩", "지능", "체력")
        val combatStats = setOf("치명", "특화", "신속", "제압", "숙련", "인내")

        val basic = mutableListOf<Pair<String, String>>()
        val combat = mutableListOf<Pair<String, String>>()
        val special = mutableListOf<Pair<String, String>>()

        val tagPattern = Regex("""\[(<FONT\s+COLOR=['"]?#?[A-Fa-f0-9]{6}['"]?>.*?</FONT>)]""")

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

                    else -> {
                        val tagMatch = tagPattern.find(line)
                        if (tagMatch != null) {
                            val tag = tagMatch.groupValues[1]
                            val description = line.removePrefix(tagMatch.value).trim()
                            special += tag to description
                        } else {
                            special += "특수 효과" to line
                        }
                    }
                }
            }

        return Triple(basic, combat, special)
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
