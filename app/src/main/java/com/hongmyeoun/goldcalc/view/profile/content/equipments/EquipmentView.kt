package com.hongmyeoun.goldcalc.view.profile.content.equipments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.hongmyeoun.goldcalc.model.constants.viewConst.Profile
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterAccessory
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterItem
import com.hongmyeoun.goldcalc.ui.theme.LightGrayTransBG
import com.hongmyeoun.goldcalc.view.profile.content.equipments.accessory.Accessory
import com.hongmyeoun.goldcalc.view.profile.content.equipments.detail.AccessoryDetailDialog
import com.hongmyeoun.goldcalc.view.profile.content.equipments.detail.BraceletDetail
import com.hongmyeoun.goldcalc.view.profile.content.equipments.detail.EquipmentDetailDialog
import com.hongmyeoun.goldcalc.view.profile.content.equipments.equipment.Equipment
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.profile.EquipmentVM
import com.hongmyeoun.goldcalc.viewModel.profile.ProfileVM

@Composable
fun Equipments(
    viewModel: ProfileVM
) {
    // 장비
    val equipment by viewModel.equipments.collectAsState()

    equipment?.let { equipmentList ->
        val equipmentVM = EquipmentVM()
        EquipmentView(
            characterEquipment = equipmentList,
            viewModel = equipmentVM
        )
    }
}

@Composable
fun EquipmentView(
    characterEquipment: List<CharacterItem>,
    viewModel: EquipmentVM
) {
    val showBraDialog by viewModel.showBraDialog.collectAsState()
    val selectedEquipment by viewModel.selectedEquipment.collectAsState()
    val selectedAccessory by viewModel.selectedAccessory.collectAsState()

    if (showBraDialog) {
        BraceletDetail(viewModel, characterEquipment)
    } else if (selectedEquipment != null) {
        EquipmentDetailDialog(viewModel = viewModel, equipment = selectedEquipment!!)
    } else if (selectedAccessory != null) {
        if (selectedAccessory is CharacterAccessory) {
            AccessoryDetailDialog(viewModel = viewModel, accessory = selectedAccessory as CharacterAccessory)
        }
    }

    Column(
        modifier = Modifier
            .background(LightGrayTransBG, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        EquipmentAndAccessory(
            characterEquipment = characterEquipment,
            viewModel = viewModel
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun EquipmentAndAccessory(
    characterEquipment: List<CharacterItem>,
    viewModel: EquipmentVM
) {
    Text(
        text = Profile.EQUIPMENT,
        style = titleTextStyle(),
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        Equipment(
            modifier = Modifier.weight(0.7f),
            characterEquipment = characterEquipment,
            viewModel = viewModel
        )

        Accessory(
            modifier = Modifier.weight(0.7f),
            characterEquipment = characterEquipment,
            viewModel = viewModel
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
}
