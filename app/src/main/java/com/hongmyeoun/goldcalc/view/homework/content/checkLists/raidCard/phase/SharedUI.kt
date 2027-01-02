package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.constants.raid.RaidClearRewardData
import com.hongmyeoun.goldcalc.model.constants.viewConst.Homework
import com.hongmyeoun.goldcalc.ui.theme.GreenQual
import com.hongmyeoun.goldcalc.ui.theme.ImageBG
import com.hongmyeoun.goldcalc.ui.theme.PurpleQual
import com.hongmyeoun.goldcalc.ui.theme.RedQual
import com.hongmyeoun.goldcalc.ui.theme.YellowQual
import com.hongmyeoun.goldcalc.view.common.GoldImage
import com.hongmyeoun.goldcalc.view.common.noRippleClickable

// SharedUI.kt의 BossCard 부분 교체
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun BossCard(
    rotaR: Float,
    raidName: String = "",
    raidBossImg: Int,
    tradeableTotal: Int,
    boundTotal: Int,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    phaseGoldTextUI: @Composable (onInfoClicked: () -> Unit) -> Unit,
    phaseCheckUI: @Composable () -> Unit,
) {
    var showRewardDialog by remember { mutableStateOf(false) }
    val hasRewardInfo = RaidClearRewardData.data.containsKey(raidName)

    Column(
        modifier = Modifier
            .padding(10.dp)
            .graphicsLayer {
                rotationY = rotaR
                cameraDistance = 8 * density
            },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // 상단: 좌측 반전 이미지 + 중앙 타이틀/모드 + 우측 상단 합계
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlideImage(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .width(74.dp)
                    .height(84.dp),
                contentScale = ContentScale.Crop,
                model = raidBossImg,
                contentDescription = "보스 아이콘"
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 중앙: 레이드명 + [파티모드] [골드]
                Box(modifier = Modifier.weight(1f)) {
                    phaseGoldTextUI {
                        if (hasRewardInfo) showRewardDialog = true
                    }
                }

                // 우측 상단: 합 / 귀속 2줄 정렬
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (tradeableTotal > 0 || boundTotal == 0) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(text = "유통:", fontSize = 11.sp, color = Color.LightGray)
                            GoldImage(gold = tradeableTotal, isBound = false, modifier = Modifier.size(13.dp))
                            Text(
                                text = tradeableTotal.formatWithCommas(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD54F),
                                maxLines = 1
                            )
                        }
                    }
                    if (boundTotal > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(text = "귀속:", fontSize = 11.sp, color = Color.LightGray)
                            GoldImage(gold = boundTotal, isBound = true, modifier = Modifier.size(13.dp))
                            Text(
                                text = boundTotal.formatWithCommas(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD1C4E9),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Divider(color = Color.White.copy(alpha = 0.12f))

        // 하단: 관문별 가로 1줄 영역
        phaseCheckUI()
    }

    if (showRewardDialog && hasRewardInfo) {
        RaidRewardDialog(
            raidName = raidName,
            raidBossImg = raidBossImg,
            initialCompanionMode = isCompanionMode,
            onDismiss = { showRewardDialog = false }
        )
    }
}


@Composable
private fun CompactTotalGoldRow(
    tradeableTotal: Int,
    boundTotal: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (tradeableTotal > 0 || boundTotal == 0) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(text = "합:", fontSize = 12.sp, color = Color.LightGray)
                GoldImage(gold = tradeableTotal, isBound = false, modifier = Modifier.size(14.dp))
                Text(
                    text = tradeableTotal.formatWithCommas(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFD54F)
                )
            }
        }
        if (boundTotal > 0) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(text = "귀속:", fontSize = 12.sp, color = Color.LightGray)
                GoldImage(gold = boundTotal, isBound = true, modifier = Modifier.size(14.dp))
                Text(
                    text = boundTotal.formatWithCommas(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD1C4E9)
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
    onGoldCheckChanged: (Boolean) -> Unit = {},
    onInfoClicked: () -> Unit = {}
) {
    val hasRewardInfo = RaidClearRewardData.data.containsKey(name)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
            if (hasRewardInfo) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "레이드 클리어 보상 정보",
                    tint = Color.White,
                    modifier = Modifier
                        .size(17.dp)
                        .noRippleClickable { onInfoClicked() }
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { onCompanionModeClicked() },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.height(28.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (isCompanionMode) PurpleQual else GreenQual
                )
            ) {
                Text(
                    text = if (isCompanionMode) "동료모드" else "파티모드",
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }

            val activeGoldColor = Color(0xFFFFD54F)
            OutlinedButton(
                onClick = { onGoldCheckChanged(!isGoldCheck) },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.height(28.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isGoldCheck) activeGoldColor else Color.Gray
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isGoldCheck) activeGoldColor.copy(alpha = 0.15f) else Color.Transparent,
                    contentColor = if (isGoldCheck) activeGoldColor else Color.Gray
                )
            ) {
                Icon(
                    imageVector = if (isGoldCheck) Icons.Default.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = "골드 수령 여부",
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "골드",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CompactPhaseRow(
    phase: Int,
    difficulty: String,
    tradeableGold: Int,
    boundGold: Int,
    isGoldCheck: Boolean,
    clearCheck: Boolean,
    moreCheck: Boolean,
    isBoundSeeMore: Boolean = true,
    onLevelClicked: () -> Unit,
    onClearClicked: (Boolean) -> Unit,
    onMoreClicked: (Boolean) -> Unit,
    onBoundSeeMoreToggle: () -> Unit = {},
    oneDifficult: Boolean = false
) {
    val difficultyColor = when (difficulty) {
        Raid.Difficulty.KR_NIGHTMARE -> PurpleQual
        Raid.Difficulty.KR_HARD -> RedQual
        Raid.Difficulty.KR_NORMAL -> GreenQual
        else -> YellowQual
    }
    val goldColor = if (!isGoldCheck) Color.Red else Color.White
    val goldDecoration = if (!isGoldCheck) TextDecoration.LineThrough else TextDecoration.None
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // 좌측: 관문 + 난이도 버튼 + 관문 골드
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${phase}관",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            OutlinedButton(
                onClick = { if (!oneDifficult) onLevelClicked() },
                enabled = clearCheck || moreCheck,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.height(26.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = difficultyColor,
                    disabledContentColor = Color.LightGray
                )
            ) {
                Text(text = difficulty, fontSize = 11.sp, maxLines = 1)
            }

            // CompactPhaseRow 내부 관문 골드 표기 부분 교체
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (tradeableGold > 0) {
                    GoldImage(gold = tradeableGold, isBound = false, modifier = Modifier.size(13.dp))
                    Text(
                        text = tradeableGold.formatWithCommas(),
                        fontSize = 11.sp,
                        color = goldColor,
                        textDecoration = goldDecoration,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                if (tradeableGold > 0 && boundGold > 0) {
                    Text(
                        text = "+",
                        fontSize = 10.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(horizontal = 1.dp)
                    )
                }
                if (boundGold > 0) {
                    GoldImage(gold = boundGold, isBound = true, modifier = Modifier.size(13.dp))
                    Text(
                        text = boundGold.formatWithCommas(),
                        fontSize = 11.sp,
                        color = if (!isGoldCheck) goldColor else Color(0xFFD1C4E9),
                        textDecoration = goldDecoration,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                if (tradeableGold == 0 && boundGold == 0) {
                    GoldImage(gold = 0, isBound = false, modifier = Modifier.size(13.dp))
                    Text(text = "0", fontSize = 11.sp, color = goldColor, textDecoration = goldDecoration)
                }
            }

            // 관문 골드 표기 (시안처럼 아이콘 1개 + 유통 + 귀속 간결 표기)
//            Row(
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.spacedBy(3.dp)
//            ) {
//                if (tradeableGold > 0) {
//                    GoldImage(gold = tradeableGold, isBound = false, modifier = Modifier.size(13.dp))
//                    Text(
//                        text = tradeableGold.formatWithCommas(),
//                        fontSize = 11.sp,
//                        color = goldColor,
//                        textDecoration = goldDecoration,
//                        maxLines = 1
//                    )
//                }
//                if (tradeableGold > 0 && boundGold > 0) {
//                    Text(
//                        text = "+ ${boundGold.formatWithCommas()}",
//                        fontSize = 11.sp,
//                        color = if (!isGoldCheck) goldColor else Color(0xFFD1C4E9),
//                        textDecoration = goldDecoration,
//                        maxLines = 1
//                    )
//                } else if (boundGold > 0) {
//                    GoldImage(gold = boundGold, isBound = true, modifier = Modifier.size(13.dp))
//                    Text(
//                        text = boundGold.formatWithCommas(),
//                        fontSize = 11.sp,
//                        color = if (!isGoldCheck) goldColor else Color(0xFFD1C4E9),
//                        textDecoration = goldDecoration,
//                        maxLines = 1
//                    )
//                } else if (tradeableGold == 0 && boundGold == 0) {
//                    GoldImage(gold = 0, isBound = false, modifier = Modifier.size(13.dp))
//                    Text(text = "0", fontSize = 11.sp, color = goldColor, textDecoration = goldDecoration)
//                }
//            }
//// 관문 골드 표기
//            Row(
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.spacedBy(2.dp)
//            ) {
//                if (tradeableGold > 0) {
//                    GoldImage(gold = tradeableGold, isBound = false, modifier = Modifier.size(13.dp))
//                    Text(
//                        text = tradeableGold.formatWithCommas(),
//                        fontSize = 11.sp,
//                        color = goldColor,
//                        textDecoration = goldDecoration,
//                        maxLines = 1
//                    )
//                }
//                if (tradeableGold > 0 && boundGold > 0) {
//                    Text(text = "+", fontSize = 10.sp, color = Color.LightGray)
//                }
//                if (boundGold > 0) {
//                    GoldImage(gold = boundGold, isBound = true, modifier = Modifier.size(13.dp))
//                    Text(
//                        text = boundGold.formatWithCommas(),
//                        fontSize = 11.sp,
//                        color = goldColor,
//                        textDecoration = goldDecoration,
//                        maxLines = 1
//                    )
//                }
//                if (tradeableGold == 0 && boundGold == 0) {
//                    GoldImage(gold = 0, isBound = false, modifier = Modifier.size(13.dp))
//                    Text(text = "0", fontSize = 11.sp, color = goldColor, textDecoration = goldDecoration)
//                }
//            }
        }
// 우측: 클리어 / 더보기 체크박스
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    modifier = Modifier.size(28.dp),
                    checked = clearCheck,
                    onCheckedChange = { onClearClicked(it) },
                    colors = CheckboxDefaults.colors(
                        checkedColor = ImageBG,
                        uncheckedColor = Color.White,
                        checkmarkColor = Color.White
                    )
                )
                Text(text = Homework.CLEAR, fontSize = 11.sp, color = Color.White, maxLines = 1)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    modifier = Modifier.size(28.dp),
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
                    fontSize = 11.sp,
                    maxLines = 1,
                    modifier = Modifier.noRippleClickable { onBoundSeeMoreToggle() },
                    color = if (isBoundSeeMore) PurpleQual else Color.White
                )
            }
        }
    }
}
@Composable
fun OneGoldText(
    name: String,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},
    onInfoClicked: () -> Unit = {},
    phaseOneTradeable: Int = 0,
    phaseOneBound: Int = 0
) {
    RaidNameText(
        name = name,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        isGoldCheck = isGoldCheck,
        onGoldCheckChanged = onGoldCheckChanged,
        onInfoClicked = onInfoClicked
    )
}
@Composable
fun TwoGoldText(
    name: String,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},
    onInfoClicked: () -> Unit = {},
    phaseOneTradeable: Int = 0,
    phaseOneBound: Int = 0,
    phaseTwoTradeable: Int = 0,
    phaseTwoBound: Int = 0,
) {
    RaidNameText(
        name = name,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        isGoldCheck = isGoldCheck,
        onGoldCheckChanged = onGoldCheckChanged,
        onInfoClicked = onInfoClicked
    )
}
@Composable
fun ThreeGoldText(
    name: String,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},
    onInfoClicked: () -> Unit = {},
    phaseOneTradeable: Int = 0,
    phaseOneBound: Int = 0,
    phaseTwoTradeable: Int = 0,
    phaseTwoBound: Int = 0,
    phaseThreeTradeable: Int = 0,
    phaseThreeBound: Int = 0,
) {
    RaidNameText(
        name = name,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        isGoldCheck = isGoldCheck,
        onGoldCheckChanged = onGoldCheckChanged,
        onInfoClicked = onInfoClicked
    )
}
@Composable
fun FourGoldText(
    name: String,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},
    onInfoClicked: () -> Unit = {},
    phaseOneTradeable: Int = 0,
    phaseOneBound: Int = 0,
    phaseTwoTradeable: Int = 0,
    phaseTwoBound: Int = 0,
    phaseThreeTradeable: Int = 0,
    phaseThreeBound: Int = 0,
    phaseFourTradeable: Int = 0,
    phaseFourBound: Int = 0,
) {
    RaidNameText(
        name = name,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        isGoldCheck = isGoldCheck,
        onGoldCheckChanged = onGoldCheckChanged,
        onInfoClicked = onInfoClicked
    )
}