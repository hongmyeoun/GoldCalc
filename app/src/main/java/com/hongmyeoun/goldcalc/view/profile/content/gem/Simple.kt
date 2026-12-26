package com.hongmyeoun.goldcalc.view.profile.content.gem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.COOLTIME
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts.DEAL
import com.hongmyeoun.goldcalc.model.profile.gem.Gem
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.profile.titleBoldWhite12
import com.hongmyeoun.goldcalc.viewModel.profile.GemVM

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Simple(
    gemList: List<Gem>,
    viewModel: GemVM,
) {
    val (deal, coolTime) = viewModel.countDealGem(gemList)

    Row {
        val (dealItemCount, coolItemCount) = viewModel.calcMaxItemsInEachRow(deal, coolTime)
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "피해 슬롯",
                style = titleBoldWhite12(),
                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
            )
            FlowRow(
                maxItemsInEachRow = dealItemCount
            ) {
                gemList.filter { it.type == DEAL }.forEach {
                    GemSimple(it, viewModel)
                }
            }
        }
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "가속 슬롯",
                style = titleBoldWhite12(),
                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
            )
            FlowRow(
                maxItemsInEachRow = coolItemCount
            ) {
                gemList.filter { it.type == COOLTIME }.forEach {
                    GemSimple(it, viewModel)
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalGlideComposeApi::class)
private fun GemSimple(it: Gem, viewModel: GemVM) {
    Column(
        modifier = Modifier
            .padding(4.dp)
            .background(
                color = LightGrayBG,
                shape = RoundedCornerShape(4.dp)
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlideImage(
            modifier = Modifier
                .size(44.dp)
                .background(
                    brush = viewModel.getItemBG(it.grade),
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                )
                .padding(4.dp),
            model = it.gemIcon,
            contentDescription = "보석",
        )
        Text(text = "${it.level} 레벨", fontSize = 10.sp, color = Color.White)
    }
}
