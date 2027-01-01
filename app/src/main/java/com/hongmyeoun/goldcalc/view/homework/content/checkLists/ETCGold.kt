package com.hongmyeoun.goldcalc.view.homework.content.checkLists

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.homework.WeeklyEtcRewards
import com.hongmyeoun.goldcalc.ui.theme.GreenQual
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.common.GoldImage
import com.hongmyeoun.goldcalc.viewModel.homework.HomeworkVM
import java.util.Locale

private val ActiveGoldColor = Color(0xFFFFD54F)
private val DarkCardInnerBG = Color(0xFF1A1D24)
private val DarkButtonBG = Color(0xFF252A34)

@Composable
fun ETCGold(
    viewModel: HomeworkVM,
    onDone: () -> Unit,
) {
    var showEstateDialog by remember { mutableStateOf(false) }
    var showCraftDialog by remember { mutableStateOf(false) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ActiveGoldColor,
        unfocusedBorderColor = Color.Gray,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = ActiveGoldColor,
        unfocusedLabelColor = Color.LightGray,
        cursorColor = ActiveGoldColor
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. 상단 시세 바
        MarketPriceHeader(
            elapsedText = viewModel.priceElapsedText,
            gemPrice = viewModel.gemPrice,
            stoneBundleCount = viewModel.stoneBundleCount,
            rawStonePrice = viewModel.rawStonePrice,
            isRefreshing = viewModel.isRefreshingPrices,
            onRefreshClick = { viewModel.refreshMarketPrices() }
        )

        // 2. [캐릭터 전용] 섹션 헤더
        SectionHeader(
            title = "캐릭터 주간 수익",
            badgeText = "캐릭터 개별",
            badgeColor = Color(0xFF64B5F6)
        )

        // 가디언 프론티어 (캐릭터 전용)
        CompactStepperCard(
            title = "가디언 프론티어",
            subtitle = "1레벨 보석 ${viewModel.guardianGems}개",
            gold = viewModel.guardianGold,
            valueText = "${viewModel.guardianStage}단계",
            onDecrease = { viewModel.updateGuardianStage(-1) },
            onIncrease = { viewModel.updateGuardianStage(1) }
        )

        Spacer(modifier = Modifier.height(2.dp))
        Divider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

        // 3. [원정대 공유] 섹션 (대표 캐릭터면 기본 펼침, 부캐릭터면 기본 접힘)
        val isMainChar = viewModel.isMainExpeditionCharacter
        val mainCharName = viewModel.highestCombatPowerCharName
        var isExpeditionExpanded by remember(isMainChar) { mutableStateOf(isMainChar) }

        // 접힘/펼침 토글 가능한 원정대 섹션 헤더 카드
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { isExpeditionExpanded = !isExpeditionExpanded },
            shape = RoundedCornerShape(10.dp),
            color = if (isExpeditionExpanded) Color.Transparent else LightGrayBG,
            border = if (isExpeditionExpanded) null else BorderStroke(1.dp, ActiveGoldColor.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (isExpeditionExpanded) 2.dp else 14.dp,
                        vertical = if (isExpeditionExpanded) 2.dp else 12.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "원정대 주간 수익",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ActiveGoldColor.copy(alpha = 0.16f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "원정대 공유",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ActiveGoldColor
                            )
                        }
                    }

                    if (!isExpeditionExpanded) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "대표 캐릭터($mainCharName) 기준 관리 중 · 현재 합계 ${viewModel.expeditionSharedGold.formatWithCommas()}G",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            maxLines = 1
                        )
                    }
                }

                // 접힘/펼침 상태 안내 텍스트 + 화살표 아이콘
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isExpeditionExpanded) "접기" else "펼쳐보기",
                        fontSize = 11.sp,
                        color = ActiveGoldColor,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = if (isExpeditionExpanded) {
                            Icons.Default.KeyboardArrowUp
                        } else {
                            Icons.Default.KeyboardArrowDown
                        },
                        contentDescription = if (isExpeditionExpanded) "접기" else "펼쳐보기",
                        tint = ActiveGoldColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 펼쳐졌을 때만 모험의 섬 · 월드보스 · 생활 카드 노출
        androidx.compose.animation.AnimatedVisibility(visible = isExpeditionExpanded) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompactStepperCard(
                    title = "모험의 섬",
                    subtitle = "1레벨 보석 ${viewModel.adventureGems}개",
                    gold = viewModel.adventureGold,
                    valueText = "${viewModel.adventureDays}일",
                    onDecrease = { viewModel.updateAdventureDays(-1) },
                    onIncrease = { viewModel.updateAdventureDays(1) }
                )

                WorldBossCard(
                    tier = viewModel.worldBossTier,
                    tierRangeText = viewModel.worldBossTierRangeText,
                    isChecked = viewModel.isWorldBossChecked,
                    gold = viewModel.worldBossGold,
                    reward = viewModel.worldBossReward,
                    onCheckedChange = { viewModel.updateWorldBossChecked(it) },
                    onDecreaseTier = { viewModel.updateWorldBossTier(-1) },
                    onIncreaseTier = { viewModel.updateWorldBossTier(1) }
                )

                LifeEnergyCard(
                    lifeDays = viewModel.lifeDays,
                    customEnergyStr = viewModel.customEnergyStr,
                    totalLifeStones = viewModel.totalLifeStones,
                    salesMode = viewModel.salesMode,
                    feeReduction = viewModel.feeReduction,
                    greatSuccess = viewModel.greatSuccess,
                    selectedRecipeName = viewModel.selectedRecipeResult?.recipe?.name,
                    lifeGold = viewModel.lifeGold,
                    directSaleGold = viewModel.directSaleGold,
                    textFieldColors = textFieldColors,
                    onDecreaseDays = { viewModel.updateLifeDays(-1) },
                    onIncreaseDays = { viewModel.updateLifeDays(1) },
                    onCustomEnergyChange = { viewModel.updateCustomEnergy(it) },
                    onSalesModeChange = { viewModel.updateSalesMode(it) },
                    onOpenEstateDialog = { showEstateDialog = true },
                    onOpenCraftDialog = { showCraftDialog = true }
                )
            }
        }

        // 4. 계산된 수익 일괄 반영 버튼 (대표 캐릭터 vs 부캐릭터 구분 표시)
        val charGold = viewModel.guardianGold
        val expGold = viewModel.expeditionSharedGold
        val totalCalculated = viewModel.totalCalculatedTradeable
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenQual),
            onClick = {
                viewModel.applyCalculatedEtcToPlusGold()
                onDone()
            }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "총 ${totalCalculated.formatWithCommas()} G 유통 추가에 반영",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = if (isMainChar) {
                        "캐릭터 ${charGold.formatWithCommas()}G + 원정대 ${expGold.formatWithCommas()}G"
                    } else {
                        "캐릭터 전용 수익만 반영 (원정대 수익은 $mainCharName 관리)"
                    },
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }


//        // 3. [원정대 공유] 섹션 헤더
//        val ownerName = viewModel.expeditionOwnerCharName
//        SectionHeader(
//            title = "원정대 주간 수익",
//            badgeText = if (ownerName.isNotEmpty()) "원정대 공유 · 반영: $ownerName" else "원정대 공유",
//            badgeColor = ActiveGoldColor
//        )
//
//        // 모험의 섬 (원정대 공유)
//        CompactStepperCard(
//            title = "모험의 섬",
//            subtitle = "1레벨 보석 ${viewModel.adventureGems}개",
//            gold = viewModel.adventureGold,
//            valueText = "${viewModel.adventureDays}일",
//            onDecrease = { viewModel.updateAdventureDays(-1) },
//            onIncrease = { viewModel.updateAdventureDays(1) }
//        )
//
//        // 월드보스 (원정대 공유)
//        WorldBossCard(
//            tier = viewModel.worldBossTier,
//            tierRangeText = viewModel.worldBossTierRangeText,
//            isChecked = viewModel.isWorldBossChecked,
//            gold = viewModel.worldBossGold,
//            reward = viewModel.worldBossReward,
//            onCheckedChange = { viewModel.updateWorldBossChecked(it) },
//            onDecreaseTier = { viewModel.updateWorldBossTier(-1) },
//            onIncreaseTier = { viewModel.updateWorldBossTier(1) }
//        )
//
//        // 생활 (원정대 공유)
//        LifeEnergyCard(
//            lifeDays = viewModel.lifeDays,
//            customEnergyStr = viewModel.customEnergyStr,
//            totalLifeStones = viewModel.totalLifeStones,
//            salesMode = viewModel.salesMode,
//            feeReduction = viewModel.feeReduction,
//            greatSuccess = viewModel.greatSuccess,
//            selectedRecipeName = viewModel.selectedRecipeResult?.recipe?.name,
//            lifeGold = viewModel.lifeGold,
//            directSaleGold = viewModel.directSaleGold,
//            textFieldColors = textFieldColors,
//            onDecreaseDays = { viewModel.updateLifeDays(-1) },
//            onIncreaseDays = { viewModel.updateLifeDays(1) },
//            onCustomEnergyChange = { viewModel.updateCustomEnergy(it) },
//            onSalesModeChange = { viewModel.updateSalesMode(it) },
//            onOpenEstateDialog = { showEstateDialog = true },
//            onOpenCraftDialog = { showCraftDialog = true }
//        )
//
//        // 4. 계산된 수익 일괄 반영 버튼 (캐릭터 + 원정대 내역 명시)
//        val charGold = viewModel.guardianGold
//        val expGold = viewModel.expeditionSharedGold
//        val totalCalculated = viewModel.totalCalculatedTradeable
//        Button(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(48.dp),
//            shape = RoundedCornerShape(10.dp),
//            colors = ButtonDefaults.buttonColors(containerColor = GreenQual),
//            onClick = {
//                viewModel.applyCalculatedEtcToPlusGold()
//                onDone()
//            }
//        ) {
//            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                Text(
//                    text = "총 ${totalCalculated.formatWithCommas()} G 유통 추가에 반영",
//                    fontSize = 14.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color.White
//                )
//                Text(
//                    text = "캐릭터 ${charGold.formatWithCommas()}G + 원정대 ${expGold.formatWithCommas()}G",
//                    fontSize = 11.sp,
//                    color = Color.White.copy(alpha = 0.85f)
//                )
//            }
//        }


        // 7. 직접 입력 카드 (유통 / 귀속 분리)
        DirectGoldInputCard(
            plusGold = viewModel.plusGold,
            minusGold = viewModel.minusGold,
            boundPlusGold = viewModel.boundPlusGold,
            boundMinusGold = viewModel.boundMinusGold,
            textFieldColors = textFieldColors,
            onPlusGoldChange = { viewModel.plusGoldValue(it); onDone() },
            onMinusGoldChange = { viewModel.minusGoldValue(it); onDone() },
            onBoundPlusGoldChange = { viewModel.boundPlusGoldValue(it); onDone() },
            onBoundMinusGoldChange = { viewModel.boundMinusGoldValue(it); onDone() }
        )
    }

    if (showEstateDialog) {
        EstateEffectDialog(
            initialFeeReduction = viewModel.feeReduction,
            initialGreatSuccess = viewModel.greatSuccess,
            textFieldColors = textFieldColors,
            onDismiss = { showEstateDialog = false },
            onSave = { fee, great ->
                viewModel.saveEstateEffects(fee, great)
                showEstateDialog = false
            }
        )
    }

    if (showCraftDialog) {
        CraftSelectDialog(
            profitResults = viewModel.profitResults,
            selectedRecipeName = viewModel.selectedRecipeName,
            onSelect = { recipeName ->
                viewModel.selectCraftRecipe(recipeName)
                showCraftDialog = false
            },
            onDismiss = { showCraftDialog = false }
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    badgeText: String,
    badgeColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(badgeColor.copy(alpha = 0.16f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = badgeText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = badgeColor
            )
        }
    }
}


@Composable
private fun MarketPriceHeader(
    elapsedText: String,
    gemPrice: Int,
    stoneBundleCount: Int,
    rawStonePrice: Int,
    isRefreshing: Boolean,
    onRefreshClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = LightGrayBG
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "거래소 시세",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "· $elapsedText",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "1레벨 보석 ${gemPrice.formatWithCommas()}G  |  결정(${stoneBundleCount}개) ${rawStonePrice.formatWithCommas()}G",
                    fontSize = 12.sp,
                    color = ActiveGoldColor,
                    fontWeight = FontWeight.Medium
                )
            }

            FilledTonalButton(
                onClick = onRefreshClick,
                enabled = !isRefreshing,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = GreenQual.copy(alpha = 0.2f),
                    contentColor = GreenQual
                )
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = GreenQual,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "새로고침",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "갱신", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }}
        }
    }
}
@Composable
private fun WorldBossCard(
    tier: Int,
    tierRangeText: String,
    isChecked: Boolean,
    gold: Int,
    reward: WeeklyEtcRewards.WorldBossReward?,
    onCheckedChange: (Boolean) -> Unit,
    onDecreaseTier: () -> Unit,
    onIncreaseTier: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = LightGrayBG
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onCheckedChange(!isChecked) }
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "월드보스",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isChecked) Color.White else Color.Gray
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "($tierRangeText)",
                                fontSize = 11.sp,
                                color = if (isChecked) Color.LightGray else Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GoldImage(gold = gold, isBound = false, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${gold.formatWithCommas()} G",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isChecked) ActiveGoldColor else Color.Gray
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = onCheckedChange,
                        colors = CheckboxDefaults.colors(
                            checkedColor = GreenQual,
                            uncheckedColor = Color.Gray,
                            checkmarkColor = Color.White
                        ),
                        modifier = Modifier.size(24.dp)
                    )
                }

                CompactStepperControl(
                    valueText = "${tier}단계",
                    onDecrease = onDecreaseTier,
                    onIncrease = onIncreaseTier
                )
            }

            reward?.let { r ->
                val detailText = when {
                    tier >= 8 -> "거래가능: 보석 ${r.radiantGems} · 파괴 ${r.destructionStones} · 수호 ${r.guardianStones} · 보구핵 ${r.armorCore} · 장신구핵 ${r.accessoryCore}"
                    tier >= 4 -> "거래가능: 보석 ${r.radiantGems} · 파괴 ${r.destructionStones} · 수호 ${r.guardianStones} (마력핵 귀속)"
                    else -> "거래가능: 보석 ${r.radiantGems} (파괴·수호·마력핵 귀속)"
                }
                Text(
                    text = detailText,
                    fontSize = 11.sp,
                    color = if (isChecked) Color.LightGray else Color.Gray,
                    maxLines = 1
                )
            }
        }
    }
}
@Composable
private fun LifeEnergyCard(
    lifeDays: Int,
    customEnergyStr: String,
    totalLifeStones: Int,
    salesMode: String,
    feeReduction: Float,
    greatSuccess: Float,
    selectedRecipeName: String?,
    lifeGold: Int,
    directSaleGold: Int,
    textFieldColors: TextFieldColors,
    onDecreaseDays: () -> Unit,
    onIncreaseDays: () -> Unit,
    onCustomEnergyChange: (String) -> Unit,
    onSalesModeChange: (String) -> Unit,
    onOpenEstateDialog: () -> Unit,
    onOpenCraftDialog: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = LightGrayBG
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "생활 (생명의 기운)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "총 결정 ${totalLifeStones.formatWithCommas()}개 (4,000생기/일)",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )
                }
                CompactStepperControl(
                    valueText = "${lifeDays}일",
                    onDecrease = onDecreaseDays,
                    onIncrease = onIncreaseDays
                )
            }
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = customEnergyStr,
                onValueChange = onCustomEnergyChange,
                label = { Text("생기 직접 입력 (미입력 시 일수 적용)", fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = textFieldColors,
                shape = RoundedCornerShape(8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkCardInnerBG)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("직접" to "결정 직접 판매", "제작" to "영지 제작 판매").forEach { (mode, label) ->
                    val isSelected = salesMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) GreenQual else Color.Transparent)
                            .clickable { onSalesModeChange(mode) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.White else Color.LightGray
                        )
                    }
                }
            }
            if (salesMode == "제작") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        modifier = Modifier.weight(0.9f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color.Gray),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        onClick = onOpenEstateDialog
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color.LightGray
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "영지효과 (${feeReduction.toInt()}%/${greatSuccess.toInt()}%)",
                            fontSize = 11.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        modifier = Modifier.weight(1.1f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ActiveGoldColor),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        onClick = onOpenCraftDialog
                    ) {
                        Text(
                            text = selectedRecipeName ?: "제작 아이템 선택 ▾",
                            fontSize = 12.sp,
                            color = ActiveGoldColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
            val diffGold = lifeGold - directSaleGold
            val diffText = when {
                salesMode != "제작" || selectedRecipeName == null -> ""
                diffGold >= 0 -> " (직접 대비 +${diffGold.formatWithCommas()}G)"
                else -> " (직접 대비 ${diffGold.formatWithCommas()}G)"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkCardInnerBG)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "생활 예상 수익", fontSize = 13.sp, color = Color.LightGray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GoldImage(
                        gold = lifeGold.coerceAtLeast(0),
                        isBound = false,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${lifeGold.formatWithCommas()} G$diffText",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (lifeGold >= 0) GreenQual else Color.Red
                    )
                }
            }
        }
    }
}
@Composable
private fun DirectGoldInputCard(
    plusGold: String,
    minusGold: String,
    boundPlusGold: String,
    boundMinusGold: String,
    textFieldColors: TextFieldColors,
    onPlusGoldChange: (String) -> Unit,
    onMinusGoldChange: (String) -> Unit,
    onBoundPlusGoldChange: (String) -> Unit,
    onBoundMinusGoldChange: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = LightGrayBG
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "추가 / 사용 골드 직접 입력",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = plusGold,
                    onValueChange = onPlusGoldChange,
                    label = { Text("유통 추가(+)", fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = minusGold,
                    onValueChange = onMinusGoldChange,
                    label = { Text("유통 사용(-)", fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(8.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = boundPlusGold,
                    onValueChange = onBoundPlusGoldChange,
                    label = { Text("귀속 추가(+)", fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = boundMinusGold,
                    onValueChange = onBoundMinusGoldChange,
                    label = { Text("귀속 사용(-)", fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    }
}
@Composable
private fun EstateEffectDialog(
    initialFeeReduction: Float,
    initialGreatSuccess: Float,
    textFieldColors: TextFieldColors,
    onDismiss: () -> Unit,
    onSave: (Float, Float) -> Unit
) {
    var tempFeeReduction by remember { mutableStateOf(initialFeeReduction.toString()) }
    var tempGreatSuccess by remember { mutableStateOf(initialGreatSuccess.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LightGrayBG,
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = { Text("영지 효과 설정", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = tempFeeReduction,
                    onValueChange = { tempFeeReduction = it },
                    label = { Text("제작 수수료 감소 (%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = textFieldColors
                )
                OutlinedTextField(
                    value = tempGreatSuccess,
                    onValueChange = { tempGreatSuccess = it },
                    label = { Text("대성공 확률 증가 (%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = textFieldColors
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    tempFeeReduction.toFloatOrNull() ?: 0f,
                    tempGreatSuccess.toFloatOrNull() ?: 0f
                )
            }) {
                Text("저장", color = GreenQual, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소", color = Color.LightGray)
            }
        }
    )
}
@Composable
private fun CraftSelectDialog(
    profitResults: List<WeeklyEtcRewards.CraftingProfitResult>,
    selectedRecipeName: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val essentialItems = profitResults.filter { it.recipe.isEssential }
    val recommendedItems = profitResults.filter { !it.recipe.isEssential }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            color = LightGrayBG,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "제작 아이템 선택",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "거래소 수수료(5%) 및 영지 효과 반영 기준",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "닫기",
                            tint = Color.LightGray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "주요 강화 재료 (고정)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ActiveGoldColor,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                    essentialItems.forEach { res ->
                        CraftItemRow(
                            res = res,
                            isSelected = selectedRecipeName == res.recipe.name,
                            onClick = { onSelect(res.recipe.name) }
                        )
                    }
                    if (recommendedItems.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Divider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "추천 배틀아이템 (이익률 높은 순)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GreenQual,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                        recommendedItems.forEach { res ->
                            CraftItemRow(
                                res = res,
                                isSelected = selectedRecipeName == res.recipe.name,
                                onClick = { onSelect(res.recipe.name) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkButtonBG,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "닫기",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun CraftItemRow(
    res: WeeklyEtcRewards.CraftingProfitResult,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isProfit = res.profitMarginPercent >= 0
    val badgeColor = if (isProfit) GreenQual else Color(0xFFFF6B6B)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) GreenQual else Color.White.copy(alpha = 0.08f)
        ),
        color = if (isSelected) GreenQual.copy(alpha = 0.18f) else DarkCardInnerBG
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkButtonBG),
                    contentAlignment = Alignment.Center
                ) {
                    if (!res.itemPriceInfo?.icon.isNullOrEmpty()) {
                        GlideImage(
                            modifier = Modifier.size(32.dp),
                            model = res.itemPriceInfo?.icon,
                            contentDescription = res.recipe.name
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = res.recipe.name,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "시세 ${(res.itemPriceInfo?.price ?: 0).formatWithCommas()}G · ${res.recipe.bundleCount}개 생산",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeColor.copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String.format(Locale.getDefault(), "%+.1f%%", res.profitMarginPercent),
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    fontSize = 12.sp
                )
            }
        }
    }
}
@Composable
private fun CompactStepperCard(
    title: String,
    subtitle: String,
    gold: Int,
    valueText: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = LightGrayBG
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$subtitle · ",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )
                    GoldImage(gold = gold, isBound = false, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${gold.formatWithCommas()} G",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ActiveGoldColor
                    )
                }
            }
            CompactStepperControl(
                valueText = valueText,
                onDecrease = onDecrease,
                onIncrease = onIncrease
            )
        }
    }
}
@Composable
private fun CompactStepperControl(
    valueText: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(DarkCardInnerBG)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable { onDecrease() },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "−", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Text(
            text = valueText,
            modifier = Modifier.widthIn(min = 54.dp),
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable { onIncrease() },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}