package com.hongmyeoun.goldcalc.viewModel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.COOLTIME
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.DEAL
import com.hongmyeoun.goldcalc.model.homework.MarketPriceStorage
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.getCharArkGrid
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.getCharArkGridDetail
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.getCharArkPassive
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.getCharDetail
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.getCharEngravings
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.getCharEquipment
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.getCharSkill
import com.hongmyeoun.goldcalc.model.lostArkApi.SearchedCharacterDetail
import com.hongmyeoun.goldcalc.model.profile.Common
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGrid
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGridCoreAndGemsTooltips
import com.hongmyeoun.goldcalc.model.profile.arkpassive.ArkPassive
import com.hongmyeoun.goldcalc.model.profile.engravings.SkillEngravings
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterItem
import com.hongmyeoun.goldcalc.model.profile.gem.Gem
import com.hongmyeoun.goldcalc.model.profile.skills.Skills
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileVM @Inject constructor(
    private val characterRepository: CharacterRepository,
    private val marketPriceStorage: MarketPriceStorage
) : ViewModel() {
    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved

    fun isSavedName(charName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val savedNames = characterRepository.getNames()
            _isSaved.value = charName in savedNames
        }
    }

    fun saveCharDetailToLocal(profile: SearchedCharacterDetail, arkPassive: ArkPassive?) {
        viewModelScope.launch(Dispatchers.IO) {
            val character = Character(
                name = profile.characterName,
                itemLevel = profile.itemAvgLevel,
                combatPower = profile.combatPower,
                className = profile.characterClassName,
                serverName = profile.serverName,
                guildName = profile.guildName,
                title = profile.title,
                characterLevel = profile.characterLevel,
                expeditionLevel = profile.expeditionLevel,
                townLevel = profile.townLevel,
                townName = profile.townName,
                characterImage = profile.characterImage,
            )
            characterRepository.insertAll(character)
            _isSaved.value = true

            try {
                if (marketPriceStorage.getUpdatedAt() == 0L) {
                    val prices = APIRemote.fetchMarketPrices()
                    if (prices.isNotEmpty()) {
                        marketPriceStorage.savePrices(prices)
                    }
                }
            } catch (_: Exception) {}
        }
    }

    // API로 받아올 캐릭터 형식
    private val _characterDetail = MutableStateFlow<SearchedCharacterDetail?>(null)
    val charProfile: StateFlow<SearchedCharacterDetail?> = _characterDetail

    private val _engravings = MutableStateFlow<List<SkillEngravings>?>(null)
    val engravings: StateFlow<List<SkillEngravings>?> = _engravings

    private val _equipments = MutableStateFlow<List<CharacterItem>?>(null)
    val equipments: StateFlow<List<CharacterItem>?> = _equipments

    private val _gems = MutableStateFlow<List<Gem>?>(null)
    val gems: StateFlow<List<Gem>?> = _gems

    private val _skills = MutableStateFlow<List<Skills>?>(null)
    val skills: StateFlow<List<Skills>?> = _skills

    private val _arkPassive = MutableStateFlow<ArkPassive?>(null)
    val arkPassive: StateFlow<ArkPassive?> = _arkPassive

    private val _arkGrid = MutableStateFlow<ArkGrid?>(null)
    val arkGrid: StateFlow<ArkGrid?> = _arkGrid

    private val _arkGridDetail = MutableStateFlow<List<ArkGridCoreAndGemsTooltips>?>(null)
    val arkGridDetail: StateFlow<List<ArkGridCoreAndGemsTooltips>?> = _arkGridDetail

    // API에서 character 정보들을 받아옴
    fun getCharDetails(charName: String) {
        viewModelScope.launch {
            _characterDetail.value = getCharDetail(charName)
            _engravings.value = getCharEngravings(charName)
            _equipments.value = getCharEquipment(charName)
            val skillsResult = getCharSkill(charName)
            _skills.value = skillsResult
            _gems.value = deriveGemsFromSkills(skillsResult)
            _arkPassive.value = getCharArkPassive(charName)
            _arkGrid.value = getCharArkGrid(charName)
            _arkGridDetail.value = getCharArkGridDetail(charName)
        }
    }

    private fun deriveGemsFromSkills(skillsList: List<Skills>?): List<Gem> {
        if (skillsList == null) return emptyList()
        val gemList = mutableListOf<Gem>()
        skillsList.forEach { skill ->
            skill.damageGem?.let { gem ->
                val levelInt = Regex("\\d+").find(gem.level)?.value?.toIntOrNull() ?: 0
                val effects = parseSkillGemEffects(gem.tooltip)
                val rawName = gem.name.replace(Regex("<.*?>"), "").trim()
                val cleanName = rawName.replace(Regex("^\\d+레벨\\s*"), "").trim()
                val fullName = if (levelInt > 0) "${levelInt}레벨 $cleanName" else cleanName
                gemList.add(
                    Gem(
                        type = DEAL,
                        name = fullName,
                        grade = gem.grade,
                        level = levelInt,
                        gemIcon = gem.icon,
                        skillIcon = skill.icon,
                        skill = skill.name,
                        effects = effects.ifEmpty { listOf(cleanName) },
                        option = ""
                    )
                )
            }
            skill.hasteGem?.let { gem ->
                val levelInt = Regex("\\d+").find(gem.level)?.value?.toIntOrNull() ?: 0
                val effects = parseSkillGemEffects(gem.tooltip)
                val rawName = gem.name.replace(Regex("<.*?>"), "").trim()
                val cleanName = rawName.replace(Regex("^\\d+레벨\\s*"), "").trim()
                val fullName = if (levelInt > 0) "${levelInt}레벨 $cleanName" else cleanName
                gemList.add(
                    Gem(
                        type = COOLTIME,
                        name = fullName,
                        grade = gem.grade,
                        level = levelInt,
                        gemIcon = gem.icon,
                        skillIcon = skill.icon,
                        skill = skill.name,
                        effects = effects.ifEmpty { listOf(cleanName) },
                        option = ""
                    )
                )
            }
        }
        return gemList.sortedByDescending { it.level }
    }

    private fun parseSkillGemEffects(tooltipStr: String): List<String> {
        val result = mutableListOf<String>()
        try {
            val tooltip = com.google.gson.JsonParser.parseString(tooltipStr).asJsonObject
            for (i in 0..15) {
                val key = Common.currentElementKey(i)
                if (tooltip.has(key)) {
                    val element = tooltip.get(key)?.takeIf { it.isJsonObject }?.asJsonObject
                    if (element != null) {
                        val value = Common.safeGetAsJsonObject(element, "value")
                        if (value != null) {
                            val content = value.get("Element_001")?.asString
                                ?: (if (value.isJsonPrimitive) value.asString else null)

                            if (content != null && content.isNotEmpty()) {
                                content.replace(Regex("(?i)<br\\s*/?>"), "\n")
                                    .split("\n")
                                    .map { it.replace(Regex("<.*?>"), "").trim() }
                                    .filter { line ->
                                        line.isNotEmpty() &&
                                        !line.contains("필요 의지력") &&
                                        !line.contains("의지력 효율") &&
                                        !line.contains("포인트") &&
                                        !line.contains("지원 형태") &&
                                        !line.contains("지원 효과") &&
                                        !line.contains("분해불가") &&
                                        !line.contains("거래 불가") &&
                                        !line.contains("가공 완료") &&
                                        !line.contains("#686660") &&
                                        !line.contains("#AAAAAA") &&
                                        !line.contains("#808080")
                                    }
                                    .forEach { line ->
                                        if (!result.contains(line)) {
                                            result.add(line)
                                        }
                                    }
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // ignore
        }
        return result
    }
}
