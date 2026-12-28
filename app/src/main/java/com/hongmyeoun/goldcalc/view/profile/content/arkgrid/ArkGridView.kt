package com.hongmyeoun.goldcalc.view.profile.content.arkgrid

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
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.htmlStyledText
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGrid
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
        arkGridDetail?.let { _ ->
            ArkGridView(
                arkGrid = it,
                arkTitle = arkPassive?.title
            )
        }
    }
}

@Composable
fun ArkGridView(
    arkGrid: ArkGrid,
    arkTitle: String?,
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
            title = "아크그리드"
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
    val isChaos = core.name.contains("혼돈")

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
            GlideImage(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp)),
                model = core.icon,
                contentDescription = "코어 이미지"
            )
            Spacer(modifier = Modifier.width(6.dp))

            if (!isChaos && orderText.isNotEmpty()) {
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

data class CoreMilestone(
    val point: String,
    val description: String
)

@Composable
@OptIn(ExperimentalGlideComposeApi::class)
private fun ArkGridDetailDialog(
    slots: List<ArkGridSlot>,
    slot: ArkGridSlot,
    viewModel: ArkGridVM
) {
    val totalWillPowerUsed = slots.sumOf { s -> s.gems?.size ?: 0 }
    val totalWillPowerMax = slots.size * 4

    val (milestones, condition) = parseCoreMilestonesAndCondition(slot.tooltip)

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
                GlideImage(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    model = slot.icon,
                    contentDescription = "코어 아이콘"
                )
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
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = m.point,
                                style = titleBoldWhite12().copy(fontSize = 12.sp, color = Color(0xFFFFD200)),
                                modifier = Modifier.width(42.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = htmlStyledText(m.description),
                                style = normalTextStyle(fontSize = 11.sp),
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
        }
    }
}

private fun parseCoreMilestonesAndCondition(tooltipStr: String): Pair<List<CoreMilestone>, String> {
    val milestones = mutableListOf<CoreMilestone>()
    var condition = ""
    try {
        val json = com.google.gson.JsonParser.parseString(tooltipStr).asJsonObject
        for (i in 0..15) {
            val key = com.hongmyeoun.goldcalc.model.profile.Common.currentElementKey(i)
            if (json.has(key)) {
                val element = json.get(key)?.takeIf { it.isJsonObject }?.asJsonObject
                val value = element?.get("value")
                if (value != null && value.isJsonObject) {
                    val sub = value.asJsonObject
                    val t0 = sub.get("Element_000")?.asString ?: ""
                    val t1 = sub.get("Element_001")?.asString ?: ""
                    val cleanT0 = t0.replace(Regex("<.*?>"), "").trim()

                    if (cleanT0.contains("코어 옵션") && !cleanT0.contains("조건")) {
                        val cleaned = t1.replace(Regex("(?i)<br\\s*/?>"), "\n")
                        cleaned.split("\n").forEach { line ->
                            val rawLine = line.trim()
                            val match = Regex("(?i)\\[?(\\d+P)\\]?").find(rawLine)
                            if (match != null) {
                                val pt = match.groupValues[1]
                                val matchRange = match.range
                                var descWithHtml = rawLine.substring(matchRange.last + 1).trim()
                                descWithHtml = descWithHtml.replace(Regex("(?i)^</?font[^>]*>"), "").trim()

                                if (descWithHtml.isNotEmpty()) {
                                    milestones.add(CoreMilestone(if (pt.endsWith("P")) pt else "${pt}P", descWithHtml))
                                }
                            } else if (rawLine.isNotEmpty()) {
                                if (milestones.isNotEmpty()) {
                                    val last = milestones.last()
                                    milestones[milestones.size - 1] = last.copy(description = "${last.description}\n$rawLine")
                                }
                            }
                        }
                    } else if (cleanT0.contains("조건")) {
                        condition = t1
                    }
                }
            }
        }
    } catch (_: Exception) {
    }
    return Pair(milestones.distinctBy { it.point + it.description }, condition)
}
