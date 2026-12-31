package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.constants.viewConst.Homework
import com.hongmyeoun.goldcalc.ui.theme.GreenQual
import com.hongmyeoun.goldcalc.ui.theme.ImageBG
import com.hongmyeoun.goldcalc.ui.theme.PurpleQual
import com.hongmyeoun.goldcalc.ui.theme.RedQual
import com.hongmyeoun.goldcalc.ui.theme.YellowQual
import com.hongmyeoun.goldcalc.view.common.GoldImage
import com.hongmyeoun.goldcalc.view.common.noRippleClickable

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun BossCard(
    rotaR: Float,
    raidBossImg: Int,
    tradeableTotal: Int,
    boundTotal: Int,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    phaseGoldTextUI: @Composable () -> Unit,
    phaseCheckUI: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(12.dp)
            .graphicsLayer {
                rotationY = rotaR
                cameraDistance = 8 * density
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.Top
        ) {
            GlideImage(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .weight(1f),
                contentScale = ContentScale.Crop,
                model = raidBossImg,
                contentDescription = "보스 아이콘"
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                phaseGoldTextUI()

                TotalGoldText(tradeableTotal = tradeableTotal, boundTotal = boundTotal)
            }
        }

        phaseCheckUI()
    }
}



@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun TotalGoldText(
    tradeableTotal: Int,
    boundTotal: Int,
) {
    Divider(color = Color.White)

    Column(modifier = Modifier.fillMaxWidth()) {
        if (tradeableTotal > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "합 : ")
                Text(
                    modifier = Modifier.weight(0.7f),
                    text = tradeableTotal.formatWithCommas(),
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.width(4.dp))
                GoldImage(
                    gold = tradeableTotal,
                    isBound = false,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        if (boundTotal > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = if (tradeableTotal > 0) "합 (귀속) : " else "합 : ")
                Text(
                    modifier = Modifier.weight(0.7f),
                    text = boundTotal.formatWithCommas(),
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.width(4.dp))
                GoldImage(
                    gold = boundTotal,
                    isBound = true,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        if (tradeableTotal == 0 && boundTotal == 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "합 : ")
                Text(
                    modifier = Modifier.weight(0.7f),
                    text = "0",
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.width(4.dp))
                GoldImage(
                    gold = 0,
                    isBound = false,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun RaidNameText(
    name: String,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = name,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "골드체크", fontSize = 12.sp, color = Color.White)
            Checkbox(
                checked = isGoldCheck,
                onCheckedChange = { onGoldCheckChanged(it) },
                colors = CheckboxDefaults.colors(
                    checkedColor = ImageBG,
                    uncheckedColor = Color.White,
                    checkmarkColor = Color.White
                )
            )
        }
    }

    OutlinedButton(
        onClick = { onCompanionModeClicked() },
        modifier = Modifier.padding(vertical = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = if (isCompanionMode) PurpleQual else GreenQual
        )
    ) {
        Text(text = if (isCompanionMode) "동료모드" else "파티모드")
    }

    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
private fun BaseGoldText(
    phase: String,
    tradeableGold: Int,
    boundGold: Int,
    isGoldCheck: Boolean = true
) {
    val textStyle = if (!isGoldCheck) {
        androidx.compose.ui.text.TextStyle(
            color = Color.Red,
            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
        )
    } else {
        androidx.compose.ui.text.TextStyle(color = Color.White)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (tradeableGold > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "$phase : ", style = textStyle)
                Text(
                    modifier = Modifier.weight(0.7f),
                    text = tradeableGold.formatWithCommas(),
                    textAlign = TextAlign.End,
                    style = textStyle
                )
                Spacer(modifier = Modifier.width(4.dp))
                GoldImage(
                    gold = tradeableGold,
                    isBound = false,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        if (boundGold > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = if (tradeableGold > 0) "$phase (귀속) : " else "$phase : ", style = textStyle)
                Text(
                    modifier = Modifier.weight(0.7f),
                    text = boundGold.formatWithCommas(),
                    textAlign = TextAlign.End,
                    style = textStyle
                )
                Spacer(modifier = Modifier.width(4.dp))
                GoldImage(
                    gold = boundGold,
                    isBound = true,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        if (tradeableGold == 0 && boundGold == 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "$phase : ", style = textStyle)
                Text(
                    modifier = Modifier.weight(0.7f),
                    text = "0",
                    textAlign = TextAlign.End,
                    style = textStyle
                )
                Spacer(modifier = Modifier.width(4.dp))
                GoldImage(
                    gold = 0,
                    isBound = false,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}


//@Composable
//private fun BaseGoldText(
//    phase: String,
//    tradeableGold: Int,
//    boundGold: Int,
//    isGoldCheck: Boolean = true
//) {
//    val textStyle = if (!isGoldCheck) {
//        androidx.compose.ui.text.TextStyle(
//            color = Color.Red,
//            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
//        )
//    } else {
//        androidx.compose.ui.text.TextStyle(color = Color.White)
//    }
//
//    Column(modifier = Modifier.fillMaxWidth()) {
//        if (tradeableGold > 0 || !isGoldCheck) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(text = "$phase : ", style = textStyle)
//                Text(
//                    modifier = Modifier.weight(0.7f),
//                    text = tradeableGold.formatWithCommas(),
//                    textAlign = TextAlign.End,
//                    style = textStyle
//                )
//                Spacer(modifier = Modifier.width(4.dp))
//                GoldImage(
//                    gold = tradeableGold,
//                    isBound = false,
//                    modifier = Modifier.size(16.dp)
//                )
//            }
//        }
//        if (boundGold > 0) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(text = if (tradeableGold > 0) "$phase (귀속) : " else "$phase : ", style = textStyle)
//                Text(
//                    modifier = Modifier.weight(0.7f),
//                    text = boundGold.formatWithCommas(),
//                    textAlign = TextAlign.End,
//                    style = textStyle
//                )
//                Spacer(modifier = Modifier.width(4.dp))
//                GoldImage(
//                    gold = boundGold,
//                    isBound = true,
//                    modifier = Modifier.size(16.dp)
//                )
//            }
//        }
//        if (tradeableGold == 0 && boundGold == 0 && isGoldCheck) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(text = "$phase : ", style = textStyle)
//                Text(
//                    modifier = Modifier.weight(0.7f),
//                    text = "0",
//                    textAlign = TextAlign.End,
//                    style = textStyle
//                )
//                Spacer(modifier = Modifier.width(4.dp))
//                GoldImage(
//                    gold = 0,
//                    isBound = false,
//                    modifier = Modifier.size(16.dp)
//                )
//            }
//        }
//    }
//}

@Composable
fun OneGoldText(
    name: String,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},
    phaseOneTradeable: Int,
    phaseOneBound: Int
) {
    RaidNameText(
        name = name,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        isGoldCheck = isGoldCheck,
        onGoldCheckChanged = onGoldCheckChanged
    )

    BaseGoldText(
        phase = Homework.PHASE_ONE_NUM,
        tradeableGold = phaseOneTradeable,
        boundGold = phaseOneBound,
        isGoldCheck = isGoldCheck
    )
}

@Composable
fun TwoGoldText(
    name: String,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},
    phaseOneTradeable: Int,
    phaseOneBound: Int,
    phaseTwoTradeable: Int,
    phaseTwoBound: Int,
) {
    RaidNameText(
        name = name,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        isGoldCheck = isGoldCheck,
        onGoldCheckChanged = onGoldCheckChanged
    )

    BaseGoldText(
        phase = Homework.PHASE_ONE_NUM,
        tradeableGold = phaseOneTradeable,
        boundGold = phaseOneBound,
        isGoldCheck = isGoldCheck
    )
    BaseGoldText(
        phase = Homework.PHASE_TWO_NUM,
        tradeableGold = phaseTwoTradeable,
        boundGold = phaseTwoBound,
        isGoldCheck = isGoldCheck
    )
}

@Composable
fun ThreeGoldText(
    name: String,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},
    phaseOneTradeable: Int,
    phaseOneBound: Int,
    phaseTwoTradeable: Int,
    phaseTwoBound: Int,
    phaseThreeTradeable: Int,
    phaseThreeBound: Int,
) {
    TwoGoldText(
        name = name,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        isGoldCheck = isGoldCheck,
        onGoldCheckChanged = onGoldCheckChanged,
        phaseOneTradeable = phaseOneTradeable,
        phaseOneBound = phaseOneBound,
        phaseTwoTradeable = phaseTwoTradeable,
        phaseTwoBound = phaseTwoBound
    )
    BaseGoldText(
        phase = Homework.PHASE_THREE_NUM,
        tradeableGold = phaseThreeTradeable,
        boundGold = phaseThreeBound,
        isGoldCheck = isGoldCheck
    )
}

@Composable
fun FourGoldText(
    name: String,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},
    phaseOneTradeable: Int,
    phaseOneBound: Int,
    phaseTwoTradeable: Int,
    phaseTwoBound: Int,
    phaseThreeTradeable: Int,
    phaseThreeBound: Int,
    phaseFourTradeable: Int,
    phaseFourBound: Int,
) {
    ThreeGoldText(
        name = name,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        isGoldCheck = isGoldCheck,
        onGoldCheckChanged = onGoldCheckChanged,
        phaseOneTradeable = phaseOneTradeable,
        phaseOneBound = phaseOneBound,
        phaseTwoTradeable = phaseTwoTradeable,
        phaseTwoBound = phaseTwoBound,
        phaseThreeTradeable = phaseThreeTradeable,
        phaseThreeBound = phaseThreeBound
    )
    BaseGoldText(
        phase = Homework.PHASE_FOUR_NUM,
        tradeableGold = phaseFourTradeable,
        boundGold = phaseFourBound,
        isGoldCheck = isGoldCheck
    )
}

@Composable
fun ClearMoreCheckBox(
    clearCheck: Boolean,
    onClearClicked: (Boolean) -> Unit,
    moreCheck: Boolean,
    onMoreClicked: (Boolean) -> Unit,
    isBoundSeeMore: Boolean = true,
    onBoundSeeMoreToggle: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f).noRippleClickable {  },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = clearCheck,
                onCheckedChange = { onClearClicked(it) },
                colors = CheckboxDefaults.colors(
                    checkedColor = ImageBG,
                    uncheckedColor = Color.White,
                    checkmarkColor = Color.White
                )
            )
            Text(text = Homework.CLEAR)
        }

        Row(
            modifier = Modifier.weight(1f).noRippleClickable {  },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = moreCheck,
                onCheckedChange = { onMoreClicked(it) },
                colors = CheckboxDefaults.colors(
                    checkedColor = ImageBG,
                    uncheckedColor = Color.White,
                    checkmarkColor = Color.White
                )
            )
            Text(
                text = if (isBoundSeeMore) "더보기(귀속)" else Homework.SEE_MORE,
                modifier = Modifier.noRippleClickable { onBoundSeeMoreToggle() },
                color = if (isBoundSeeMore) PurpleQual else Color.White
            )
        }
    }
}

@Composable
fun Level(
    phase: Int,
    difficulty: String,
    clearCheck: Boolean,
    moreCheck: Boolean,
    onLevelClicked: () -> Unit = {},
    oneDifficult: Boolean = false
) {
    val difficultyColor = when (difficulty) {
        Raid.Difficulty.KR_NIGHTMARE -> {
            PurpleQual
        }
        Raid.Difficulty.KR_HARD -> {
            RedQual
        }
        Raid.Difficulty.KR_NORMAL -> {
            GreenQual
        }
        else -> YellowQual
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable {  }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier
                .weight(3f)
                .padding(start = 16.dp),
            text = "$phase 관문",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        OutlinedButton(
            onClick = { if (!oneDifficult) { onLevelClicked() } },
            enabled = clearCheck || moreCheck,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = difficultyColor,
                disabledContentColor = Color.LightGray
            )
        ) {
            Text(text = difficulty)
        }
    }
}