package com.hongmyeoun.goldcalc.view.profile.content.skill

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.DEAL
import com.hongmyeoun.goldcalc.model.profile.gem.Gem
import com.hongmyeoun.goldcalc.model.profile.skills.SkillGem
import com.hongmyeoun.goldcalc.model.profile.skills.Skills
import com.hongmyeoun.goldcalc.ui.theme.BlackTransBG
import com.hongmyeoun.goldcalc.view.common.TextChip
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleBoldWhite12
import com.hongmyeoun.goldcalc.viewModel.profile.SkillVM

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Detail(skills: List<Skills>, gemList: List<Gem>?, viewModel: SkillVM) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        FlowRow(
            maxItemsInEachRow = 2,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            skills.forEach {
                if (it.level > 3 || it.damageGem != null || it.hasteGem != null || it.gem || it.tripods.any { tripod -> tripod.isSelected }) {
                    Box(
                        modifier = Modifier
                            .padding(3.dp)
                            .weight(1f)
                    ) {
                        DetailItem(it, gemList, viewModel)
                    }
                }
                if (it == skills.last()) {
                    if (skills.size % 2 == 1) {
                        Spacer(
                            modifier = Modifier
                                .width(1.dp)
                                .weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalGlideComposeApi::class)
private fun DetailItem(
    it: Skills,
    gemList: List<Gem>?,
    viewModel: SkillVM
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color.Black.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(8.dp)
    ) {
        // Top Row: Skill Icon (left) + Skill Name & Level
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkillIcon(it, isSimple = true, showTripodBadgeBottomEnd = true)
            Spacer(modifier = Modifier.width(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = it.name,
                    style = titleBoldWhite12().copy(fontSize = 12.sp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Lv.${it.level}",
                    style = normalTextStyle(fontSize = 10.sp, color = Color.Gray)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Content Row: Tripods on the left + Gems on the right, horizontally aligned
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Tripods aligned under the skill icon
            Column(
                modifier = Modifier.weight(1f)
            ) {
                it.tripods.forEach { tripod ->
                    if (tripod.isSelected) {
                        Row(
                            modifier = Modifier.padding(vertical = 0.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlideImage(
                                modifier = Modifier.size(12.dp),
                                model = tripod.icon,
                                contentDescription = "트라이포드 아이콘"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tripod.name,
                                style = normalTextStyle(fontSize = 10.sp, color = Color(0xFFC5E1A5))
                            )
                        }
                    }
                }
            }

            // Right: Gems placed to the right of the tripods
            gemList?.let { gemList ->
                if (it.damageGem != null || it.hasteGem != null || it.gem) {
                    SkillGemsDetail(it, gemList, viewModel)
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalGlideComposeApi::class)
fun SkillIcon(
    it: Skills,
    isSimple: Boolean = false,
    showTripodBadgeBottomEnd: Boolean = false
) {
    val iconSize = 32.dp
    Box(
        modifier = Modifier.size(iconSize),
        contentAlignment = Alignment.Center
    ) {
        GlideImage(
            modifier = Modifier
                .size(iconSize)
                .clip(CircleShape),
            model = it.icon,
            contentScale = ContentScale.Crop,
            contentDescription = "스킬 아이콘"
        )

        var tripodSlots = ""
        it.tripods.forEach { tripods ->
            if (tripods.isSelected) {
                tripodSlots += tripods.slot.toString()
            }
        }

        if (tripodSlots.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(if (showTripodBadgeBottomEnd) Alignment.BottomEnd else Alignment.TopStart)
                    .padding(1.dp)
            ) {
                TextChip(
                    text = tripodSlots,
                    borderless = true,
                    customBGColor = BlackTransBG,
                    customRoundedCornerSize = 4.dp,
                    customTextSize = 7.sp,
                    customPadding = Modifier.padding(start = 1.dp, end = 1.dp, top = 0.dp, bottom = 0.dp)
                )
            }
        }
    }
}

@Composable
private fun SkillGemsDetail(
    it: Skills,
    gemList: List<Gem>,
    viewModel: SkillVM
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        it.damageGem?.let { gem ->
            SkillGemBadgeItem(gem, Color(0xFFD32F2F), viewModel)
            Spacer(modifier = Modifier.width(3.dp))
        }
        it.hasteGem?.let { gem ->
            SkillGemBadgeItem(gem, Color(0xFF1976D2), viewModel)
            Spacer(modifier = Modifier.width(3.dp))
        }

        if (it.damageGem == null && it.hasteGem == null && it.gem) {
            val equipGemList = viewModel.gemFiltering(gemList, it)
            equipGemList.forEach { gem ->
                val color = if (gem.type == DEAL) Color(0xFFD32F2F) else Color(0xFF1976D2)
                LegacyGemBadgeItem(gem, color, viewModel)
                Spacer(modifier = Modifier.width(3.dp))
            }
        }
    }
}

@Composable
@OptIn(ExperimentalGlideComposeApi::class)
private fun SkillGemBadgeItem(
    gem: SkillGem,
    slotColor: Color,
    viewModel: SkillVM
) {
    val levelNum = Regex("\\d+").find(gem.level)?.value ?: gem.level
    Box(
        modifier = Modifier
            .size(28.dp)
            .background(
                brush = viewModel.getItemBG(gem.grade),
                shape = RoundedCornerShape(6.dp)
            )
            .clip(RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        GlideImage(
            modifier = Modifier.size(28.dp),
            model = gem.icon,
            contentScale = ContentScale.Crop,
            contentDescription = "보석 아이콘"
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(slotColor, RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Lv.$levelNum",
                style = normalTextStyle(fontSize = 8.sp, color = Color.White)
            )
        }
    }
}

@Composable
@OptIn(ExperimentalGlideComposeApi::class)
private fun LegacyGemBadgeItem(
    gem: Gem,
    slotColor: Color,
    viewModel: SkillVM
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .background(
                brush = viewModel.getItemBG(gem.grade),
                shape = RoundedCornerShape(6.dp)
            )
            .clip(RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        GlideImage(
            modifier = Modifier.size(28.dp),
            model = gem.gemIcon,
            contentScale = ContentScale.Crop,
            contentDescription = "보석 아이콘"
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(slotColor, RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Lv.${gem.level}",
                style = normalTextStyle(fontSize = 8.sp, color = Color.White)
            )
        }
    }
}
