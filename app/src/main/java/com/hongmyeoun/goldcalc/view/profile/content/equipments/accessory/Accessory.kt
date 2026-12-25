package com.hongmyeoun.goldcalc.view.profile.content.equipments.accessory

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.R
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterAccessory
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterItem
import com.hongmyeoun.goldcalc.ui.theme.RedQual
import com.hongmyeoun.goldcalc.view.common.noRippleClickable
import com.hongmyeoun.goldcalc.view.profile.content.equipments.EquipmentIcon
import com.hongmyeoun.goldcalc.view.profile.content.equipments.UpgradeQualityRow
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.viewModel.profile.EquipmentVM

@Composable
fun Accessory(
    modifier: Modifier,
    characterEquipment: List<CharacterItem>,
    viewModel: EquipmentVM
) {
    Column(
        modifier = modifier
            .noRippleClickable { viewModel.onAccClicked() }
    ) {
        val accessory = characterEquipment.filterIsInstance<CharacterAccessory>()

        // 1. 목걸이
        if (accessory.find { it.type == EquipmentConsts.NECKLACE } != null) {
            AccessoryUI(
                accessory = accessory.find { it.type == EquipmentConsts.NECKLACE }!!,
                viewModel = viewModel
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
                AccessoryUI(
                    accessory = earrings[index],
                    viewModel = viewModel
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
                AccessoryUI(
                    accessory = rings[index],
                    viewModel = viewModel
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
            AccessoryUI(
                accessory = accessory.find { it.type == EquipmentConsts.BRACELET }!!,
                viewModel = viewModel
            )
        } else {
            EquipmentIcon(
                type = EquipmentConsts.BRACELET,
                viewModel = viewModel
            )
        }

        // 5. 보주
        if (accessory.find { it.type == EquipmentConsts.ORB } != null) {
            AccessoryUI(
                accessory = accessory.find { it.type == EquipmentConsts.ORB }!!,
                viewModel = viewModel
            )
        } else {
            EquipmentIcon(
                type = EquipmentConsts.ORB,
                viewModel = viewModel
            )
        }

        // 6. 인장
        if (accessory.find { it.type == EquipmentConsts.SEAL } != null) {
            AccessoryUI(
                accessory = accessory.find { it.type == EquipmentConsts.SEAL }!!,
                viewModel = viewModel
            )
        } else {
            EquipmentIcon(
                type = EquipmentConsts.SEAL,
                viewModel = viewModel
            )
        }

        // 7. 성물
        if (accessory.find { it.type == EquipmentConsts.RELIC_ITEM } != null) {
            AccessoryUI(
                accessory = accessory.find { it.type == EquipmentConsts.RELIC_ITEM }!!,
                viewModel = viewModel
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
    viewModel: EquipmentVM
) {
    Row {
        EquipmentIcon(
            accessory = accessory,
            viewModel = viewModel
        )
        Spacer(modifier = Modifier.width(4.dp))

        Column {
            UpgradeQualityRow(
                viewModel = viewModel,
                grade = accessory.grade
            )
            Column {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = viewModel.grindEffectSize(accessory.grindEffect),
                    style = normalTextStyle()
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(4.dp))
}

@Composable
@OptIn(ExperimentalGlideComposeApi::class)
fun EngravingStr(
    viewModel: EquipmentVM,
    engravingName: String,
    engravingLv: Int?,
    isLast: Boolean = false,
    lastSpacer: Boolean = false
) {
    val textColor = if (isLast) RedQual else Color.White
    val img = if (isLast) R.drawable.img_penalty_ability_stone else R.drawable.img_awaken_ability_stone

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = viewModel.getSimpleEngraving(engravingName),
            style = normalTextStyle(color = textColor)
        )
        Spacer(modifier = Modifier.width(4.dp))

        GlideImage(
            modifier = Modifier.size(15.dp),
            model = img,
            contentDescription = "돌 각성 포인트"
        )
        Spacer(modifier = Modifier.width(2.dp))

        Text(
            text = "${engravingLv ?: 0}",
            style = normalTextStyle(color = textColor)
        )
    }

    if (!isLast || lastSpacer) {
        Spacer(modifier = Modifier.height(2.dp))
    }
}
