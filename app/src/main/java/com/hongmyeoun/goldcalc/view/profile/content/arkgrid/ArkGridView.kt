package com.hongmyeoun.goldcalc.view.profile.content.arkgrid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.htmlStyledText
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGrid
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGridCoreAndGemsTooltips
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGridCoreMaster
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGridEffects
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGridSlot
import com.hongmyeoun.goldcalc.ui.theme.ArkPassiveEnlightenment
import com.hongmyeoun.goldcalc.ui.theme.ImageBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayTransBG
import com.hongmyeoun.goldcalc.ui.theme.RareTextColor
import com.hongmyeoun.goldcalc.view.common.TextChip
import com.hongmyeoun.goldcalc.view.common.noRippleClickable
import com.hongmyeoun.goldcalc.view.profile.Title
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleBoldWhite12
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.profile.ArkGridVM
import com.hongmyeoun.goldcalc.viewModel.profile.ProfileVM

@Composable
fun ArkGrid(
    viewModel: ProfileVM
) {
    val arkGrid by viewModel.arkGrid.collectAsState()
    val arkPassive by viewModel.arkPassive.collectAsState()
    val arkGridDetail by viewModel.arkGridDetail.collectAsState()

    arkGrid?.let {
        arkGridDetail?.let { details ->
            ArkGridView(
                arkGrid = it,
                arkTitle = arkPassive?.title,
                arkGridDetail = details
            )
        }
    }
}

@Composable
fun ArkGridView(
    arkGrid: ArkGrid,
    arkTitle: String?,
    arkGridDetail: List<ArkGridCoreAndGemsTooltips>,
    viewModel: ArkGridVM = viewModel()
) {
    val showDialog by viewModel.showDialog.collectAsState()
    val selectedSlot by viewModel.selectedSlot.collectAsState()

    if (showDialog && selectedSlot != null) {
        ArkGridDetailDialog(
            slots = arkGrid.slots ?: emptyList(),
            slot = selectedSlot!!,
            viewModel = viewModel
        )
    }

    Column(
        modifier = Modifier
            .background(LightGrayTransBG, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Title(
            title = "아크그리드",
            onClick = {}
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            arkGrid.slots?.forEach {
                CoreSimple(
                    core = it,
                    arkTitle = arkTitle,
                    viewModel = viewModel
                )
                Spacer(modifier = Modifier.height(3.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))
            arkGrid.effects?.forEach {
                GemEffects(gemEffect = it)
            }
        }
    }
}

@Composable
private fun GemEffects(gemEffect: ArkGridEffects) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.Start
        ) {
            Spacer(modifier = Modifier.width(34.dp))
            Text(
                text = gemEffect.name,
                color = Color.White
            )
        }
        Row(
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "Lv.${gemEffect.level}",
                color = RareTextColor
            )
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun CoreSimple(
    core: ArkGridSlot,
    arkTitle: String?,
    viewModel: ArkGridVM
) {
    val coreNameColor = viewModel.getGradeBG(core.grade)
    val orderText = ArkGridCoreMaster.getCoreOrderText(arkTitle ?: "", core.name)
    val isOrder = core.name.contains("질서")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable { viewModel.onCoreClicked(core) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        brush = viewModel.getItemBG(core.grade),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clip(RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                GlideImage(
                    modifier = Modifier.size(26.dp),
                    model = core.icon,
                    contentScale = ContentScale.Crop,
                    contentDescription = "코어 이미지"
                )
            }
            Spacer(modifier = Modifier.width(6.dp))

            // Only Order Cores (질서 코어) show the number TextChip. Chaos Cores (혼돈 코어) do NOT show any TextChip.
            if (isOrder && orderText.isNotEmpty()) {
                val darkerBG = coreNameColor.copy(
                    red = coreNameColor.red * 0.7f,
                    green = coreNameColor.green * 0.7f,
                    blue = coreNameColor.blue * 0.7f
                )
                TextChip(
                    text = orderText,
                    customBGColor = darkerBG,
                    borderless = true,
                    customTextSize = 10.sp,
                    customPadding = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }

            Text(
                text = core.name,
                color = coreNameColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
        Row(
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "${core.point}P",
                color = ArkPassiveEnlightenment,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
@OptIn(ExperimentalGlideComposeApi::class, ExperimentalLayoutApi::class)
private fun ArkGridDetailDialog(
    slots: List<ArkGridSlot>,
    slot: ArkGridSlot,
    viewModel: ArkGridVM
) {
    val totalWillPowerUsed = slots.sumOf { s -> s.gems?.size ?: 0 }
    val totalWillPowerMax = slots.size * 4

    val (milestones, condition) = viewModel.parseCoreMilestonesAndCondition(slot.tooltip)
    val currentCorePoint = slot.point

    Dialog(
        onDismissRequest = { viewModel.onDismissRequest() }
    ) {
        Column(
            modifier = Modifier
                .background(ImageBG, RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Top Summary Bar: 등급 고대 | 의지력 17/17
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "등급 ",
                    style = normalTextStyle(fontSize = 12.sp, color = Color.Gray)
                )
                Text(
                    text = slot.grade,
                    style = titleBoldWhite12().copy(fontSize = 12.sp, color = viewModel.getGradeBG(slot.grade))
                )
                Text(
                    text = "의지력 $totalWillPowerUsed/$totalWillPowerMax",
                    style = normalTextStyle(fontSize = 12.sp, color = Color.White)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))

            // Core name & Icon header
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            brush = viewModel.getItemBG(slot.grade),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    GlideImage(
                        modifier = Modifier.size(34.dp),
                        model = slot.icon,
                        contentScale = ContentScale.Crop,
                        contentDescription = "코어 아이콘"
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = slot.name,
                        style = titleTextStyle(fontSize = 14.sp, color = viewModel.getGradeBG(slot.grade))
                    )
                    Text(
                        text = "포인트 : ${slot.point}P",
                        style = normalTextStyle(fontSize = 11.sp, color = Color.Gray)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Milestones box
            Box(
                modifier = Modifier
                    .background(LightGrayBG, RoundedCornerShape(4.dp))
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Column {
                    milestones.forEach { m ->
                        val pointInt = m.point.replace("P", "").trim().toIntOrNull() ?: 0
                        val isActivated = pointInt <= currentCorePoint
                        val pointColor = if (isActivated) Color(0xFFFFD200) else Color.Gray
                        val descColor = if (isActivated) Color.White else Color.Gray

                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = m.point,
                                style = titleBoldWhite12().copy(fontSize = 12.sp, color = pointColor),
                                modifier = Modifier.width(42.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = htmlStyledText(m.description),
                                style = normalTextStyle(fontSize = 11.sp, color = descColor),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (condition.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "조건",
                                style = titleBoldWhite12().copy(fontSize = 12.sp, color = Color.Gray),
                                modifier = Modifier.width(42.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = htmlStyledText(condition),
                                style = normalTextStyle(fontSize = 11.sp, color = Color.Gray),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Equipped Gems section in 2 columns
            if (!slot.gems.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "장착된 젬",
                    style = titleBoldWhite12().copy(fontSize = 12.sp, color = Color(0xFFFFD200))
                )
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    maxItemsInEachRow = 2,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    slot.gems.forEach { gem ->
                        val parsedGem = viewModel.parseGemDetailInfo(gem)
                        Column(
                            modifier = Modifier
                                .width(135.dp)
                                .padding(vertical = 4.dp)
                                .background(LightGrayBG, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(
                                            brush = viewModel.getItemBG(parsedGem.grade),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .clip(RoundedCornerShape(4.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GlideImage(
                                        modifier = Modifier.size(18.dp),
                                        model = parsedGem.icon,
                                        contentScale = ContentScale.Crop,
                                        contentDescription = "젬 아이콘"
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = parsedGem.name,
                                    style = titleBoldWhite12().copy(fontSize = 11.sp, color = viewModel.getGradeBG(parsedGem.grade))
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color(0xFFFFD200), fontSize = 9.sp)) {
                                        append("의지력 ${parsedGem.willPower}")
                                    }
                                    append("  ")
                                    withStyle(SpanStyle(color = Color(0xFF99FF99), fontSize = 9.sp)) {
                                        append(parsedGem.typeName)
                                    }
                                    append("  ")
                                    withStyle(SpanStyle(color = Color.Gray, fontSize = 9.sp)) {
                                        append("포인트 ${parsedGem.point}")
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            parsedGem.effects.forEach { eff ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 1.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = eff.name,
                                        style = normalTextStyle(fontSize = 10.sp, color = Color.White)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = eff.level,
                                            style = titleBoldWhite12().copy(fontSize = 10.sp, color = Color(0xFFFFD200))
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = eff.value,
                                            style = normalTextStyle(fontSize = 10.sp, color = Color(0xFF99FF99))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
