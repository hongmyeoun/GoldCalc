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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.htmlStyledText
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterAccessory
import com.hongmyeoun.goldcalc.ui.theme.ImageBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleBoldWhite12
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.profile.EquipmentVM

@Composable
fun AccessoryDetailDialog(
    viewModel: EquipmentVM,
    accessory: CharacterAccessory
) {
    Dialog(
        onDismissRequest = { viewModel.onAccessoryDismissRequest() }
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .background(ImageBG, RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            IconAndName(viewModel, accessory)

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))

            // Item Level & Tier
            Text(
                text = "아이템 레벨 ${accessory.itemLevel} (티어 4)",
                style = normalTextStyle(fontSize = 12.sp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 기본 효과
            if (accessory.basicEffect.isNotEmpty()) {
                EffectSection(title = "【기본 효과】", content = accessory.basicEffect)
            }

            // 위상 / 마력 주입 효과
            if (accessory.phaseEffect.isNotEmpty() || accessory.phaseLevelText.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "【위상 기본 효과】",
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
                            if (accessory.phaseLevelText.isNotEmpty()) {
                                Text(
                                    text = "${accessory.phaseLevelText}단계",
                                    style = normalTextStyle(color = Color(0xFFFFD200))
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            if (accessory.phaseEffect.isNotEmpty()) {
                                Text(
                                    text = htmlStyledText(accessory.phaseEffect),
                                    style = normalTextStyle()
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 마력 주입 효과 (Stat name white, value + grade colored via ViewModel)
            if (accessory.magicInfusionEffects.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "【마력 주입 효과】",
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
                            accessory.magicInfusionEffects.forEach { (text, fullGrade, shortGrade) ->
                                val gradeCol = viewModel.gradeShorthandColor(shortGrade)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = buildAnnotatedString {
                                            val splitIndex = text.indexOf("+")
                                            if (splitIndex != -1) {
                                                val namePart = text.substring(0, splitIndex)
                                                val valuePart = text.substring(splitIndex)
                                                withStyle(SpanStyle(color = Color.White)) {
                                                    append(namePart)
                                                }
                                                withStyle(SpanStyle(color = gradeCol)) {
                                                    append(valuePart)
                                                    if (fullGrade.isNotEmpty()) {
                                                        append(" ($fullGrade)")
                                                    }
                                                }
                                            } else {
                                                withStyle(SpanStyle(color = gradeCol)) {
                                                    append(text)
                                                    if (fullGrade.isNotEmpty()) {
                                                        append(" ($fullGrade)")
                                                    }
                                                }
                                            }
                                        },
                                        style = normalTextStyle()
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 연마 효과
            if (accessory.grindEffectDetail.isNotEmpty() || accessory.grindEffectText.isNotEmpty()) {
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
                            if (accessory.grindEffectText.isNotEmpty()) {
                                val grindTitle = accessory.grindEffectText + "단계"
                                Text(
                                    text = grindTitle,
                                    style = normalTextStyle(color = Color(0xFFFFD200))
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            if (accessory.grindEffectDetail.isNotEmpty()) {
                                Text(
                                    text = htmlStyledText(accessory.grindEffectDetail),
                                    style = normalTextStyle()
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 보주 효과 (Orb)
            if (accessory.orbEffect.isNotEmpty()) {
                EffectSection(title = "【보주 효과】", content = accessory.orbEffect)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalGlideComposeApi::class)
private fun IconAndName(
    viewModel: EquipmentVM,
    accessory: CharacterAccessory
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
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
                modifier = Modifier.size(56.dp),
                model = accessory.itemIcon,
                contentDescription = "악세서리 이미지"
            )
        }
        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = accessory.name,
                style = titleTextStyle(color = viewModel.getGradeBG(accessory.grade))
            )
            Text(
                text = accessory.grade,
                style = normalTextStyle(fontSize = 12.sp, color = viewModel.getGradeBG(accessory.grade))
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
