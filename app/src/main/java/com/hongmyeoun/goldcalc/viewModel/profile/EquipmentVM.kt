package com.hongmyeoun.goldcalc.viewModel.profile

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.ViewModel
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_ABILLITY_STONE_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_BELT_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_BRACER_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_BRACELET_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_CHEST_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_EARRINGS_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_GLOVES_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_HEAD_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_NECKLACE_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_ORB_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_PANTS_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_RELIC_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_RINGS_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_SEAL_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_SHOULDER_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_WEAPON_ICON
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.ABILITY_STONE
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.BELT
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.BRACER
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.BRACELET
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.CHEST
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.EARRINGS
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.GLOVES
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.HEAD
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.NECKLACE
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.ORB
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.PANTS
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.RELIC_ITEM
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.RING
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.SEAL
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.SHOULDER
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.WEAPON
import com.hongmyeoun.goldcalc.model.constants.viewConst.Profile
import com.hongmyeoun.goldcalc.model.profile.equipment.BraceletEffects
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterEquipment
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterItem
import com.hongmyeoun.goldcalc.model.profile.equipment.GrindEffects
import com.hongmyeoun.goldcalc.ui.theme.AncientBG
import com.hongmyeoun.goldcalc.ui.theme.AncientColor
import com.hongmyeoun.goldcalc.ui.theme.AncientMiddle
import com.hongmyeoun.goldcalc.ui.theme.BlueQual
import com.hongmyeoun.goldcalc.ui.theme.EpicBG
import com.hongmyeoun.goldcalc.ui.theme.EpicTextColor
import com.hongmyeoun.goldcalc.ui.theme.EsterColor
import com.hongmyeoun.goldcalc.ui.theme.EstherBG
import com.hongmyeoun.goldcalc.ui.theme.GreenQual
import com.hongmyeoun.goldcalc.ui.theme.LegendaryTextColor
import com.hongmyeoun.goldcalc.ui.theme.OrangeQual
import com.hongmyeoun.goldcalc.ui.theme.PurpleQual
import com.hongmyeoun.goldcalc.ui.theme.RareBG
import com.hongmyeoun.goldcalc.ui.theme.RareTextColor
import com.hongmyeoun.goldcalc.ui.theme.RedQual
import com.hongmyeoun.goldcalc.ui.theme.RelicBG
import com.hongmyeoun.goldcalc.ui.theme.RelicTextColor
import com.hongmyeoun.goldcalc.ui.theme.UncommonBG
import com.hongmyeoun.goldcalc.ui.theme.UncommonColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class EquipmentVM : ViewModel() {

    private val _selectedEquipment = MutableStateFlow<CharacterEquipment?>(null)
    val selectedEquipment: StateFlow<CharacterEquipment?> = _selectedEquipment

    fun onEquipmentClicked(equipment: CharacterEquipment) {
        _selectedEquipment.value = equipment
    }

    fun onEquipmentDismissRequest() {
        _selectedEquipment.value = null
    }

    private val _selectedAccessory = MutableStateFlow<CharacterItem?>(null)
    val selectedAccessory: StateFlow<CharacterItem?> = _selectedAccessory

    fun onAccessoryClicked(accessory: CharacterItem) {
        _selectedAccessory.value = accessory
    }

    fun onAccessoryDismissRequest() {
        _selectedAccessory.value = null
    }

    fun gradeShorthandColor(shortGrade: String): Color {
        return when (shortGrade) {
            "최" -> OrangeQual
            "상" -> PurpleQual
            "중" -> GreenQual
            "하" -> BlueQual
            else -> Color.White
        }
    }

    private val _showBraDialog = MutableStateFlow(false)
    val showBraDialog: StateFlow<Boolean> = _showBraDialog
    fun onBraDismissRequest() {
        _showBraDialog.value = false
    }

    fun onBraClicked() {
        _showBraDialog.value = true
    }

    fun getItemBG(grade: String): Brush {
        val itemBG = when (grade) {
            EquipmentConsts.GRADE_ESTHER -> EstherBG
            EquipmentConsts.GRADE_ANCIENT -> AncientBG
            EquipmentConsts.GRADE_RELIC -> RelicBG
            EquipmentConsts.GRADE_EPIC -> EpicBG
            EquipmentConsts.GRADE_RARE -> RareBG
            else -> UncommonBG
        }
        return itemBG
    }

    fun getGradeBG(grade: String, brightAncient: Boolean = true): Color {
        val itemBG = when (grade) {
            EquipmentConsts.GRADE_ESTHER -> EsterColor
            EquipmentConsts.GRADE_ANCIENT -> if (brightAncient) AncientColor else AncientMiddle
            EquipmentConsts.GRADE_RELIC -> RelicTextColor
            EquipmentConsts.GRADE_LEGENDARY -> LegendaryTextColor
            EquipmentConsts.GRADE_EPIC -> EpicTextColor
            EquipmentConsts.GRADE_RARE -> RareTextColor
            else -> UncommonColor
        }
        return itemBG
    }

    fun getStoneColor(level: String): Color {
        return if (level.toInt() >= 3) {
            OrangeQual
        } else if (level.toInt() == 2) {
            PurpleQual
        } else if (level.toInt() == 1 ) {
            BlueQual
        } else {
            RedQual
        }
    }

    fun grindEffectSize(input: String?): String {
        val inputSize = input?.split("\n")?.size
        return if (inputSize != null) "연마 +$inputSize" else "연마 없음"
    }

    fun arkPoint(input: String): Int {
        val regex = "\\d+".toRegex()
        val match = regex.find(input)
        return match?.value?.toInt() ?: 0
    }

    fun grindEffects(grind: String): List<String> {
        return grind
            .replace("세레나데, 신앙, 조화 게이지 획득량", "아이덴티티 게이지 획득량(폿)")
            .split("\n")
    }

    fun grindOptionLevel(grind: String): String {
        return GrindEffects.effectsQual(grind)
    }

    fun grindOptionColor(grindOptionLevel: String): Color {
        return when (grindOptionLevel) {
            "상" -> LegendaryTextColor
            "중" -> EpicTextColor
            "하" -> RareTextColor
            else -> Color.White
        }
    }

    fun braceletOptionLevel(tooltip: String) : String {
        val output = if (tooltip.contains("00B5FF")) {
            "하"
        } else if (tooltip.contains("CE43FC")) {
            "중"
        } else if (tooltip.contains("FE9600")){
            "상"
        } else {
            "3티어"
        }

        return output
    }

    fun braceletEffectShorts(tooltip: String) : String {
        return BraceletEffects.effectShortName(tooltip)
    }

    fun braceletColoredText(effectName: String, effectOptionLevel: String): AnnotatedString {
        return buildAnnotatedString {
            if (effectName != Profile.EFFECT) {
                append("$effectName ")
            }
            withStyle(
                style = SpanStyle(
                    color = grindOptionColor(effectOptionLevel)
                )
            ) {
                append(effectOptionLevel)
            }
        }
    }

    fun nullEquipmentIcon(type: String): String {
        return when(type) {
            HEAD ->  NO_HEAD_ICON
            SHOULDER -> NO_SHOULDER_ICON
            CHEST -> NO_CHEST_ICON
            PANTS -> NO_PANTS_ICON
            BELT -> NO_BELT_ICON
            GLOVES -> NO_GLOVES_ICON
            WEAPON -> NO_WEAPON_ICON
            BRACER -> NO_BRACER_ICON
            NECKLACE -> NO_NECKLACE_ICON
            EARRINGS -> NO_EARRINGS_ICON
            RING -> NO_RINGS_ICON
            BRACELET -> NO_BRACELET_ICON
            ORB -> NO_ORB_ICON
            SEAL -> NO_SEAL_ICON
            RELIC_ITEM -> NO_RELIC_ICON
            ABILITY_STONE -> NO_ABILLITY_STONE_ICON
            else -> NO_HEAD_ICON
        }
    }

    fun getSimpleEngraving(engraving: String): String {
        val simpleName = mapOf(
            "결투의 대가" to "결대",
            "급소 타격" to "급타",
            "기습의 대가" to "기습",
            "구슬동자" to "구동",
            "돌격대장" to "돌대",
            "속전속결" to "속속",
            "슈퍼 차지" to "슈차",
            "아드레날린" to "아드",
            "에테르 포식자" to "에포",
            "예리한 둔기" to "예둔",
            "저주받은 인형" to "저받",
            "정기 흡수" to "정흡",
            "중갑 착용" to "중갑",
            "정밀 단도" to "정단",
            "질량 증가" to "질증",
            "최대 마나 증가" to "최마증",
            "마나의 흐름" to "마흐",
            "타격의 대가" to "타대",
            "폭발물 전문가" to "폭전",
            "분노의 망치" to "분망",
            "중력 수련" to "중수",
            "광전사의 비기" to "비기",
            "고독한 기사" to "고기",
            "전투 태세" to "전태",
            "축복의 오라" to "축오",
            "세맥타통" to "세맥",
            "역천지체" to "역천",
            "수라의 길" to "수라",
            "권왕파천무" to "권왕",
            "일격필살" to "일격",
            "극의: 체술" to "체술",
            "충격 단련" to "충단",
            "사냥의 시간" to "사시",
            "피스메이커" to "피메",
            "강화 무기" to "강무",
            "포격 강화" to "포강",
            "화력 강화" to "화강",
            "진화의 유산" to "유산",
            "아르데타인의 기술" to "기술",
            "두 번째 동료" to "두동",
            "죽음의 습격" to "죽습",
            "절실한 구원" to "절구",
            "넘치는 교감" to "교감",
            "상급 소환사" to "상소",
            "황제의 칙령" to "황제",
            "황후의 은총" to "황후",
            "멈출 수 없는 충동" to "충동",
            "완벽한 억제" to "억제",
            "달의 소리" to "달소",
            "잔재된 기운" to "잔재",
            "그믐의 경계" to "그믐",
            "만월의 집행자" to "만월",
            "질풍노도" to "질풍",
            "공격력 감소" to "공감",
            "공격속도 감소" to "공속감",
            "이동속도 감소" to "이속감",
            "방어력 감소" to "방감",
        )
        return simpleName[engraving] ?: engraving
    }
}
