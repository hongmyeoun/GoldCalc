package com.hongmyeoun.goldcalc.view.profile.content.skill

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.DEAL
import com.hongmyeoun.goldcalc.model.profile.gem.Gem
import com.hongmyeoun.goldcalc.model.profile.skills.Skills
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.profile.titleBoldWhite12
import com.hongmyeoun.goldcalc.view.common.TextChip
import com.hongmyeoun.goldcalc.viewModel.profile.SkillVM

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Simple(skills: List<Skills>, gemList: List<Gem>?, viewModel: SkillVM) {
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
                    Row(
                        modifier = Modifier
                            .padding(4.dp)
                            .background(
                                color = LightGrayBG,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(4.dp)
                            .weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkillIcon(it, true)
                        Spacer(modifier = Modifier.width(4.dp))

                        Column(
                            horizontalAlignment = Alignment.Start
                        ) {
                            Tripods(it)
                            Spacer(modifier = Modifier.height(4.dp))

                            gemList?.let { gemList ->
                                SkillGems(it, gemList, viewModel)
                            }
                        }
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
private fun SkillGems(
    it: Skills,
    gemList: List<Gem>,
    viewModel: SkillVM
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        it.damageGem?.let { gem ->
            val levelNum = Regex("\\d+").find(gem.level)?.value ?: gem.level
            TextChip(
                text = "Lv.$levelNum",
                customBGColor = Color(0xFFD32F2F), // Red for damage slot
                borderless = true,
                customPadding = Modifier.padding(start = 5.dp, end = 5.dp, top = 2.dp, bottom = 2.dp),
                customRoundedCornerSize = 4.dp
            )
            Spacer(modifier = Modifier.width(4.dp))
        }

        it.hasteGem?.let { gem ->
            val levelNum = Regex("\\d+").find(gem.level)?.value ?: gem.level
            TextChip(
                text = "Lv.$levelNum",
                customBGColor = Color(0xFF1976D2), // Blue for haste slot
                borderless = true,
                customPadding = Modifier.padding(start = 5.dp, end = 5.dp, top = 2.dp, bottom = 2.dp),
                customRoundedCornerSize = 4.dp
            )
            Spacer(modifier = Modifier.width(4.dp))
        }

        if (it.damageGem == null && it.hasteGem == null && it.gem) {
            val equipGemList = gemList.filter { gem -> gem.skill == it.name }
            equipGemList.forEach { gem ->
                val color = if (gem.type == DEAL) Color(0xFFD32F2F) else Color(0xFF1976D2)
                TextChip(
                    text = "Lv.${gem.level}",
                    customBGColor = color,
                    borderless = true,
                    customPadding = Modifier.padding(start = 5.dp, end = 5.dp, top = 2.dp, bottom = 2.dp),
                    customRoundedCornerSize = 4.dp
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
        }
    }
}

@Composable
private fun Tripods(it: Skills) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = it.name,
            style = titleBoldWhite12()
        )
    }
}
