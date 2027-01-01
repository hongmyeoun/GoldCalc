package com.hongmyeoun.goldcalc.view.home.content

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.view.common.GoldImage
import com.hongmyeoun.goldcalc.viewModel.home.HomeVM

private val ActiveGoldColor = Color(0xFFFFD54F)

@Composable
fun ExpeditionIncomeCard(viewModel: HomeVM) {
    val setting by viewModel.expeditionSetting.collectAsState()
    val targetGold by viewModel.expeditionTargetGold.collectAsState()
    val earnedGold by viewModel.expeditionEarnedGold.collectAsState()
    val characters by viewModel.characters.collectAsState()

    val topCharacter = characters.maxByOrNull {
        it.combatPower.replace(",", "").toDoubleOrNull() ?: 0.0
    }

    if (targetGold <= 0) return

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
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
