package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.constants.raid.RewardBundle
import com.hongmyeoun.goldcalc.viewModel.homework.RaidRewardVM

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun RaidRewardDialog(
    raidName: String,
    raidBossImg: Int,
    initialCompanionMode: Boolean,
    onDismiss: () -> Unit
) {
    val vm = remember(raidName, initialCompanionMode) { RaidRewardVM(raidName, initialCompanionMode) }
    val uiState = vm.uiState

    var showRateInfo by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 750.dp)
                .background(Color(0xFF1A1D24), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFFFFD54F).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. 헤더
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlideImage(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop,
                        model = raidBossImg,
                        contentDescription = raidName
                    )
                    Column {
                        Text(
                            text = raidName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "클리어 및 더보기 보상 정보",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "닫기",
                        tint = Color.White
                    )
                }
            }

            Divider(color = Color.White.copy(alpha = 0.12f))

            // 2. 모드 및 난이도 선택 탭
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF252A34))
                        .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TabButton(
                        text = "파티",
                        selected = !vm.isCompanionMode,
                        onClick = { vm.selectMode(false) }
                    )
                    TabButton(
                        text = "동료",
                        selected = vm.isCompanionMode,
                        onClick = { vm.selectMode(true) }
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF252A34))
                        .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    uiState.availableDifficulties.forEach { diff ->
                        val label = when (diff) {
                            Raid.Difficulty.KR_NORMAL -> "노말"
                            Raid.Difficulty.KR_HARD -> "하드"
                            Raid.Difficulty.KR_MASTER -> "마스터"
                            Raid.Difficulty.KR_NIGHTMARE -> "나이트메어"
                            else -> diff
                        }
                        TabButton(
                            text = label,
                            selected = uiState.selectedDifficulty == diff,
                            onClick = { vm.selectDifficulty(diff) }
                        )
                    }
                }
            }

            // 3. 최소 전투력 및 확률 안내 바
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF252A34))
                    .clickable { showRateInfo = !showRateInfo }
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "최소 전투력: ${uiState.minCombatPower.formatWithCommas()}",
                        fontSize = 12.sp,
                        color = Color(0xFFFFD54F),
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (showRateInfo) "확률 정보 닫기" else "코어/장비 확률 보기",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                }

                if (showRateInfo) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = "· 코어: ${uiState.coreRateText}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                    Text(text = "· 장비/장신구: ${uiState.gearRateText}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                }
            }

            // 4. 관문별 보상 리스트 (LazyColumn)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.phases) { phaseDetail ->
                    PhaseRewardCard(
                        phase = phaseDetail.phase,
                        tradeableGold = phaseDetail.clearTradeableGold,
                        boundGold = phaseDetail.clearBoundGold,
                        seeMoreCost = phaseDetail.seeMoreCost,
                        clearReward = phaseDetail.clearReward,
                        seeMoreReward = phaseDetail.seeMoreReward,
                        specialDrops = phaseDetail.specialDrops
                    )
                }
            }

            // 5. 하단 총합 요약 카드
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF252A34),
                border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "전 관문 보상 총합 요약",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD54F)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val sum = uiState.summary
                        val goldStr = if (sum.totalClearTradeableGold > 0 && sum.totalClearBoundGold > 0) {
                            "총 클리어 골드: ${sum.totalClearTradeableGold.formatWithCommas()}G + 귀속 ${sum.totalClearBoundGold.formatWithCommas()}G"
                        } else if (sum.totalClearTradeableGold > 0) {
                            "총 클리어 골드: ${sum.totalClearTradeableGold.formatWithCommas()}G"
                        } else {
                            "총 클리어 골드: 귀속 ${sum.totalClearBoundGold.formatWithCommas()}G"
                        }
                        Text(text = goldStr, fontSize = 11.sp, color = Color.White)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "총 더보기 비용: ${uiState.summary.totalSeeMoreCost.formatWithCommas()}G", fontSize = 11.sp, color = Color.LightGray)
                    }
                    Divider(color = Color.White.copy(alpha = 0.08f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "파괴석: 클리어 ${uiState.summary.totalClearDestruction} / 더보기 ${uiState.summary.totalSeeMoreDestruction}", fontSize = 11.sp, color = Color.White)
                        Text(text = "수호석: 클리어 ${uiState.summary.totalClearGuardian} / 더보기 ${uiState.summary.totalSeeMoreGuardian}", fontSize = 11.sp, color = Color.White)
                    }
                    if (uiState.summary.totalMedal > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "클리어 메달: ${uiState.summary.totalMedal.formatWithCommas()}", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(6.dp),
        color = if (selected) Color(0xFFFFD54F) else Color.Transparent
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 12.sp,
                color = if (selected) Color.Black else Color.LightGray,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun PhaseRewardCard(
    phase: Int,
    tradeableGold: Int,
    boundGold: Int,
    seeMoreCost: Int,
    clearReward: RewardBundle,
    seeMoreReward: RewardBundle,
    specialDrops: List<String>
) {
    val goldText = if (tradeableGold > 0 && boundGold > 0) {
        "${tradeableGold.formatWithCommas()}G + 귀속 ${boundGold.formatWithCommas()}G"
    } else if (tradeableGold > 0) {
        "${tradeableGold.formatWithCommas()}G"
    } else if (boundGold > 0) {
        "귀속 ${boundGold.formatWithCommas()}G"
    } else {
        "0G"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF252A34),
        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$phase 관문",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "클리어: $goldText",
                        fontSize = 12.sp,
                        color = Color(0xFFFFD54F),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "더보기: -${seeMoreCost.formatWithCommas()}G",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                }
            }

            Divider(color = Color.White.copy(alpha = 0.08f))

            RewardRow(label = "[클리어 보상]", bundle = clearReward)
            RewardRow(label = "[더보기 보상]", bundle = seeMoreReward)

            if (specialDrops.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "• 특별 드랍:", fontSize = 11.sp, color = Color(0xFF64B5F6), fontWeight = FontWeight.SemiBold)
                    Text(text = specialDrops.joinToString(", "), fontSize = 11.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun RewardRow(
    label: String,
    bundle: RewardBundle
) {
    val items = mutableListOf<String>()
    if (bundle.destructionStone > 0) items.add("파괴석 ${bundle.destructionStone}")
    if (bundle.guardianStone > 0) items.add("수호석 ${bundle.guardianStone}")
    if (bundle.coreCount > 0) items.add("${bundle.coreLabel} ${bundle.coreCount}")
    if (bundle.gearCount > 0) items.add("${bundle.gearLabel} ${bundle.gearCount}")
    if (bundle.clearMedal > 0) items.add("메달 ${bundle.clearMedal}")
    if (bundle.extraItems.isNotEmpty()) items.addAll(bundle.extraItems)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = if (label.contains("클리어")) Color(0xFFFFD54F) else Color.LightGray,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = items.joinToString(" · "),
            fontSize = 11.sp,
            color = Color.White
        )
    }
}
