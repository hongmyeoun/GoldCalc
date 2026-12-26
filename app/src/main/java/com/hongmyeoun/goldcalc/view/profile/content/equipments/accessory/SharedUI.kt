package com.hongmyeoun.goldcalc.view.profile.content.equipments.accessory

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
import com.hongmyeoun.goldcalc.R
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts
import com.hongmyeoun.goldcalc.model.profile.equipment.AbilityStone
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterAccessory
import com.hongmyeoun.goldcalc.ui.theme.BlackTransBG
import com.hongmyeoun.goldcalc.view.common.TextChip
import com.hongmyeoun.goldcalc.viewModel.profile.EquipmentVM


@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun EquipmentIcon(
    accessory: CharacterAccessory,
    viewModel: EquipmentVM,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(
                    brush = viewModel.getItemBG(accessory.grade),
                    shape = RoundedCornerShape(8.dp)
                )
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
        ) {
            GlideImage(
                modifier = Modifier
                    .size(56.dp),
                model = accessory.itemIcon,
                contentDescription = "장비 아이콘",
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(2.dp)
            ) {
                TextChip(
                    text = accessory.type,
                    borderless = true,
                    customBGColor = BlackTransBG,
                    customRoundedCornerSize = 8.dp,
                    customTextSize = 8.sp
                )
            }

            // Bottom Center: Magic infusion grade shorthands (최, 상, 중, 하) inside the icon
            if (accessory.magicInfusionEffects.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 3.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        accessory.magicInfusionEffects.forEach { (_, _, shortGrade) ->
                            if (shortGrade.isNotEmpty()) {
                                TextChip(
                                    text = shortGrade,
                                    customBGColor = viewModel.gradeShorthandColor(shortGrade),
                                    borderless = true,
                                    customPadding = Modifier.padding(start = 3.dp, end = 3.dp, top = 1.dp, bottom = 1.dp),
                                    customTextSize = 11.sp
                                )
                                Spacer(modifier = Modifier.width(1.5.dp))
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
            ) {
                if (!accessory.arkPassivePoint.isNullOrEmpty()) {
                    Box {
                        Column {
                            TextChip(
                                text = "${viewModel.arkPoint(accessory.arkPassivePoint)}",
                                borderless = true,
                                customBGColor = BlackTransBG,
                                customPadding = Modifier.padding(start = 2.dp, end = 2.dp),
                                image = true,
                                yourImage = {
                                    GlideImage(
                                        modifier = Modifier
                                            .size(13.dp),
                                        model = R.drawable.icon_arkpassive_enlightenment,
                                        contentDescription = "초월 아이콘"
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                }
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                    }
                }


            }
        }
    }
}