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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.homework.MarketPriceStorage
import com.hongmyeoun.goldcalc.model.homework.WeeklyEtcRewards
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote
import com.hongmyeoun.goldcalc.ui.theme.GreenQual
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.common.GoldImage
import com.hongmyeoun.goldcalc.viewModel.homework.HomeworkVM
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.ceil

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ETCGold(
    viewModel: HomeworkVM,
    onDone: () -> Unit,
) {
    val context = LocalContext.current
    val storage = remember { MarketPriceStorage(context.applicationContext) }
    val scope = rememberCoroutineScope()

    var prices by remember { mutableStateOf(storage.loadPrices()) }
    var updatedAt by remember { mutableStateOf(storage.getUpdatedAt()) }
    var feeReduction by remember { mutableStateOf(storage.getFeeReduction()) }
    var greatSuccess by remember { mutableStateOf(storage.getGreatSuccess()) }

    var isRefreshing by remember { mutableStateOf(false) }

    val guardianStage = viewModel.guardianStage
    val adventureDays = viewModel.adventureDays
    val lifeDays = viewModel.lifeDays
    val customEnergyStr = viewModel.customEnergyStr
    val salesMode = viewModel.salesMode

    val profitResults = remember(prices, feeReduction, greatSuccess) {
        WeeklyEtcRewards.calculateProfits(prices, feeReduction, greatSuccess)
    }
    val selectedRecipeResult = remember(profitResults, viewModel.selectedRecipeName) {
        profitResults.find { it.recipe.name == viewModel.selectedRecipeName }
    }

    var showEstateDialog by remember { mutableStateOf(false) }
    var showCraftDialog by remember { mutableStateOf(false) }

    var tempFeeReduction by remember { mutableStateOf(feeReduction.toString()) }
    var tempGreatSuccess by remember { mutableStateOf(greatSuccess.toString()) }

    val gemPrice = prices["1레벨 광휘의 보석"]?.price ?: 0
    val stoneInfo = prices["생명의 결정"]
    val rawStonePrice = stoneInfo?.price ?: 0
    val bundleCount = stoneInfo?.bundleCount ?: 100

    val guardianGems = WeeklyEtcRewards.GUARDIAN_FRONTIER_GEMS.getOrElse(guardianStage) { 0 }
    val guardianGold = guardianGems * gemPrice

    val adventureGems = adventureDays * WeeklyEtcRewards.ADVENTURE_ISLAND_GEMS_PER_DAY
    val adventureGold = adventureGems * gemPrice

    val worldBossTier = viewModel.worldBossTier
    val isWorldBossChecked = viewModel.isWorldBossChecked
    val wbReward = WeeklyEtcRewards.WORLD_BOSS_REWARDS.find { it.tier == worldBossTier }
    val worldBossGold = if (isWorldBossChecked) {
        WeeklyEtcRewards.calculateWorldBossGold(worldBossTier, prices)
    } else 0



    val customEnergy = customEnergyStr.toIntOrNull() ?: 0
    val totalLifeStones = if (customEnergy > 0) {
        (customEnergy * 0.2).toInt()
    } else {
        lifeDays * WeeklyEtcRewards.LIFE_STONES_PER_4000_ENERGY
    }

    val bundles = totalLifeStones / 100.0
    val feePerBundle = if (rawStonePrice <= 1) 0.0 else ceil(rawStonePrice * 0.05)
    val directSaleGold = (bundles * (rawStonePrice - feePerBundle)).toInt()

    val lifeGold = if (salesMode == "직접") {
        directSaleGold
    } else {
        selectedRecipeResult?.let { result ->
            val recipe = result.recipe
            val batches = totalLifeStones.toDouble() / recipe.stonesNeeded.toDouble()
            val subItemCost = if (recipe.subItemName != null && recipe.subItemCount > 0) {
                (prices[recipe.subItemName]?.price ?: 0) * recipe.subItemCount
            } else 0
            val actualGoldSpentPerBatch =
                subItemCost + (recipe.baseFee * (1.0 - feeReduction / 100.0))
            batches * (result.expectedYield * result.netSellingPrice - actualGoldSpentPerBatch)
        } ?: 0.0
    }.toInt()

    val activeGoldColor = Color(0xFFFFD54F)
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = activeGoldColor,
        unfocusedBorderColor = Color.Gray,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = activeGoldColor,
        unfocusedLabelColor = Color.LightGray,
        cursorColor = activeGoldColor
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. 상단 시세 바 (경과 시간 + 현재 기준 단가 + 새로고침 버튼)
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
                            text = "· ${formatElapsedTime(updatedAt)}",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "1레벨 보석 ${gemPrice.formatWithCommas()}G  |  결정(${bundleCount}개) ${rawStonePrice.formatWithCommas()}G",
                        fontSize = 12.sp,
                        color = activeGoldColor,
                        fontWeight = FontWeight.Medium
                    )
                }

                FilledTonalButton(
                    onClick = {
                        scope.launch {
                            isRefreshing = true
                            try {
                                val fetched = APIRemote.fetchMarketPrices()
                                if (fetched.isNotEmpty()) {
                                    storage.savePrices(fetched)
                                    prices = fetched
                                    updatedAt = storage.getUpdatedAt()
                                }
                            } catch (_: Exception) {
                            }
                            isRefreshing = false
                        }
                    },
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
                    }
                }
            }
        }

        // 2. 가디언 프론티어 (슬림 1줄 카드)
        CompactStepperCard(
            title = "가디언 프론티어",
            subtitle = "1레벨 보석 ${guardianGems}개",
            gold = guardianGold,
            valueText = "${guardianStage}단계",
            onDecrease = { if (viewModel.guardianStage > 0) viewModel.guardianStage-- },
            onIncrease = { if (viewModel.guardianStage < 15) viewModel.guardianStage++ }
        )

        // 3. 모험의 섬 (슬림 1줄 카드)
        CompactStepperCard(
            title = "모험의 섬",
            subtitle = "1레벨 보석 ${adventureGems}개",
            gold = adventureGold,
            valueText = "${adventureDays}일",
            onDecrease = { if (viewModel.adventureDays > 0) viewModel.adventureDays-- },
            onIncrease = { if (viewModel.adventureDays < 7) viewModel.adventureDays++ }
        )

        // 월드보스 카드
// 월드보스 카드 (단계 스테퍼 + 주간 1회 체크박스)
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
                        modifier = Modifier.clickable { viewModel.isWorldBossChecked = !isWorldBossChecked }
                    ) {
                        Column {
                            Text(
                                text = "월드보스",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isWorldBossChecked) Color.White else Color.Gray
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GoldImage(gold = worldBossGold, isBound = false, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${worldBossGold.formatWithCommas()} G",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isWorldBossChecked) activeGoldColor else Color.Gray
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Checkbox(
                            checked = isWorldBossChecked,
                            onCheckedChange = { viewModel.isWorldBossChecked = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = GreenQual,
                                uncheckedColor = Color.Gray,
                                checkmarkColor = Color.White
                            ),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    CompactStepperControl(
                        valueText = "${worldBossTier}단계",
                        onDecrease = { if (viewModel.worldBossTier > 1) viewModel.worldBossTier-- },
                        onIncrease = { if (viewModel.worldBossTier < 9) viewModel.worldBossTier++ }
                    )
                }

                wbReward?.let { r ->
                    val detailText = when {
                        worldBossTier >= 8 -> "거래가능: 보석 ${r.radiantGems} · 파괴 ${r.destructionStones} · 수호 ${r.guardianStones} · 보구핵 ${r.armorCore} · 장신구핵 ${r.accessoryCore}"
                        worldBossTier >= 4 -> "거래가능: 보석 ${r.radiantGems} · 파괴 ${r.destructionStones} · 수호 ${r.guardianStones} (마력핵 귀속)"
                        else -> "거래가능: 보석 ${r.radiantGems} (파괴·수호·마력핵 귀속)"
                    }
                    Text(
                        text = detailText,
                        fontSize = 11.sp,
                        color = if (isWorldBossChecked) Color.LightGray else Color.Gray,
                        maxLines = 1
                    )
                }
            }
        }


        // 4. 생활 (생명의 기운) 카드
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = LightGrayBG
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 헤더: 타이틀 + 일수 컴팩트 스테퍼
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
                        onDecrease = { if (viewModel.lifeDays > 0) viewModel.lifeDays-- },
                        onIncrease = { if (viewModel.lifeDays < 7) viewModel.lifeDays++ }
                    )
                }
// 직접 생기 입력칸 (심플한 1줄)
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = customEnergyStr,
                    onValueChange = {
                        viewModel.customEnergyStr = it.filter { ch -> ch.isDigit() }
                    },
                    label = { Text("생기 직접 입력 (미입력 시 일수 적용)", fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(8.dp)
                )
// 판매 방식 세그먼트 토글 (직접 판매 vs 제작 판매)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1A1D24))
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
                                .clickable { viewModel.salesMode = mode }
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
// 제작 판매 선택 시 옵션 버튼 2개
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
                            onClick = { showEstateDialog = true }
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
                            border = BorderStroke(1.dp, activeGoldColor),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            onClick = { showCraftDialog = true }
                        ) {
                            Text(
                                text = selectedRecipeResult?.recipe?.name ?: "제작 아이템 선택 ▾",
                                fontSize = 12.sp,
                                color = activeGoldColor,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
// 생활 예상 수익 하이라이트 바
                val diffGold = lifeGold - directSaleGold
                val diffText = when {
                    salesMode != "제작" || selectedRecipeResult == null -> ""
                    diffGold >= 0 -> " (직접 대비 +${diffGold.formatWithCommas()}G)"
                    else -> " (직접 대비 ${diffGold.formatWithCommas()}G)"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1A1D24))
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
// 5. 계산된 수익 일괄 반영 버튼
        val totalCalculatedTradeable = guardianGold + adventureGold + worldBossGold + maxOf(0, lifeGold)

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenQual),
            onClick = {
                viewModel.plusGold = totalCalculatedTradeable.toString()
                viewModel.calcETCGold()
                onDone()
            }
        ) {
            Text(
                text = "위 수익 합계(${totalCalculatedTradeable.formatWithCommas()} G) 유통 추가에 반영",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
// 6. 직접 입력 카드 (유통 / 귀속 분리)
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
                        value = viewModel.plusGold,
                        onValueChange = { viewModel.plusGoldValue(it); onDone() },
                        label = { Text("유통 추가(+)", fontSize = 12.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = viewModel.minusGold,
                        onValueChange = { viewModel.minusGoldValue(it); onDone() },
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
                        value = viewModel.boundPlusGold,
                        onValueChange = { viewModel.boundPlusGoldValue(it); onDone() },
                        label = { Text("귀속 추가(+)", fontSize = 12.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = viewModel.boundMinusGold,
                        onValueChange = { viewModel.boundMinusGoldValue(it); onDone() },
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
// 영지 효과 설정 다이얼로그
    if (showEstateDialog) {
        AlertDialog(
            onDismissRequest = { showEstateDialog = false },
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
                    feeReduction = tempFeeReduction.toFloatOrNull() ?: 0f
                    greatSuccess = tempGreatSuccess.toFloatOrNull() ?: 0f
                    storage.saveEstateEffects(feeReduction, greatSuccess)
                    showEstateDialog = false
                }) {
                    Text("저장", color = GreenQual, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEstateDialog = false }) {
                    Text("취소", color = Color.LightGray)
                }
            }
        )
    }
// 제작 아이템 선택 팝업
    // 제작 아이템 선택 팝업 (커스텀 Dialog로 타이틀 & 닫기 버튼 개선)
    if (showCraftDialog) {
        val essentialItems = profitResults.filter { it.recipe.isEssential }
        val recommendedItems = profitResults.filter { !it.recipe.isEssential }

        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showCraftDialog = false }
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                shape = RoundedCornerShape(16.dp),
                color = LightGrayBG,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // 1. 커스텀 타이틀 헤더 (좌측 타이틀 + 우측 X 닫기 버튼)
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
                            onClick = { showCraftDialog = false },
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

                    // 2. 스크롤 가능한 아이템 리스트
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
                            color = Color(0xFFFFD54F),
                            modifier = Modifier.padding(start = 2.dp)
                        )
                        essentialItems.forEach { res ->
                            CraftItemRow(
                                res = res,
                                isSelected = viewModel.selectedRecipeName == res.recipe.name,
                                onClick = {
                                    viewModel.selectedRecipeName = res.recipe.name
                                    showCraftDialog = false
                                }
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
                                    isSelected = viewModel.selectedRecipeName == res.recipe.name,
                                    onClick = {
                                        viewModel.selectedRecipeName = res.recipe.name
                                        showCraftDialog = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. 하단 풀사이즈 닫기 버튼
                    Button(
                        onClick = { showCraftDialog = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF252A34),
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
        color = if (isSelected) GreenQual.copy(alpha = 0.18f) else Color(0xFF1A1D24)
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
                // 아이템 아이콘 박스
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF252A34)),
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

            // 원가이익률 알약 배지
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
                        color = Color(0xFFFFD54F)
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
            .background(Color(0xFF1A1D24))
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

private fun formatElapsedTime(updatedAt: Long): String {
    if (updatedAt == 0L) return "시세 정보 없음"
    val diffSec = (System.currentTimeMillis() - updatedAt) / 1000
    return when {
        diffSec < 60 -> "방금 전 시세"
        diffSec < 3600 -> "${diffSec / 60}분 전 시세"
        diffSec < 86400 -> "${diffSec / 3600}시간 전 시세"
        else -> "${diffSec / 86400}일 전 시세"
    }
}
