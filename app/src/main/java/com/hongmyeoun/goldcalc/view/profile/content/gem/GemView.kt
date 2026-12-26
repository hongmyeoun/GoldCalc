package com.hongmyeoun.goldcalc.view.profile.content.gem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hongmyeoun.goldcalc.model.constants.viewConst.Profile
import com.hongmyeoun.goldcalc.model.profile.gem.Gem
import com.hongmyeoun.goldcalc.ui.theme.LightGrayTransBG
import com.hongmyeoun.goldcalc.view.common.TextChip
import com.hongmyeoun.goldcalc.view.profile.Title
import com.hongmyeoun.goldcalc.viewModel.profile.GemVM
import com.hongmyeoun.goldcalc.viewModel.profile.ProfileVM

@Composable
fun Gem(
    viewModel: ProfileVM
) {
    val gems by viewModel.gems.collectAsState()

    GemView(gems ?: emptyList())
}

@Composable
fun GemView(
    gemList: List<Gem>,
    viewModel: GemVM = viewModel()
) {
    val isDetail by viewModel.isDetail.collectAsState()

    Column(
        modifier = Modifier
            .background(LightGrayTransBG, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Title(
            title = Profile.GEM,
            onClick = { viewModel.onDetailClicked() }
        )

        val totalBasicAttack = viewModel.totalBasicAttackIncrease(gemList)
        if (totalBasicAttack.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                TextChip(text = "기본 공격력 +$totalBasicAttack")
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        if (isDetail) {
            Detail(gemList = gemList, viewModel = viewModel)
        } else {
            Simple(
                gemList = gemList,
                viewModel = viewModel
            )
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
}
