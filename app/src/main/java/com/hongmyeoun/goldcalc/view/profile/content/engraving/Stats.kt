package com.hongmyeoun.goldcalc.view.profile.content.engraving

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hongmyeoun.goldcalc.model.common.htmlStyledText
import com.hongmyeoun.goldcalc.model.constants.viewConst.EquipmentConsts
import com.hongmyeoun.goldcalc.model.constants.viewConst.Profile
import com.hongmyeoun.goldcalc.model.lostArkApi.SearchedCharacterDetail
import com.hongmyeoun.goldcalc.ui.theme.BlackTransBG
import com.hongmyeoun.goldcalc.ui.theme.ImageBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayTransBG
import com.hongmyeoun.goldcalc.ui.theme.OrangeQual
import com.hongmyeoun.goldcalc.view.common.noRippleClickable
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.profile.StatVM

@Composable
fun Stats(
    modifier: Modifier,
    profile: SearchedCharacterDetail,
    viewModel: StatVM = viewModel()
) {
    val showDefaultDialog by viewModel.showDefaultDialog.collectAsState()
    val showCombatDialog by viewModel.showCombatDialog.collectAsState()

    if (showDefaultDialog) {
        Details(
            profile = profile,
            viewModel = viewModel,
            default = true
        )
    } else if (showCombatDialog) {
        Details(
            profile = profile,
            viewModel = viewModel,
            default = false
        )
    }

    Column(
        modifier = modifier
            .background(LightGrayTransBG, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(BlackTransBG)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "특성 및 성향",
                style = titleTextStyle(fontSize = 13.sp),
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(4.dp))

        // 1. Combat Stats (전투 특성 + 기량) in 2 columns
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .noRippleClickable { viewModel.onCombatClicked() }
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            val combatStats = profile.stats.filter { it.type in EquipmentConsts.COMBAT_STAT_LIST }
            combatStats.chunked(2).forEach { rowStats ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    rowStats.forEach { stat ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stat.type,
                                style = normalTextStyle(color = OrangeQual, fontSize = 12.sp),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stat.value,
                                style = normalTextStyle(fontSize = 12.sp)
                            )
                        }
                    }
                    if (rowStats.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Divider(color = Color.DarkGray, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(4.dp))

        // 2. Basic Stats (기본 특성: 공격력, 최대 생명력)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .noRippleClickable { viewModel.onDefaultClicked() }
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            profile.stats.forEach { stat ->
                if (stat.type in EquipmentConsts.DEFAULT_STAT_LIST) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stat.type,
                            style = normalTextStyle(color = OrangeQual, fontSize = 12.sp),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stat.value,
                            style = normalTextStyle(fontSize = 12.sp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Divider(color = Color.DarkGray, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(4.dp))

        // 3. Other Stats / Tendencies (기타 특성: 지성, 담력, 매력, 친절 - point only) in 2 columns
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            profile.tendencies.chunked(2).forEach { rowTendencies ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    rowTendencies.forEach { tendency ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = tendency.type,
                                style = normalTextStyle(color = OrangeQual, fontSize = 12.sp),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${tendency.point}",
                                style = normalTextStyle(fontSize = 12.sp)
                            )
                        }
                    }
                    if (rowTendencies.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun Details(
    profile: SearchedCharacterDetail,
    viewModel: StatVM,
    default: Boolean
) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val maxColumnHeight = (screenHeight * 0.8f)

    val title = if (default) EquipmentConsts.DEFAULT_STAT else EquipmentConsts.COMBAT_STAT
    val typeList = if (default) EquipmentConsts.DEFAULT_STAT_LIST else EquipmentConsts.COMBAT_STAT_LIST

    Dialog(
        onDismissRequest = { viewModel.onDismissRequest() }
    ) {
        Column(
            modifier = Modifier
                .background(ImageBG, RoundedCornerShape(16.dp))
                .heightIn(max = maxColumnHeight)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                style = titleTextStyle()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))

            profile.stats.forEach { stat ->
                if (stat.type in typeList) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stat.type,
                            style = normalTextStyle(color = OrangeQual, fontSize = 15.sp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))

                    Column(
                        modifier = Modifier
                            .background(LightGrayBG, RoundedCornerShape(4.dp))
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        stat.tooltip.forEach { description ->
                            if (!description.contains(Profile.NO)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Text(
                                        modifier = Modifier.padding(end = 4.dp),
                                        text = Profile.MIDDLE_DOT,
                                        style = normalTextStyle(fontSize = 12.sp)
                                    )

                                    Text(
                                        modifier = Modifier.weight(1f),
                                        text = htmlStyledText(viewModel.removeHTMLTags(description)),
                                        style = normalTextStyle(fontSize = 10.sp),
                                        lineHeight = 14.sp,
                                    )
                                }
                            }
                            if (description != stat.tooltip.last()) {
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}
