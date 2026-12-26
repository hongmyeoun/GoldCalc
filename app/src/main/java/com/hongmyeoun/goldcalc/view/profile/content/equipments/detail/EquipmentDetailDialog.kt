package com.hongmyeoun.goldcalc.view.profile.content.equipments.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.htmlStyledText
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterEquipment
import com.hongmyeoun.goldcalc.ui.theme.ImageBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleBoldWhite12
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.profile.EquipmentVM

@Composable
fun EquipmentDetailDialog(
    viewModel: EquipmentVM,
    equipment: CharacterEquipment
) {
    Dialog(
        onDismissRequest = { viewModel.onEquipmentDismissRequest() }
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .background(ImageBG, RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            IconAndName(viewModel, equipment)

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))

            // Item Level & Tier
            Text(
                text = "아이템 레벨 ${equipment.itemLevel} (티어 4)",
                style = normalTextStyle(fontSize = 12.sp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 기본 효과
            if (equipment.basicEffect.isNotEmpty()) {
                EffectSection(title = "【기본 효과】", content = equipment.basicEffect)
            }

            // 재련 효과
            if (equipment.enhanceEffect.isNotEmpty()) {
                EffectSection(title = "【재련 효과】", content = equipment.enhanceEffect)
            }

            // 연마 효과
            if (equipment.enchantEffect.isNotEmpty() || equipment.enchantLevelText.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "【연마 효과】",
                        style = titleBoldWhite12()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(LightGrayBG, RoundedCornerShape(4.dp))
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Column {
                            if (equipment.enchantLevelText.isNotEmpty()) {
                                val grindTitle = equipment.enchantLevelText + "단계"
                                Text(
                                    text = grindTitle,
                                    style = normalTextStyle(color = Color(0xFFFFD200))
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            if (equipment.enchantEffect.isNotEmpty()) {
                                Text(
                                    text = htmlStyledText(equipment.enchantEffect),
                                    style = normalTextStyle()
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
@OptIn(ExperimentalGlideComposeApi::class)
private fun IconAndName(
    viewModel: EquipmentVM,
    equipment: CharacterEquipment
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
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
                modifier = Modifier.size(56.dp),
                model = equipment.itemIcon,
                contentDescription = "장비 이미지"
            )
        }
        Spacer(modifier = Modifier.width(16.dp))

        Column {
            val upgradeStr = if (equipment.enhanceLevel != null && equipment.enhanceLevel > 0) "+${equipment.enhanceLevel}" else ""
            Text(
                text = "$upgradeStr ${equipment.name}",
                style = titleTextStyle(color = viewModel.getGradeBG(equipment.grade))
            )
            Text(
                text = equipment.grade,
                style = normalTextStyle(fontSize = 12.sp, color = viewModel.getGradeBG(equipment.grade))
            )
        }
    }
}

@Composable
private fun EffectSection(title: String, content: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = titleBoldWhite12()
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .background(LightGrayBG, RoundedCornerShape(4.dp))
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text(
                text = htmlStyledText(content),
                style = normalTextStyle()
            )
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
}
