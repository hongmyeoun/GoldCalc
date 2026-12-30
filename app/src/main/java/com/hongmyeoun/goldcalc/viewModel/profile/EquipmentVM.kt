package com.hongmyeoun.goldcalc.viewModel.profile

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_BELT_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_BRACELET_ICON
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig.Companion.NO_BRACER_ICON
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
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.BELT
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.BRACELET
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.BRACER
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
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterEquipment
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterItem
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

    fun arkPoint(input: String): Int {
        val regex = "\\d+".toRegex()
        val match = regex.find(input)
        return match?.value?.toInt() ?: 0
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
            else -> NO_HEAD_ICON
        }
    }
}
