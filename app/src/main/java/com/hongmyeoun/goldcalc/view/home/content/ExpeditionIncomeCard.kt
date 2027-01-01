package com.hongmyeoun.goldcalc.view.home.content

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.homework.WeeklyEtcRewards
import com.hongmyeoun.goldcalc.view.common.GoldImage
import com.hongmyeoun.goldcalc.viewModel.home.HomeVM

private val ActiveGoldColor = Color(0xFFFFD54F)

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ExpeditionIncomeCard(
    viewModel: HomeVM,
    isDialog: Boolean = false
) {
    val setting by viewModel.expeditionSetting.collectAsState()
    val targetGold by viewModel.expeditionTargetGold.collectAsState()
    val earnedGold by viewModel.expeditionEarnedGold.collectAsState()
    val characters by viewModel.characters.collectAsState()

    val topCharacter = characters.maxByOrNull {
        it.combatPower.replace(",", "").toDoubleOrNull() ?: 0.0
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (isDialog) 0.dp else 4.dp, vertical = if (isDialog) 0.dp else 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF1A1D24),
        border = BorderStroke(1.dp, ActiveGoldColor.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isDialog) {
                // 팝업 다이얼로그 모드: 2단 분리 헤더
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "원정대 주간 수입",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = viewModel.priceElapsedText,
                                fontSize = 11.sp,
                                color = Color.LightGray
                            )
                        }
                        IconButton(
                            onClick = { viewModel.refreshMarketPrices() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            if (viewModel.isRefreshingPrices) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = ActiveGoldColor,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "시세 새로고침",
                                    tint = ActiveGoldColor,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = "${earnedGold.formatWithCommas()}G / ${targetGold.formatWithCommas()}G",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ActiveGoldColor,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        GoldImage(gold = earnedGold, modifier = Modifier.size(18.dp))
                    }
                }
            } else {
                // 기본 홈 리스트 모드: 1단 헤더
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "원정대 주간 수입",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = viewModel.priceElapsedText,
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                        IconButton(
                            onClick = { viewModel.refreshMarketPrices() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            if (viewModel.isRefreshingPrices) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = ActiveGoldColor,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "시세 새로고침",
                                    tint = ActiveGoldColor,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${earnedGold.formatWithCommas()}G / ${targetGold.formatWithCommas()}G",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ActiveGoldColor
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        GoldImage(gold = earnedGold, modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (targetGold <= 0) {
                Text(
                    text = "설정된 원정대 목표가 없습니다. ETC 탭에서 모험의 섬·월드보스·생활 목표를 설정해주세요.",
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                if (isDialog) {
                    // 팝업 다이얼로그 모드: 세로 리스트(1열씩 3줄) 배치
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (setting.adventureDays > 0) {
                            val isClearedAll = setting.clearedAdventureDays == setting.adventureDays
                            ExpeditionDialogChip(
                                title = "모험의 섬",
                                subText = "1레벨 보석 ${setting.adventureDays * WeeklyEtcRewards.ADVENTURE_ISLAND_GEMS_PER_DAY}개 보상",
                                statusText = "${setting.clearedAdventureDays}/${setting.adventureDays}일",
                                isCleared = isClearedAll,
                                onClick = { viewModel.onExpeditionAdventureClick() }
                            )
                        }

                        if (setting.isWorldBossChecked) {
                            val wbStatus = if (setting.isWorldBossCleared) "완료" else "미완료"
                            val subText = if (topCharacter != null) "기준: ${topCharacter.name} (${setting.worldBossTier}단계)" else "${setting.worldBossTier}단계"
                            ExpeditionDialogChip(
                                title = "월드보스",
                                subText = subText,
                                statusText = wbStatus,
                                isCleared = setting.isWorldBossCleared,
                                onClick = { viewModel.onExpeditionWorldBossClick() }
                            )
                        }

                        val customEnergy = setting.customEnergyStr.toIntOrNull() ?: 0
                        if (customEnergy > 0 || setting.lifeDays > 0) {
                            val statusText = if (customEnergy > 0) {
                                if (setting.isCustomLifeCleared) "완료" else "미완료"
                            } else {
                                "${setting.clearedLifeDays}/${setting.lifeDays}일"
                            }
                            val subText = if (customEnergy > 0) {
                                "생기 직접 입력 (${customEnergy.formatWithCommas()}생기)"
                            } else {
                                val consumed = setting.clearedLifeDays * 4000
                                val total = setting.lifeDays * 4000
                                "소모 생기: ${consumed.formatWithCommas()} / ${total.formatWithCommas()}"
                            }
                            val isCleared = if (customEnergy > 0) setting.isCustomLifeCleared else (setting.clearedLifeDays == setting.lifeDays)
                            ExpeditionDialogChip(
                                title = "생활",
                                subText = subText,
                                statusText = statusText,
                                isCleared = isCleared,
                                onClick = { viewModel.onExpeditionLifeClick() }
                            )
                        }
                    }
                } else {
                    // 기본 홈 리스트 모드: 가로 칩 Row 배치
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 1. 모험의 섬 (adventureDays > 0)
                        if (setting.adventureDays > 0) {
                            val isClearedAll = setting.clearedAdventureDays == setting.adventureDays
                            ExpeditionChip(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                title = "모험의 섬",
                                statusText = "${setting.clearedAdventureDays}/${setting.adventureDays}일",
                                isCleared = isClearedAll,
                                onClick = { viewModel.onExpeditionAdventureClick() }
                            )
                        }

                        // 2. 월드보스 (isWorldBossChecked)
                        if (setting.isWorldBossChecked) {
                            val wbStatus = if (setting.isWorldBossCleared) "완료" else "미완료"
                            val subText = if (topCharacter != null) "기준: ${topCharacter.name} (${setting.worldBossTier}단계)" else "${setting.worldBossTier}단계"
                            ExpeditionChip(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                title = "월드보스",
                                statusText = "$wbStatus\n$subText",
                                isCleared = setting.isWorldBossCleared,
                                onClick = { viewModel.onExpeditionWorldBossClick() }
                            )
                        }

                        // 3. 생활 (lifeDays > 0 또는 customEnergyStr > 0)
                        val customEnergy = setting.customEnergyStr.toIntOrNull() ?: 0
                        if (customEnergy > 0 || setting.lifeDays > 0) {
                            val statusText = if (customEnergy > 0) {
                                val clearStr = if (setting.isCustomLifeCleared) "완료" else "미완료"
                                "$clearStr\n(${customEnergy.formatWithCommas()}생기)"
                            } else {
                                val consumed = setting.clearedLifeDays * 4000
                                val total = setting.lifeDays * 4000
                                "${setting.clearedLifeDays}/${setting.lifeDays}일\n(${consumed.formatWithCommas()}/${total.formatWithCommas()}생기)"
                            }
                            val isCleared = if (customEnergy > 0) setting.isCustomLifeCleared else (setting.clearedLifeDays == setting.lifeDays)
                            ExpeditionChip(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                title = "생활",
                                statusText = statusText,
                                isCleared = isCleared,
                                onClick = { viewModel.onExpeditionLifeClick() }
                            )
                        }
                    }
                }

                // 영지 제작 모드이고 레시피가 선택된 경우 하단 제작 아이템 요약 노출
                if (setting.salesMode != "직접" && setting.selectedRecipeName != null) {
                    val customEnergy = setting.customEnergyStr.toIntOrNull() ?: 0
                    val stones = if (customEnergy > 0) {
                        (customEnergy * 0.2).toInt()
                    } else {
                        setting.lifeDays * WeeklyEtcRewards.LIFE_STONES_PER_4000_ENERGY
                    }
                    val recipe = WeeklyEtcRewards.DEFAULT_RECIPES.find { it.name == setting.selectedRecipeName }
                    val greatSuccess = viewModel.marketPriceStorage.getGreatSuccess()
                    val greatSuccessRate = 0.05 + (greatSuccess / 100.0)
                    val expectedYield = if (recipe != null && recipe.stonesNeeded > 0) {
                        val batches = stones.toDouble() / recipe.stonesNeeded.toDouble()
                        (batches * recipe.bundleCount * (1.0 + greatSuccessRate)).toInt()
                    } else 0
                    val recipeIcon = viewModel.marketPriceStorage.loadPrices()[setting.selectedRecipeName]?.icon

                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF252A34),
                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (!recipeIcon.isNullOrEmpty()) {
                                    GlideImage(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        contentScale = ContentScale.Crop,
                                        model = recipeIcon,
                                        contentDescription = setting.selectedRecipeName
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.DarkGray)
                                    )
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = ActiveGoldColor.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "영지 제작",
                                            fontSize = 9.sp,
                                            color = ActiveGoldColor,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                    Text(
                                        text = setting.selectedRecipeName ?: "",
                                        fontSize = 12.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Text(
                                text = "총 ${expectedYield.formatWithCommas()}개",
                                fontSize = 13.sp,
                                color = ActiveGoldColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpeditionDialogChip(
    title: String,
    subText: String?,
    statusText: String,
    isCleared: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isCleared) ActiveGoldColor.copy(alpha = 0.2f) else Color(0xFF252A34)
    val borderColor = if (isCleared) ActiveGoldColor else Color.Gray.copy(alpha = 0.4f)
    val textColor = if (isCleared) ActiveGoldColor else Color.LightGray

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                if (!subText.isNullOrEmpty()) {
                    Text(
                        text = subText,
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (isCleared) ActiveGoldColor.copy(alpha = 0.3f) else Color(0xFF1A1D24),
                border = BorderStroke(1.dp, if (isCleared) ActiveGoldColor else Color.Gray.copy(alpha = 0.3f))
            ) {
                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpeditionChip(
    modifier: Modifier,
    title: String,
    statusText: String,
    isCleared: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isCleared) ActiveGoldColor.copy(alpha = 0.2f) else Color(0xFF252A34)
    val borderColor = if (isCleared) ActiveGoldColor else Color.Gray.copy(alpha = 0.4f)
    val textColor = if (isCleared) ActiveGoldColor else Color.LightGray

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = statusText,
                fontSize = 10.sp,
                color = textColor,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
