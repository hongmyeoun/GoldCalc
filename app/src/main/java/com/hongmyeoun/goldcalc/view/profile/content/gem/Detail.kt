package com.hongmyeoun.goldcalc.view.profile.content.gem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.COOLTIME
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.DEAL
import com.hongmyeoun.goldcalc.model.common.htmlStyledText
import com.hongmyeoun.goldcalc.model.profile.gem.Gem
import com.hongmyeoun.goldcalc.ui.theme.BlackTransBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.common.TextChip
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleBoldWhite12
import com.hongmyeoun.goldcalc.viewModel.profile.GemVM

@Composable
fun Detail(
    gemList: List<Gem>,
    viewModel: GemVM = viewModel()
) {
    Row {
        GemDetail(
            modifier = Modifier.weight(1f),
            effectType = DEAL,
            gemList = gemList,
            viewModel = viewModel
        )
        GemDetail(
            modifier = Modifier.weight(1f),
            effectType = COOLTIME,
            gemList = gemList,
            viewModel = viewModel
        )
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun GemDetail(
    modifier: Modifier,
    effectType: String,
    gemList: List<Gem>,
    viewModel: GemVM
) {
    Column(
        modifier = modifier.background(BlackTransBG, RoundedCornerShape(4.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .background(
                    color = LightGrayBG,
                    shape = RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (effectType == DEAL) "피해 슬롯" else "가속 슬롯",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        gemList.filter { it.type == effectType }.sortedByDescending { it.level }.forEach { gem ->
            Row(
                modifier = Modifier.padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Column {
                        Row {
                            GlideImage(
                                modifier = Modifier
                                    .size(44.dp)
                                    .border(
                                        width = 1.dp,
                                        color = Color.White,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clip(RoundedCornerShape(10.dp)),
                                model = gem.skillIcon,
                                contentScale = ContentScale.Crop,
                                contentDescription = "보석 아이콘"
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                        TextChip(text = "${gem.level}")
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = gem.name,
                        style = titleBoldWhite12().copy(
                            color = viewModel.getGradeBG(gem.grade),
                            fontSize = 12.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = gem.skill,
                        style = normalTextStyle(color = Color.LightGray, fontSize = 11.sp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val filteredEffects = gem.effects.filter { effectLine ->
                        if (effectType == DEAL) {
                            (effectLine.contains("피해") || effectLine.contains("무력화") || effectLine.contains("기본 공격력")) &&
                            !effectLine.contains("재사용 대기시간") && !effectLine.contains("쿨타임") && !effectLine.contains("시전 속도")
                        } else {
                            (effectLine.contains("재사용 대기시간") || effectLine.contains("쿨타임") || effectLine.contains("스킬 시전 속도") || effectLine.contains("기본 공격력")) &&
                            !effectLine.contains("피해량") && !effectLine.contains("스킬 피해") && !effectLine.contains("무력화")
                        }
                    }

                    filteredEffects.forEach { effectLine ->
                        val cleanEffect = htmlStyledText(effectLine)
                        val textColor = when {
                            effectLine.contains("기본 공격력") -> Color(0xFF99FF99) // Greenish
                            effectLine.contains("무력화") || effectLine.contains("시전 속도") -> Color(0xFFFFD200) // Yellow (same color as 무력화)
                            effectLine.contains("피해") -> Color(0xFFFF9999) // Pink/Red
                            effectLine.contains("재사용 대기시간") || effectLine.contains("쿨타임") -> Color(0xFF00B5FF) // Blue
                            else -> Color.White
                        }
                        Text(
                            text = cleanEffect,
                            style = normalTextStyle(fontSize = 11.sp, color = textColor)
                        )
                    }
                }
            }
        }
    }
}
