package com.hongmyeoun.goldcalc.view.profile.content.equipments.equipment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterEquipment
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterItem
import com.hongmyeoun.goldcalc.ui.theme.BlackTransBG
import com.hongmyeoun.goldcalc.view.common.TextChip
import com.hongmyeoun.goldcalc.view.profile.content.equipments.EquipmentIcon
import com.hongmyeoun.goldcalc.view.profile.content.equipments.UpgradeQualityRow
import com.hongmyeoun.goldcalc.viewModel.profile.EquipmentVM

@Composable
fun Equipment(
    modifier: Modifier,
    characterEquipment: List<CharacterItem>,
    viewModel: EquipmentVM
) {
    Column(
        modifier = modifier
    ) {
        val equipment = characterEquipment.filterIsInstance<CharacterEquipment>()

        val equipmentList = listOf(
            EquipmentConsts.HEAD,
            EquipmentConsts.SHOULDER,
            EquipmentConsts.CHEST,
            EquipmentConsts.PANTS,
            EquipmentConsts.BELT,
            EquipmentConsts.GLOVES,
            EquipmentConsts.WEAPON,
            EquipmentConsts.BRACER
        )

        equipmentList.forEach { type ->
            val item = equipment.find { it.type == type }
            if (item != null) {
                EquipmentUI(
                    equipment = item,
                    viewModel = viewModel
                )
            } else {
                EquipmentIcon(
                    type = type,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun EquipmentUI(
    equipment: CharacterEquipment,
    viewModel: EquipmentVM
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        EquipmentIcon(
            equipment = equipment,
            viewModel = viewModel
        )
        Spacer(modifier = Modifier.width(6.dp))

        Column {
            UpgradeQualityRow(
                viewModel = viewModel,
                grade = equipment.grade,
                upgrade = equipment.upgradeLevel,
                itemLevel = equipment.itemLevel,
            )
        }
    }
    Spacer(modifier = Modifier.height(4.dp))
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun EquipmentIcon(
    equipment: CharacterEquipment,
    viewModel: EquipmentVM
) {
    Box(
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(
                    brush = viewModel.getItemBG(equipment.grade),
                    shape = RoundedCornerShape(8.dp)
                )
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
        ) {
            GlideImage(
                modifier = Modifier
                    .size(56.dp),
                model = equipment.itemIcon,
                contentDescription = "장비 아이콘",
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(2.dp)
            ) {
                TextChip(
                    text = equipment.type,
                    borderless = true,
                    customBGColor = BlackTransBG,
                    customRoundedCornerSize = 8.dp,
                    customTextSize = 8.sp
                )
            }
        }
    }
}
