package com.hongmyeoun.goldcalc.viewModel.profile

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGrid
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGridDetail
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGridGem
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGridSlot
import com.hongmyeoun.goldcalc.model.profile.arkGrid.CoreMilestone
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ParsedGemInfo
import com.hongmyeoun.goldcalc.ui.theme.AncientBG
import com.hongmyeoun.goldcalc.ui.theme.AncientColor
import com.hongmyeoun.goldcalc.ui.theme.AncientMiddle
import com.hongmyeoun.goldcalc.ui.theme.EpicBG
import com.hongmyeoun.goldcalc.ui.theme.EpicTextColor
import com.hongmyeoun.goldcalc.ui.theme.EstherBG
import com.hongmyeoun.goldcalc.ui.theme.EsterColor
import com.hongmyeoun.goldcalc.ui.theme.LegendaryTextColor
import com.hongmyeoun.goldcalc.ui.theme.RareBG
import com.hongmyeoun.goldcalc.ui.theme.RareTextColor
import com.hongmyeoun.goldcalc.ui.theme.RelicBG
import com.hongmyeoun.goldcalc.ui.theme.RelicTextColor
import com.hongmyeoun.goldcalc.ui.theme.UncommonBG
import com.hongmyeoun.goldcalc.ui.theme.UncommonColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ArkGridVM : ViewModel() {
    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog

    private val _selectedSlot = MutableStateFlow<ArkGridSlot?>(null)
    val selectedSlot: StateFlow<ArkGridSlot?> = _selectedSlot

    fun onCoreClicked(slot: ArkGridSlot) {
        _selectedSlot.value = slot
        _showDialog.value = true
    }

    fun onDismissRequest() {
        _showDialog.value = false
        _selectedSlot.value = null
    }

    fun parseCoreMilestonesAndCondition(tooltipStr: String): Pair<List<CoreMilestone>, String> {
        return ArkGridDetail(ArkGrid(null, null)).parseCoreMilestonesAndCondition(tooltipStr)
    }

    fun parseGemDetailInfo(gem: ArkGridGem): ParsedGemInfo {
        return ArkGridDetail(ArkGrid(null, null)).parseGemDetailInfo(gem)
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
}
