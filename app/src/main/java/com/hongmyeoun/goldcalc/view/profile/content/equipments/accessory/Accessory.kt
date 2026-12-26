package com.hongmyeoun.goldcalc.view.profile.content.equipments.accessory

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.R
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterAccessory
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterItem
import com.hongmyeoun.goldcalc.ui.theme.RedQual
import com.hongmyeoun.goldcalc.view.common.noRippleClickable
import com.hongmyeoun.goldcalc.view.profile.content.equipments.EquipmentIcon
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleBoldWhite12
import com.hongmyeoun.goldcalc.viewModel.profile.EquipmentVM

@Composable
fun Accessory(
    modifier: Modifier,
    characterEquipment: List<CharacterItem>,
    viewModel: EquipmentVM
) {
    Column(
        modifier = modifier
    ) {
        val accessory = characterEquipment.filterIsInstance<CharacterAccessory>()

        // 1. 목걸이
        if (accessory.find { it.type == EquipmentConsts.NECKLACE } != null) {
            val item = accessory.find { it.type == EquipmentConsts.NECKLACE }!!
            AccessoryUI(
                accessory = item,
                viewModel = viewModel,
                onClick = { viewModel.onAccessoryClicked(item) }
            )
        } else {
            EquipmentIcon(
                type = EquipmentConsts.NECKLACE,
                viewModel = viewModel
            )
        }

        // 2. 귀걸이 (2개)
        val earrings = accessory.filter { it.type == EquipmentConsts.EARRINGS }
        repeat(2) { index ->
            if (earrings.size > index) {
                val item = earrings[index]
                AccessoryUI(
                    accessory = item,
                    viewModel = viewModel,
                    onClick = { viewModel.onAccessoryClicked(item) }
                )
            } else {
                EquipmentIcon(
                    type = EquipmentConsts.EARRINGS,
                    viewModel = viewModel
                )
            }
        }

        // 3. 반지 (2개)
        val rings = accessory.filter { it.type == EquipmentConsts.RING }
        repeat(2) { index ->
            if (rings.size > index) {
                val item = rings[index]
                AccessoryUI(
                    accessory = item,
                    viewModel = viewModel,
                    onClick = { viewModel.onAccessoryClicked(item) }
                )
            } else {
                EquipmentIcon(
                    type = EquipmentConsts.RING,
                    viewModel = viewModel
                )
            }
        }

        // 4. 팔찌
        if (accessory.find { it.type == EquipmentConsts.BRACELET } != null) {
            val item = accessory.find { it.type == EquipmentConsts.BRACELET }!!
            AccessoryUI(
                accessory = item,
                viewModel = viewModel,
                onClick = { viewModel.onAccessoryClicked(item) }
            )
        } else {
            EquipmentIcon(
                type = EquipmentConsts.BRACELET,
                viewModel = viewModel
            )
        }

        // 5. 보주
        if (accessory.find { it.type == EquipmentConsts.ORB } != null) {
            val item = accessory.find { it.type == EquipmentConsts.ORB }!!
            AccessoryUI(
                accessory = item,
                viewModel = viewModel,
                onClick = { viewModel.onAccessoryClicked(item) }
            )
        } else {
            EquipmentIcon(
                type = EquipmentConsts.ORB,
                viewModel = viewModel
            )
        }

        // 6. 인장
        if (accessory.find { it.type == EquipmentConsts.SEAL } != null) {
            val item = accessory.find { it.type == EquipmentConsts.SEAL }!!
            AccessoryUI(
                accessory = item,
                viewModel = viewModel,
                onClick = { viewModel.onAccessoryClicked(item) }
            )
        } else {
            EquipmentIcon(
                type = EquipmentConsts.SEAL,
                viewModel = viewModel
            )
        }

        // 7. 성물
        if (accessory.find { it.type == EquipmentConsts.RELIC_ITEM } != null) {
            val item = accessory.find { it.type == EquipmentConsts.RELIC_ITEM }!!
            AccessoryUI(
                accessory = item,
                viewModel = viewModel,
                onClick = { viewModel.onAccessoryClicked(item) }
            )
        } else {
            EquipmentIcon(
                type = EquipmentConsts.RELIC_ITEM,
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun AccessoryUI(
    accessory: CharacterAccessory,
    viewModel: EquipmentVM,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        EquipmentIcon(
            accessory = accessory,
            viewModel = viewModel
        )
        Spacer(modifier = Modifier.width(6.dp))

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = accessory.name,
                style = titleBoldWhite12().copy(
                    fontSize = 12.sp,
                    color = viewModel.getGradeBG(accessory.grade)
                )
            )
            Spacer(modifier = Modifier.height(2.dp))

            if (accessory.type == EquipmentConsts.ORB) {
                if (accessory.orbSeasonText.isNotEmpty()) {
                    Text(
                        text = accessory.orbSeasonText,
                        style = normalTextStyle(fontSize = 11.sp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                if (accessory.orbParadisePower.isNotEmpty()) {
                    Text(
                        text = accessory.orbParadisePower,
                        style = normalTextStyle(fontSize = 11.sp, color = Color.Gray)
                    )
                }
            } else {
                Text(
                    text = "아이템 레벨 ${accessory.itemLevel}",
                    style = normalTextStyle(fontSize = 11.sp)
                )
                if (accessory.grindEffectText.isNotEmpty() || accessory.phaseLevelText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (accessory.grindEffectText.isNotEmpty()) {
                            Text(
                                text = accessory.grindEffectText,
                                style = normalTextStyle(fontSize = 11.sp, color = Color.Gray)
                            )
                        }
                        if (accessory.grindEffectText.isNotEmpty() && accessory.phaseLevelText.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        if (accessory.phaseLevelText.isNotEmpty()) {
                            Text(
                                text = accessory.phaseLevelText,
                                style = normalTextStyle(fontSize = 11.sp, color = Color.Gray)
                            )
                        }
                    }
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(4.dp))
}