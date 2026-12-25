package com.hongmyeoun.goldcalc.view.profile.content.equipments.equipment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterEquipment
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterItem
import com.hongmyeoun.goldcalc.ui.theme.BlackTransBG
import com.hongmyeoun.goldcalc.view.common.TextChip
import com.hongmyeoun.goldcalc.view.common.noRippleClickable
import com.hongmyeoun.goldcalc.view.profile.content.equipments.EquipmentIcon
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleBoldWhite12
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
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
                    viewModel = viewModel,
                    onClick = { viewModel.onEquipmentClicked(item) }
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
    viewModel: EquipmentVM,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable { onClick() },
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        EquipmentIcon(
            equipment = equipment,
            viewModel = viewModel
        )
        Spacer(modifier = Modifier.width(6.dp))

        Column(
            horizontalAlignment = Alignment.Start
        ) {
            val upgradeStr = if (equipment.enhanceLevel != null && equipment.enhanceLevel > 0) "+${equipment.enhanceLevel}" else ""
            Text(
                text = "$upgradeStr ${equipment.name}",
                style = titleBoldWhite12().copy(
                    fontSize = 12.sp,
                    color = viewModel.getGradeBG(equipment.grade)
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "아이템 레벨 ${equipment.itemLevel}",
                style = normalTextStyle(fontSize = 11.sp)
            )
            if (equipment.enchantLevelText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = equipment.enchantLevelText,
                    style = normalTextStyle(fontSize = 11.sp, color = Color.Gray)
                )
            }
            if (equipment.extraEffect.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = equipment.extraEffect,
                    style = normalTextStyle(fontSize = 11.sp, color = Color(0xFF3CF2E6))
                )
            }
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
