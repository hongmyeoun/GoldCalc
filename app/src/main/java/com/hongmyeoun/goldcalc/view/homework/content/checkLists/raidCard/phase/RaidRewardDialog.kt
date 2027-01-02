package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
    val vm = remember(raidName) { RaidRewardVM(raidName = raidName, initialCompanionMode = true) }
    val uiState = vm.uiState

    var showRateInfo by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 780.dp)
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

            // 2. 모드 (좌측 동료, 우측 파티) 및 난이도 선택 탭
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
                        text = "동료",
                        selected = vm.isCompanionMode,
                        onClick = { vm.selectMode(true) }
                    )
                    TabButton(
                        text = "파티",
                        selected = !vm.isCompanionMode,
                        onClick = { vm.selectMode(false) }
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
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "· 코어 드랍 확률:", fontSize = 11.sp, color = Color.LightGray, fontWeight = FontWeight.SemiBold)
                    RateBadgeView(rateText = uiState.coreRateText)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = "· 장비/장신구 드랍 확률:", fontSize = 11.sp, color = Color.LightGray, fontWeight = FontWeight.SemiBold)
                    RateBadgeView(rateText = uiState.gearRateText)
                }
            }

            // 4. 관문별 보상 리스트 및 총 합계
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.phases) { phaseDetail ->
                    PhaseRewardCard(
                        vm = vm,
                        phase = phaseDetail.phase,
                        tradeableGold = phaseDetail.clearTradeableGold,
                        boundGold = phaseDetail.clearBoundGold,
                        seeMoreCost = phaseDetail.seeMoreCost,
                        clearReward = phaseDetail.clearReward,
                        seeMoreReward = phaseDetail.seeMoreReward,
                        specialDrops = phaseDetail.specialDrops
                    )
                }

                // 5. 총 합계 카드
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF252A34),
                        border = BorderStroke(1.5.dp, Color(0xFF81C784).copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "총 합계",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF81C784)
                            )
                            Divider(color = Color.White.copy(alpha = 0.08f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                val sum = uiState.summary
// 좌측 컬럼: [기본 클리어 총합]
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "[기본 클리어 총합]",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFD54F)
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(58.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFFFD54F).copy(alpha = 0.15f),
                                        border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.5f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text(text = "총 클리어 골드", fontSize = 10.sp, color = Color.LightGray)
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                if (sum.totalClearTradeableGold > 0) {
                                                    Text(text = "유통 ${sum.totalClearTradeableGold.formatWithCommas()}G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F), maxLines = 1)
                                                }
                                                if (sum.totalClearBoundGold > 0) {
                                                    Text(text = "귀속 ${sum.totalClearBoundGold.formatWithCommas()}G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD1C4E9), maxLines = 1)
                                                }
                                                if (sum.totalClearTradeableGold == 0 && sum.totalClearBoundGold == 0) {
                                                    Text(text = "0G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F), maxLines = 1)
                                                }
                                            }
                                        }
                                    }
                                    SummaryRow(vm = vm, name = "파괴석", count = "${sum.totalClearDestruction.formatWithCommas()}개")
                                    SummaryRow(vm = vm, name = "수호석", count = "${sum.totalClearGuardian.formatWithCommas()}개")
                                    if (sum.clearCores.isNotEmpty()) {
                                        sum.clearCores.forEach { (label, count) ->
                                            SummaryRow(vm = vm, name = label, count = "${count.formatWithCommas()}개")
                                        }
                                    }
                                    if (sum.clearGears.isNotEmpty()) {
                                        sum.clearGears.forEach { (label, count) ->
                                            SummaryRow(vm = vm, name = label, count = "${count.formatWithCommas()}개")
                                        }
                                    }
                                    if (sum.clearExtraItems.isNotEmpty()) {
                                        sum.clearExtraItems.forEach { (item, count) ->
                                            SummaryRow(vm = vm, name = item, count = "${count}개")
                                        }
                                    }
                                    if (sum.totalMedal > 0) {
                                        SummaryRow(vm = vm, name = "클리어 메달", count = "${sum.totalMedal.formatWithCommas()}개")
                                    }
                                }
// 가운데 세로 구분선
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(Color.White.copy(alpha = 0.1f))
                                )
// 우측 컬럼: [더보기 포함 총합]
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "[더보기 포함 총합]",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF64B5F6)
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(58.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFFF6B6B).copy(alpha = 0.15f),
                                        border = BorderStroke(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.4f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text(text = "순수 획득 골드 (더보기 -${sum.totalSeeMoreCost.formatWithCommas()}G)", fontSize = 9.sp, color = Color.LightGray, maxLines = 1)
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                if (sum.netTradeableGold > 0) {
                                                    Text(text = "유통 ${sum.netTradeableGold.formatWithCommas()}G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F), maxLines = 1)
                                                }
                                                if (sum.netBoundGold > 0) {
                                                    Text(text = "귀속 ${sum.netBoundGold.formatWithCommas()}G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD1C4E9), maxLines = 1)
                                                }
                                                if (sum.netTradeableGold == 0 && sum.netBoundGold == 0) {
                                                    Text(text = "0G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F), maxLines = 1)
                                                }
                                            }
                                        }
                                    }
                                    SummaryRow(vm = vm, name = "파괴석", count = "총 ${(sum.totalClearDestruction + sum.totalSeeMoreDestruction).formatWithCommas()}개")
                                    SummaryRow(vm = vm, name = "수호석", count = "총 ${(sum.totalClearGuardian + sum.totalSeeMoreGuardian).formatWithCommas()}개")
                                    if (sum.clearCores.isNotEmpty() || sum.seeMoreCores.isNotEmpty()) {
                                        val allCoreKeys = (sum.clearCores.keys + sum.seeMoreCores.keys).distinct()
                                        allCoreKeys.forEach { label ->
                                            val c = sum.clearCores[label] ?: 0
                                            val s = sum.seeMoreCores[label] ?: 0
                                            SummaryRow(vm = vm, name = label, count = "총 ${c + s}개")
                                        }
                                    }
                                    if (sum.clearGears.isNotEmpty() || sum.seeMoreGears.isNotEmpty()) {
                                        val allGearKeys = (sum.clearGears.keys + sum.seeMoreGears.keys).distinct()
                                        allGearKeys.forEach { label ->
                                            val c = sum.clearGears[label] ?: 0
                                            val s = sum.seeMoreGears[label] ?: 0
                                            SummaryRow(vm = vm, name = label, count = "총 ${c + s}개")
                                        }
                                    }
                                    if (sum.clearExtraItems.isNotEmpty() || sum.seeMoreExtraItems.isNotEmpty()) {
                                        val allExtraKeys = (sum.clearExtraItems.keys + sum.seeMoreExtraItems.keys).distinct()
                                        allExtraKeys.forEach { extraKey ->
                                            val c = sum.clearExtraItems[extraKey] ?: 0
                                            val s = sum.seeMoreExtraItems[extraKey] ?: 0
                                            SummaryRow(vm = vm, name = extraKey, count = "총 ${c + s}개")
                                        }
                                    }
                                    if (sum.totalMedal > 0) {
                                        SummaryRow(vm = vm, name = "클리어 메달", count = "${sum.totalMedal.formatWithCommas()}개")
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
@Composable
private fun SummaryRow(
    vm: RaidRewardVM,
    name: String,
    count: String
) {
    val coloredName = vm.getColoredRewardName(name)
    val iconUrls = vm.getRewardIconUrls(name)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            RewardIcon(iconUrls = iconUrls, contentDescription = name)
            Text(text = coloredName, fontSize = 11.sp, maxLines = 1)
        }
        Text(text = count, fontSize = 11.sp, color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun RewardIcon(
    iconUrls: List<String>,
    contentDescription: String
) {
    when {
        iconUrls.size >= 2 -> {
            val topLeftTriangle = remember {
                GenericShape { size, _ ->
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(0f, size.height)
                    close()
                }
            }
            val bottomRightTriangle = remember {
                GenericShape { size, _ ->
                    moveTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
            }
            Box(
                modifier = Modifier
                    .size(15.dp)
                    .clip(RoundedCornerShape(3.dp))
            ) {
                GlideImage(
                    model = iconUrls[0],
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(topLeftTriangle),
                    contentScale = ContentScale.Crop
                )
                GlideImage(
                    model = iconUrls[1],
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(bottomRightTriangle),
                    contentScale = ContentScale.Crop
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = Color(0xFF1A1D24),
                        start = Offset(size.width, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
        }
        iconUrls.size == 1 -> {
            GlideImage(
                model = iconUrls[0],
                contentDescription = contentDescription,
                modifier = Modifier
                    .size(15.dp)
                    .clip(RoundedCornerShape(3.dp)),
                contentScale = ContentScale.Fit
            )
        }
        else -> {
            Text(text = "·", fontSize = 11.sp, color = Color.LightGray)
        }
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RateBadgeView(rateText: String) {
    val parts = rateText.split(",").map { it.trim() }
    val badges = mutableListOf<String>()
    val pityList = mutableListOf<String>()
    parts.forEach { part ->
        if (part.startsWith("(") && (part.contains("확정") || part.contains("연속"))) {
            pityList.add(part)
        } else if (part.contains("(") && (part.contains("확정") || part.contains("연속"))) {
            val idx = part.indexOf("(")
            badges.add(part.substring(0, idx).trim())
            pityList.add(part.substring(idx).trim())
        } else {
            badges.add(part)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            badges.forEach { badgeStr ->
                val color = when {
                    badgeStr.contains("희귀") -> Color(0xFF4FC3F7)
                    badgeStr.contains("영웅") -> Color(0xFFBA68C8)
                    badgeStr.contains("전설") -> Color(0xFFFFB74D)
                    badgeStr.contains("유물") -> Color(0xFFFF7043)
                    badgeStr.contains("고대") -> Color(0xFFE6CE9C)
                    else -> Color.Gray
                }
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = color.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = badgeStr,
                        fontSize = 10.sp,
                        color = color,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        if (pityList.isNotEmpty()) {
            Text(
                text = pityList.joinToString(", "),
                fontSize = 10.sp,
                color = Color.LightGray
            )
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
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhaseRewardCard(
    vm: RaidRewardVM,
    phase: Int,
    tradeableGold: Int,
    boundGold: Int,
    seeMoreCost: Int,
    clearReward: RewardBundle,
    seeMoreReward: RewardBundle,
    specialDrops: List<String>
) {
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
            Text(
                text = "$phase 관문",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Divider(color = Color.White.copy(alpha = 0.12f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
// 1. 좌측 컬럼: [클리어 보상]
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "[클리어 보상]",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD54F)
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFFFD54F).copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "클리어 골드",
                                fontSize = 10.sp,
                                color = Color.LightGray
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (tradeableGold > 0) {
                                    Text(
                                        text = "유통 ${tradeableGold.formatWithCommas()}G",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFD54F),
                                        maxLines = 1
                                    )
                                }
                                if (boundGold > 0) {
                                    Text(
                                        text = "귀속 ${boundGold.formatWithCommas()}G",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD1C4E9),
                                        maxLines = 1
                                    )
                                }
                                if (tradeableGold == 0 && boundGold == 0) {
                                    Text(
                                        text = "0G",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFD54F),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    RewardVerticalList(vm = vm, bundle = clearReward, isClear = true)
                }
// 가운데 세로 구분선
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Color.White.copy(alpha = 0.1f))
                )
// 2. 우측 컬럼: [더보기 보상]
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "[더보기 보상]",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.LightGray
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFFF6B6B).copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "더보기 비용",
                                fontSize = 10.sp,
                                color = Color.LightGray
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "-${seeMoreCost.formatWithCommas()}G",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFF8A80),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    RewardVerticalList(vm = vm, bundle = seeMoreReward, isClear = false)
                }
            }
// 특별 드랍
            if (specialDrops.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Divider(color = Color.White.copy(alpha = 0.08f))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "특별 드랍",
                        fontSize = 11.sp,
                        color = Color(0xFF64B5F6),
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        specialDrops.forEach { drop ->
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF64B5F6).copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, Color(0xFF64B5F6).copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = drop,
                                    fontSize = 10.sp,
                                    color = Color(0xFF64B5F6),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun RewardVerticalList(
    vm: RaidRewardVM,
    bundle: RewardBundle,
    isClear: Boolean
) {
    val items = mutableListOf<Pair<String, String>>()
    if (bundle.destructionStone > 0) items.add(Pair("파괴석", "${bundle.destructionStone}개"))
    if (bundle.guardianStone > 0) items.add(Pair("수호석", "${bundle.guardianStone}개"))
    if (bundle.coreCount > 0) items.add(Pair(bundle.coreLabel, "${bundle.coreCount}개"))
    if (bundle.gearCount > 0) items.add(Pair(bundle.gearLabel, "${bundle.gearCount}개"))
    bundle.extraItems.forEach { extra ->
        val tokens = extra.trim().split(" ")
        if (tokens.size >= 2) {
            val count = tokens.last()
            val name = tokens.dropLast(1).joinToString(" ")
            items.add(Pair(name, count))
        } else {
            items.add(Pair(extra, ""))
        }
    }
    if (isClear && bundle.clearMedal > 0) items.add(Pair("클리어 메달", "${bundle.clearMedal}개"))
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        items.forEach { (name, count) ->
            val coloredName = vm.getColoredRewardName(name)
            val iconUrls = vm.getRewardIconUrls(name)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    RewardIcon(iconUrls = iconUrls, contentDescription = name)
                    Text(
                        text = coloredName,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
                Text(
                    text = count,
                    fontSize = 11.sp,
                    color = Color(0xFFFFD54F),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

//package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase
//
//import androidx.compose.foundation.BorderStroke
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Close
//import androidx.compose.material.icons.filled.Info
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.text.buildAnnotatedString
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.compose.ui.window.Dialog
//import androidx.compose.ui.window.DialogProperties
//import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
//import com.bumptech.glide.integration.compose.GlideImage
//import com.hongmyeoun.goldcalc.model.common.formatWithCommas
//import com.hongmyeoun.goldcalc.model.constants.raid.Raid
//import com.hongmyeoun.goldcalc.model.constants.raid.RewardBundle
//import com.hongmyeoun.goldcalc.viewModel.homework.RaidRewardVM
//
//@OptIn(ExperimentalGlideComposeApi::class)
//@Composable
//fun RaidRewardDialog(
//    raidName: String,
//    raidBossImg: Int,
//    initialCompanionMode: Boolean,
//    onDismiss: () -> Unit
//) {
//    // 팝업 진입 시 항상 동료 모드(true)로 시작
//    val vm = remember(raidName) { RaidRewardVM(raidName = raidName, initialCompanionMode = true) }
//    val uiState = vm.uiState
//
//    var showRateInfo by remember { mutableStateOf(false) }
//
//    Dialog(
//        onDismissRequest = onDismiss,
//        properties = DialogProperties(usePlatformDefaultWidth = false)
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth(0.94f)
//                .heightIn(max = 780.dp)
//                .background(Color(0xFF1A1D24), RoundedCornerShape(16.dp))
//                .border(1.dp, Color(0xFFFFD54F).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            // 1. 헤더
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Row(
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.spacedBy(10.dp)
//                ) {
//                    GlideImage(
//                        modifier = Modifier
//                            .size(42.dp)
//                            .clip(RoundedCornerShape(8.dp)),
//                        contentScale = ContentScale.Crop,
//                        model = raidBossImg,
//                        contentDescription = raidName
//                    )
//                    Column {
//                        Text(
//                            text = raidName,
//                            fontSize = 17.sp,
//                            fontWeight = FontWeight.Bold,
//                            color = Color.White
//                        )
//                        Text(
//                            text = "클리어 및 더보기 보상 정보",
//                            fontSize = 11.sp,
//                            color = Color.LightGray
//                        )
//                    }
//                }
//
//                IconButton(
//                    onClick = onDismiss,
//                    modifier = Modifier.size(32.dp)
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.Close,
//                        contentDescription = "닫기",
//                        tint = Color.White
//                    )
//                }
//            }
//
//            Divider(color = Color.White.copy(alpha = 0.12f))
//
//            // 2. 모드 (좌측 동료, 우측 파티) 및 난이도 선택 탭
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                Row(
//                    modifier = Modifier
//                        .clip(RoundedCornerShape(8.dp))
//                        .background(Color(0xFF252A34))
//                        .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
//                        .padding(4.dp),
//                    horizontalArrangement = Arrangement.spacedBy(4.dp)
//                ) {
//                    TabButton(
//                        text = "동료",
//                        selected = vm.isCompanionMode,
//                        onClick = { vm.selectMode(true) }
//                    )
//                    TabButton(
//                        text = "파티",
//                        selected = !vm.isCompanionMode,
//                        onClick = { vm.selectMode(false) }
//                    )
//                }
//
//                Row(
//                    modifier = Modifier
//                        .weight(1f)
//                        .clip(RoundedCornerShape(8.dp))
//                        .background(Color(0xFF252A34))
//                        .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
//                        .padding(4.dp),
//                    horizontalArrangement = Arrangement.SpaceEvenly
//                ) {
//                    uiState.availableDifficulties.forEach { diff ->
//                        val label = when (diff) {
//                            Raid.Difficulty.KR_NORMAL -> "노말"
//                            Raid.Difficulty.KR_HARD -> "하드"
//                            Raid.Difficulty.KR_MASTER -> "마스터"
//                            Raid.Difficulty.KR_NIGHTMARE -> "나이트메어"
//                            else -> diff
//                        }
//                        TabButton(
//                            text = label,
//                            selected = uiState.selectedDifficulty == diff,
//                            onClick = { vm.selectDifficulty(diff) }
//                        )
//                    }
//                }
//            }
//
//            // 3. 최소 전투력 및 확률 안내 바
//            Column(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .clip(RoundedCornerShape(8.dp))
//                    .background(Color(0xFF252A34))
//                    .clickable { showRateInfo = !showRateInfo }
//                    .padding(10.dp),
//                verticalArrangement = Arrangement.spacedBy(4.dp)
//            ) {
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalArrangement = Arrangement.SpaceBetween,
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Text(
//                        text = "최소 전투력: ${uiState.minCombatPower.formatWithCommas()}",
//                        fontSize = 12.sp,
//                        color = Color(0xFFFFD54F),
//                        fontWeight = FontWeight.Bold
//                    )
//                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
//                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(14.dp))
//                        Text(
//                            text = if (showRateInfo) "확률 정보 닫기" else "코어/장비 확률 보기",
//                            fontSize = 11.sp,
//                            color = Color.LightGray
//                        )
//                    }
//                }
//
//                if (showRateInfo) {
//                    Spacer(modifier = Modifier.height(4.dp))
//                    Text(text = "· 코어 드랍 확률:", fontSize = 11.sp, color = Color.LightGray, fontWeight = FontWeight.SemiBold)
//                    RateBadgeView(rateText = uiState.coreRateText)
//                    Spacer(modifier = Modifier.height(2.dp))
//                    Text(text = "· 장비/장신구 드랍 확률:", fontSize = 11.sp, color = Color.LightGray, fontWeight = FontWeight.SemiBold)
//                    RateBadgeView(rateText = uiState.gearRateText)
//                }
//            }
//
//            // 4. 관문별 보상 리스트 + 전 관문 보상 총합 요약 (함께 스크롤되는 LazyColumn 내부)
//            LazyColumn(
//                modifier = Modifier
//                    .weight(1f)
//                    .fillMaxWidth(),
//                verticalArrangement = Arrangement.spacedBy(10.dp)
//            ) {
//                items(uiState.phases) { phaseDetail ->
//                    PhaseRewardCard(
//                        phase = phaseDetail.phase,
//                        tradeableGold = phaseDetail.clearTradeableGold,
//                        boundGold = phaseDetail.clearBoundGold,
//                        seeMoreCost = phaseDetail.seeMoreCost,
//                        clearReward = phaseDetail.clearReward,
//                        seeMoreReward = phaseDetail.seeMoreReward,
//                        specialDrops = phaseDetail.specialDrops,
//                        vm = vm
//                    )
//                }
//
//                item {
//                    Surface(
//                        modifier = Modifier.fillMaxWidth(),
//                        shape = RoundedCornerShape(10.dp),
//                        color = Color(0xFF252A34),
//                        border = BorderStroke(1.5.dp, Color(0xFF81C784).copy(alpha = 0.7f))
//                    ) {
//                        Column(
//                            modifier = Modifier.padding(12.dp),
//                            verticalArrangement = Arrangement.spacedBy(8.dp)
//                        ) {
//                            Text(
//                                text = "총 합계",
//                                fontSize = 14.sp,
//                                fontWeight = FontWeight.ExtraBold,
//                                color = Color.White
//                            )
//
//                            Divider(color = Color.White.copy(alpha = 0.08f))
//
//                            // 좌우 2열 비교 레이아웃
//                            Row(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .height(IntrinsicSize.Max),
//                                horizontalArrangement = Arrangement.spacedBy(8.dp),
//                                verticalAlignment = Alignment.Top
//                            ) {
//                                val sum = uiState.summary
//
//                                // 1. 좌측 컬럼: [기본 클리어 총합]
//                                Column(
//                                    modifier = Modifier
//                                        .weight(1f)
//                                        .fillMaxHeight(),
//                                    verticalArrangement = Arrangement.spacedBy(6.dp)
//                                ) {
//                                    Text(
//                                        text = "[기본 클리어 총합]",
//                                        fontSize = 12.sp,
//                                        fontWeight = FontWeight.Bold,
//                                        color = Color(0xFFFFD54F)
//                                    )
//
//                                    // 총 클리어 골드 강조 박스 (height = 58.dp 적용)
//                                    Surface(
//                                        modifier = Modifier
//                                            .fillMaxWidth()
//                                            .height(58.dp),
//                                        shape = RoundedCornerShape(6.dp),
//                                        color = Color(0xFFFFD54F).copy(alpha = 0.15f),
//                                        border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.5f))
//                                    ) {
//                                        Column(
//                                            modifier = Modifier
//                                                .padding(horizontal = 8.dp, vertical = 6.dp)
//                                                .fillMaxSize(),
//                                            verticalArrangement = Arrangement.Top
//                                        ) {
//                                            Text(text = "총 클리어 골드", fontSize = 10.sp, color = Color.LightGray)
//                                            Column(
//                                                modifier = Modifier
//                                                    .weight(1f)
//                                                    .fillMaxWidth(),
//                                                verticalArrangement = Arrangement.Center
//                                            ) {
//                                                if (sum.totalClearTradeableGold > 0) {
//                                                    Text(text = "유통 ${sum.totalClearTradeableGold.formatWithCommas()}G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F), maxLines = 1)
//                                                }
//                                                if (sum.totalClearBoundGold > 0) {
//                                                    Text(text = "귀속 ${sum.totalClearBoundGold.formatWithCommas()}G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD1C4E9), maxLines = 1)
//                                                }
//                                                if (sum.totalClearTradeableGold == 0 && sum.totalClearBoundGold == 0) {
//                                                    Text(text = "0G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F), maxLines = 1)
//                                                }
//                                            }
//                                        }
//                                    }
//
//                                    // 재료 양끝 정렬 리스트 (클리어 메달 최하단 배치)
//                                    SummaryRow(name = "파괴석", count = "${sum.totalClearDestruction.formatWithCommas()}개", vm = vm)
//                                    SummaryRow(name = "수호석", count = "${sum.totalClearGuardian.formatWithCommas()}개", vm = vm)
//
//                                    if (sum.clearCores.isNotEmpty()) {
//                                        sum.clearCores.forEach { (label, count) ->
//                                            SummaryRow(name = label, count = "${count.formatWithCommas()}개", vm = vm)
//                                        }
//                                    }
//                                    if (sum.clearGears.isNotEmpty()) {
//                                        sum.clearGears.forEach { (label, count) ->
//                                            SummaryRow(name = label, count = "${count.formatWithCommas()}개", vm = vm)
//                                        }
//                                    }
//                                    if (sum.clearExtraItems.isNotEmpty()) {
//                                        sum.clearExtraItems.forEach { (item, count) ->
//                                            SummaryRow(name = item, count = "${count}개", vm = vm)
//                                        }
//                                    }
//                                    if (sum.totalMedal > 0) {
//                                        SummaryRow(name = "클리어 메달", count = "${sum.totalMedal.formatWithCommas()}개", vm = vm)
//                                    }
//                                }
//
//                                // 가운데 세로 구분선
//                                Box(
//                                    modifier = Modifier
//                                        .width(1.dp)
//                                        .fillMaxHeight()
//                                        .background(Color.White.copy(alpha = 0.1f))
//                                )
//
//                                // 2. 우측 컬럼: [더보기 포함 총합]
//                                Column(
//                                    modifier = Modifier
//                                        .weight(1f)
//                                        .fillMaxHeight(),
//                                    verticalArrangement = Arrangement.spacedBy(6.dp)
//                                ) {
//                                    Text(
//                                        text = "[더보기 포함 총합]",
//                                        fontSize = 12.sp,
//                                        fontWeight = FontWeight.Bold,
//                                        color = Color(0xFF64B5F6)
//                                    )
//
//                                    // 순수 획득 골드 강조 박스 (height = 58.dp 적용)
//                                    Surface(
//                                        modifier = Modifier
//                                            .fillMaxWidth()
//                                            .height(58.dp),
//                                        shape = RoundedCornerShape(6.dp),
//                                        color = Color(0xFFFF6B6B).copy(alpha = 0.15f),
//                                        border = BorderStroke(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.4f))
//                                    ) {
//                                        Column(
//                                            modifier = Modifier
//                                                .padding(horizontal = 8.dp, vertical = 6.dp)
//                                                .fillMaxSize(),
//                                            verticalArrangement = Arrangement.Top
//                                        ) {
//                                            Text(text = "순수 획득 골드 (더보기 -${sum.totalSeeMoreCost.formatWithCommas()}G)", fontSize = 9.sp, color = Color.LightGray)
//                                            Column(
//                                                modifier = Modifier
//                                                    .weight(1f)
//                                                    .fillMaxWidth(),
//                                                verticalArrangement = Arrangement.Center
//                                            ) {
//                                                if (sum.netTradeableGold > 0) {
//                                                    Text(text = "유통 ${sum.netTradeableGold.formatWithCommas()}G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F), maxLines = 1)
//                                                }
//                                                if (sum.netBoundGold > 0) {
//                                                    Text(text = "귀속 ${sum.netBoundGold.formatWithCommas()}G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD1C4E9), maxLines = 1)
//                                                }
//                                                if (sum.netTradeableGold == 0 && sum.netBoundGold == 0) {
//                                                    Text(text = "0G", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F), maxLines = 1)
//                                                }
//                                            }
//                                        }
//                                    }
//
//                                    // 재료 양끝 정렬 리스트 (클리어 메달 최하단 배치)
//                                    SummaryRow(name = "파괴석", count = "총 ${(sum.totalClearDestruction + sum.totalSeeMoreDestruction).formatWithCommas()}개", vm = vm)
//                                    SummaryRow(name = "수호석", count = "총 ${(sum.totalClearGuardian + sum.totalSeeMoreGuardian).formatWithCommas()}개", vm = vm)
//
//                                    if (sum.clearCores.isNotEmpty() || sum.seeMoreCores.isNotEmpty()) {
//                                        val allCoreKeys = (sum.clearCores.keys + sum.seeMoreCores.keys).distinct()
//                                        allCoreKeys.forEach { label ->
//                                            val c = sum.clearCores[label] ?: 0
//                                            val s = sum.seeMoreCores[label] ?: 0
//                                            SummaryRow(name = label, count = "총 ${c + s}개", vm = vm)
//                                        }
//                                    }
//                                    if (sum.clearGears.isNotEmpty() || sum.seeMoreGears.isNotEmpty()) {
//                                        val allGearKeys = (sum.clearGears.keys + sum.seeMoreGears.keys).distinct()
//                                        allGearKeys.forEach { label ->
//                                            val c = sum.clearGears[label] ?: 0
//                                            val s = sum.seeMoreGears[label] ?: 0
//                                            SummaryRow(name = label, count = "총 ${c + s}개", vm = vm)
//                                        }
//                                    }
//                                    if (sum.clearExtraItems.isNotEmpty() || sum.seeMoreExtraItems.isNotEmpty()) {
//                                        val allExtraKeys = (sum.clearExtraItems.keys + sum.seeMoreExtraItems.keys).distinct()
//                                        allExtraKeys.forEach { extraKey ->
//                                            val c = sum.clearExtraItems[extraKey] ?: 0
//                                            val s = sum.seeMoreExtraItems[extraKey] ?: 0
//                                            SummaryRow(name = extraKey, count = "총 ${c + s}개", vm = vm)
//                                        }
//                                    }
//                                    if (sum.totalMedal > 0) {
//                                        SummaryRow(name = "클리어 메달", count = "${sum.totalMedal.formatWithCommas()}개", vm = vm)
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun SummaryRow(
//    name: String,
//    count: String,
//    vm: RaidRewardVM
//) {
//    Row(
//        modifier = Modifier.fillMaxWidth(),
//        horizontalArrangement = Arrangement.SpaceBetween,
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        Text(
//            text = buildAnnotatedString {
//                append("· ")
//                append(vm.getColoredRewardName(name))
//            },
//            fontSize = 11.sp,
//            maxLines = 1
//        )
//        Text(text = count, fontSize = 11.sp, color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, maxLines = 1)
//    }
//}
//
//@OptIn(ExperimentalLayoutApi::class)
//@Composable
//private fun RateBadgeView(rateText: String) {
//    val parts = rateText.split(",").map { it.trim() }
//    val badges = mutableListOf<String>()
//    val pityList = mutableListOf<String>()
//
//    parts.forEach { part ->
//        if (part.startsWith("(") && (part.contains("확정") || part.contains("연속"))) {
//            pityList.add(part)
//        } else if (part.contains("(") && (part.contains("확정") || part.contains("연속"))) {
//            val idx = part.indexOf("(")
//            badges.add(part.substring(0, idx).trim())
//            pityList.add(part.substring(idx).trim())
//        } else {
//            badges.add(part)
//        }
//    }
//
//    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
//        FlowRow(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.spacedBy(6.dp),
//            verticalArrangement = Arrangement.spacedBy(4.dp)
//        ) {
//            badges.forEach { badgeStr ->
//                val color = when {
//                    badgeStr.contains("희귀") -> Color(0xFF4FC3F7)
//                    badgeStr.contains("영웅") -> Color(0xFFBA68C8)
//                    badgeStr.contains("전설") -> Color(0xFFFFB74D)
//                    badgeStr.contains("유물") -> Color(0xFFFF7043)
//                    badgeStr.contains("고대") -> Color(0xFFE6CE9C)
//                    else -> Color.Gray
//                }
//                Surface(
//                    shape = RoundedCornerShape(4.dp),
//                    color = color.copy(alpha = 0.2f),
//                    border = BorderStroke(1.dp, color.copy(alpha = 0.6f))
//                ) {
//                    Text(
//                        text = badgeStr,
//                        fontSize = 10.sp,
//                        color = color,
//                        fontWeight = FontWeight.Bold,
//                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
//                    )
//                }
//            }
//        }
//        if (pityList.isNotEmpty()) {
//            Text(
//                text = pityList.joinToString(", "),
//                fontSize = 10.sp,
//                color = Color.LightGray
//            )
//        }
//    }
//}
//
//@Composable
//private fun TabButton(
//    text: String,
//    selected: Boolean,
//    onClick: () -> Unit
//) {
//    Surface(
//        modifier = Modifier
//            .clip(RoundedCornerShape(6.dp))
//            .clickable { onClick() },
//        shape = RoundedCornerShape(6.dp),
//        color = if (selected) Color(0xFFFFD54F) else Color.Transparent
//    ) {
//        Box(
//            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
//            contentAlignment = Alignment.Center
//        ) {
//            Text(
//                text = text,
//                fontSize = 12.sp,
//                color = if (selected) Color.Black else Color.LightGray,
//                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
//            )
//        }
//    }
//}
//
//@OptIn(ExperimentalLayoutApi::class)
//@Composable
//private fun PhaseRewardCard(
//    phase: Int,
//    tradeableGold: Int,
//    boundGold: Int,
//    seeMoreCost: Int,
//    clearReward: RewardBundle,
//    seeMoreReward: RewardBundle,
//    specialDrops: List<String>,
//    vm: RaidRewardVM
//) {
//    Surface(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(10.dp),
//        color = Color(0xFF252A34),
//        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.3f))
//    ) {
//        Column(
//            modifier = Modifier.padding(12.dp),
//            verticalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            // 상단 헤더: 관문 타이틀 & 구분선
//            Text(
//                text = "$phase 관문",
//                fontSize = 14.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.White
//            )
//
//            Divider(color = Color.White.copy(alpha = 0.12f))
//
//            // 좌우 2열 비교 레이아웃
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(IntrinsicSize.Max),
//                horizontalArrangement = Arrangement.spacedBy(8.dp),
//                verticalAlignment = Alignment.Top
//            ) {
//                // 1. 좌측 컬럼: [클리어 보상]
//                Column(
//                    modifier = Modifier
//                        .weight(1f)
//                        .fillMaxHeight(),
//                    verticalArrangement = Arrangement.spacedBy(6.dp)
//                ) {
//                    Text(
//                        text = "[클리어 보상]",
//                        fontSize = 12.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color(0xFFFFD54F)
//                    )
//
//                    // 클리어 골드 강조 박스 (height = 58.dp, label top, amount centered)
//                    Surface(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(58.dp),
//                        shape = RoundedCornerShape(6.dp),
//                        color = Color(0xFFFFD54F).copy(alpha = 0.15f),
//                        border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.5f))
//                    ) {
//                        Column(
//                            modifier = Modifier
//                                .padding(horizontal = 8.dp, vertical = 6.dp)
//                                .fillMaxSize(),
//                            verticalArrangement = Arrangement.Top
//                        ) {
//                            Text(
//                                text = "클리어 골드",
//                                fontSize = 10.sp,
//                                color = Color.LightGray
//                            )
//                            Column(
//                                modifier = Modifier
//                                    .weight(1f)
//                                    .fillMaxWidth(),
//                                verticalArrangement = Arrangement.Center
//                            ) {
//                                if (tradeableGold > 0) {
//                                    Text(
//                                        text = "유통 ${tradeableGold.formatWithCommas()}G",
//                                        fontSize = 11.sp,
//                                        fontWeight = FontWeight.Bold,
//                                        color = Color(0xFFFFD54F),
//                                        maxLines = 1
//                                    )
//                                }
//                                if (boundGold > 0) {
//                                    Text(
//                                        text = "귀속 ${boundGold.formatWithCommas()}G",
//                                        fontSize = 11.sp,
//                                        fontWeight = FontWeight.Bold,
//                                        color = Color(0xFFD1C4E9),
//                                        maxLines = 1
//                                    )
//                                }
//                                if (tradeableGold == 0 && boundGold == 0) {
//                                    Text(
//                                        text = "0G",
//                                        fontSize = 11.sp,
//                                        fontWeight = FontWeight.Bold,
//                                        color = Color(0xFFFFD54F),
//                                        maxLines = 1
//                                    )
//                                }
//                            }
//                        }
//                    }
//
//                    // 재료 리스트 (좌우 양끝 정렬, 클리어 메달 최하단 배치)
//                    RewardVerticalList(bundle = clearReward, isClear = true, vm = vm)
//                }
//
//                // 가운데 세로 구분선
//                Box(
//                    modifier = Modifier
//                        .width(1.dp)
//                        .fillMaxHeight()
//                        .background(Color.White.copy(alpha = 0.1f))
//                )
//
//                // 2. 우측 컬럼: [더보기 보상]
//                Column(
//                    modifier = Modifier
//                        .weight(1f)
//                        .fillMaxHeight(),
//                    verticalArrangement = Arrangement.spacedBy(6.dp)
//                ) {
//                    Text(
//                        text = "[더보기 보상]",
//                        fontSize = 12.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.LightGray
//                    )
//
//                    // 더보기 골드(비용) 강조 박스 (height = 58.dp, label top, amount centered)
//                    Surface(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(58.dp),
//                        shape = RoundedCornerShape(6.dp),
//                        color = Color(0xFFFF6B6B).copy(alpha = 0.15f),
//                        border = BorderStroke(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.4f))
//                    ) {
//                        Column(
//                            modifier = Modifier
//                                .padding(horizontal = 8.dp, vertical = 6.dp)
//                                .fillMaxSize(),
//                            verticalArrangement = Arrangement.Top
//                        ) {
//                            Text(
//                                text = "더보기 비용",
//                                fontSize = 10.sp,
//                                color = Color.LightGray
//                            )
//                            Column(
//                                modifier = Modifier
//                                    .weight(1f)
//                                    .fillMaxWidth(),
//                                verticalArrangement = Arrangement.Center
//                            ) {
//                                Text(
//                                    text = "-${seeMoreCost.formatWithCommas()}G",
//                                    fontSize = 11.sp,
//                                    fontWeight = FontWeight.Bold,
//                                    color = Color(0xFFFF8A80),
//                                    maxLines = 1
//                                )
//                            }
//                        }
//                    }
//
//                    // 재료 리스트 (좌우 양끝 정렬, 클리어 메달 최하단 배치)
//                    RewardVerticalList(bundle = seeMoreReward, isClear = false, vm = vm)
//                }
//            }
//
//            // 특별 드랍 (FlowRow 칩 형태)
//            if (specialDrops.isNotEmpty()) {
//                Spacer(modifier = Modifier.height(2.dp))
//                Divider(color = Color.White.copy(alpha = 0.08f))
//                Column(
//                    modifier = Modifier.fillMaxWidth(),
//                    verticalArrangement = Arrangement.spacedBy(4.dp)
//                ) {
//                    Text(
//                        text = "특별 드랍",
//                        fontSize = 11.sp,
//                        color = Color(0xFF64B5F6),
//                        fontWeight = FontWeight.Bold
//                    )
//                    FlowRow(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.spacedBy(6.dp),
//                        verticalArrangement = Arrangement.spacedBy(4.dp)
//                    ) {
//                        specialDrops.forEach { drop ->
//                            Surface(
//                                shape = RoundedCornerShape(4.dp),
//                                color = Color(0xFF64B5F6).copy(alpha = 0.15f),
//                                border = BorderStroke(1.dp, Color(0xFF64B5F6).copy(alpha = 0.5f))
//                            ) {
//                                Text(
//                                    text = drop,
//                                    fontSize = 10.sp,
//                                    color = Color(0xFF64B5F6),
//                                    fontWeight = FontWeight.SemiBold,
//                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
//                                )
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun RewardVerticalList(
//    bundle: RewardBundle,
//    isClear: Boolean,
//    vm: RaidRewardVM
//) {
//    val items = mutableListOf<Pair<String, String>>()
//    if (bundle.destructionStone > 0) items.add(Pair("파괴석", "${bundle.destructionStone}개"))
//    if (bundle.guardianStone > 0) items.add(Pair("수호석", "${bundle.guardianStone}개"))
//    if (bundle.coreCount > 0) items.add(Pair(bundle.coreLabel, "${bundle.coreCount}개"))
//    if (bundle.gearCount > 0) items.add(Pair(bundle.gearLabel, "${bundle.gearCount}개"))
//    bundle.extraItems.forEach { extra ->
//        val tokens = extra.trim().split(" ")
//        if (tokens.size >= 2) {
//            val count = tokens.last()
//            val name = tokens.dropLast(1).joinToString(" ")
//            items.add(Pair(name, count))
//        } else {
//            items.add(Pair(extra, ""))
//        }
//    }
//    if (isClear && bundle.clearMedal > 0) items.add(Pair("클리어 메달", "${bundle.clearMedal}개"))
//
//    Column(
//        modifier = Modifier.fillMaxWidth(),
//        verticalArrangement = Arrangement.spacedBy(3.dp)
//    ) {
//        items.forEach { (name, count) ->
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(
//                    text = buildAnnotatedString {
//                        append("· ")
//                        append(vm.getColoredRewardName(name))
//                    },
//                    fontSize = 11.sp,
//                    maxLines = 1
//                )
//                Text(
//                    text = count,
//                    fontSize = 11.sp,
//                    color = Color(0xFFFFD54F),
//                    fontWeight = FontWeight.Bold,
//                    maxLines = 1
//                )
//            }
//        }
//    }
//}
