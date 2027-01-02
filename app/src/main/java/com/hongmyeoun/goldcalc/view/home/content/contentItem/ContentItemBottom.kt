package com.hongmyeoun.goldcalc.view.home.content.contentItem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.R
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.home.GoldContentStateVM
import com.hongmyeoun.goldcalc.viewModel.home.HomeContentVM

data class ExtraGoldCardItem(
    val title: String,
    val amountStr: String,
    val isPositive: Boolean,
    val isCleared: Boolean,
    val onClick: () -> Unit
)

@Composable
fun HomeworkProgress(
    viewModel: HomeContentVM,
    isListView: Boolean
) {
    val character by viewModel.character.collectAsState()

    val gridCellSize = if (isListView) 2 else 1

    val eventPhases = if (Raid.IS_EVENT_RAID_OPEN) character.checkList.event.getOrNull(0)?.phases else null
    val hasEvent = eventPhases?.getOrNull(0)?.isClear == true
    val belgardinPhases = character.checkList.shadow.getOrNull(1)?.phases
    val hasBelgardin = belgardinPhases?.getOrNull(0)?.isClear == true
    val cathedralPhases = character.checkList.abyssDungeon.getOrNull(0)?.phases
    val hasCathedral = cathedralPhases?.getOrNull(0)?.isClear == true
    val sercaPhases = character.checkList.shadow.getOrNull(0)?.phases
    val hasSerca = sercaPhases?.getOrNull(0)?.isClear == true

    val raidCount = listOf(hasEvent, hasBelgardin, hasCathedral, hasSerca).count { it }
    val hasGuardian = character.etcSetting.guardianStage > 0 && character.etcSetting.isGuardianCheck

    val plus = character.plusGold.toIntOrNull() ?: 0
    val minus = character.minusGold.toIntOrNull() ?: 0
    val boundPlus = character.boundPlusGold.toIntOrNull() ?: 0
    val boundMinus = character.boundMinusGold.toIntOrNull() ?: 0

    val extraItems = mutableListOf<ExtraGoldCardItem>()
    if (plus > 0) {
        extraItems.add(ExtraGoldCardItem("유통 추가 골드", "+${plus.formatWithCommas()}G", true, character.etcSetting.isPlusGoldCleared) { viewModel.onPlusGoldToggle() })
    }
    if (minus > 0) {
        extraItems.add(ExtraGoldCardItem("유통 사용 골드", "-${minus.formatWithCommas()}G", false, character.etcSetting.isMinusGoldCleared) { viewModel.onMinusGoldToggle() })
    }
    if (boundPlus > 0) {
        extraItems.add(ExtraGoldCardItem("귀속 추가 골드", "+${boundPlus.formatWithCommas()}G", true, character.etcSetting.isBoundPlusGoldCleared) { viewModel.onBoundPlusGoldToggle() })
    }
    if (boundMinus > 0) {
        extraItems.add(ExtraGoldCardItem("귀속 사용 골드", "-${boundMinus.formatWithCommas()}G", false, character.etcSetting.isBoundMinusGoldCleared) { viewModel.onBoundMinusGoldToggle() })
    }
    val hasExtra = extraItems.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        if (raidCount > 0) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(gridCellSize), // 열당 x개의 아이템을 보여주도록 설정
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 1000.dp)
                    .wrapContentHeight(),
                userScrollEnabled = false,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (hasEvent) {
                    item {
                        val eventVM = remember { GoldContentStateVM(character.raidPhaseInfo.eventPhase) }

                        ProgressState(
                            enabled = viewModel.enabled,
                            phase = viewModel.phaseCalc(eventPhases!!),
                            raidName = Raid.Name.EVENT_RAID,
                            viewModel = eventVM,
                            isListView = isListView
                        ) { viewModel.eventGoldCalc(it) }
                    }
                }
                if (hasBelgardin) {
                    item {
                        val belgardinVM = remember { GoldContentStateVM(character.raidPhaseInfo.belgardinPhase) }
                        ProgressState(
                            enabled = viewModel.enabled,
                            phase = viewModel.phaseCalc(belgardinPhases!!),
                            raidName = Raid.Name.BELGARDIN,
                            viewModel = belgardinVM,
                            isListView = isListView
                        ) { viewModel.belgardinGoldCalc(it) }
                    }
                }
                if (hasCathedral) {
                    item {
                        val cathedarlVM = remember { GoldContentStateVM(character.raidPhaseInfo.cathedralPhase)}

                        ProgressState(
                            enabled = viewModel.enabled,
                            phase = viewModel.phaseCalc(cathedralPhases!!),
                            raidName = Raid.Name.CATHEDRAL,
                            viewModel = cathedarlVM,
                            isListView = isListView,
                        ) { viewModel.cathedralGoldCalc(it) }
                    }
                }
                if (hasSerca) {
                    item {
                        val shadowVM = remember { GoldContentStateVM(character.raidPhaseInfo.sercaPhase)}

                        ProgressState(
                            enabled = viewModel.enabled,
                            phase = viewModel.phaseCalc(sercaPhases!!),
                            raidName = Raid.Name.SERCA,
                            viewModel = shadowVM,
                            isListView = isListView,
                        ) { viewModel.sercaGoldCalc(it) }
                    }
                }
            }
        }

        if (hasGuardian) {
            if (raidCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = Color.White.copy(alpha = 0.12f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
            }

            val guardianGold = viewModel.getGuardianGold(character)
            val isCleared = character.etcSetting.isGuardianCleared

            GuardianFrontierProgress(
                enabled = viewModel.enabled,
                character = character,
                guardianGold = guardianGold,
                isCleared = isCleared
            ) {
                viewModel.onGuardianFrontierClick()
            }
        }

        if (hasExtra) {
            if (raidCount > 0 || hasGuardian) {
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = Color.White.copy(alpha = 0.12f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                extraItems.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            ExtraGoldToggleCard(
                                modifier = Modifier.weight(1f),
                                enabled = viewModel.enabled,
                                item = item
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExtraGoldToggleCard(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    item: ExtraGoldCardItem
) {
    val activeGoldColor = Color(0xFFFFD54F)
    val amountColor = if (item.isPositive) activeGoldColor else Color(0xFFFF6B6B)
    val backgroundColor = if (item.isCleared) activeGoldColor.copy(alpha = 0.2f) else Color(0xFF252A34)
    val borderColor = if (item.isCleared) activeGoldColor else Color.Gray.copy(alpha = 0.4f)
    val textColor = if (item.isCleared) activeGoldColor else Color.LightGray

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled) { item.onClick() },
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.title,
                    fontSize = 12.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = item.amountStr,
                    fontSize = 13.sp,
                    color = amountColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (item.isCleared) activeGoldColor.copy(alpha = 0.3f) else Color(0xFF1A1D24),
                border = BorderStroke(1.dp, if (item.isCleared) activeGoldColor else Color.Gray.copy(alpha = 0.3f))
            ) {
                Text(
                    text = if (item.isCleared) "완료" else "미완료",
                    fontSize = 11.sp,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun GuardianFrontierProgress(
    enabled: Boolean,
    character: Character,
    guardianGold: Int,
    isCleared: Boolean,
    onClicked: () -> Unit
) {
    val activeGoldColor = Color(0xFFFFD54F)
    val backgroundColor = if (isCleared) activeGoldColor.copy(alpha = 0.2f) else Color(0xFF252A34)
    val borderColor = if (isCleared) activeGoldColor else Color.Gray.copy(alpha = 0.4f)
    val textColor = if (isCleared) activeGoldColor else Color.LightGray

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled) {
                onClicked()
            },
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
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GlideImage(
                        model = R.drawable.guardian_frontier_icon_s,
                        contentDescription = "가디언 프론티어",
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "가디언 프론티어",
                        fontSize = 13.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color.White.copy(alpha = 0.1f),
                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = "${character.etcSetting.guardianStage}단계",
                            fontSize = 10.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = if (isCleared) {
                        "획득 골드: ${guardianGold.formatWithCommas()}G"
                    } else {
                        "예상 수익: 약 ${guardianGold.formatWithCommas()}G"
                    },
                    fontSize = 12.sp,
                    color = activeGoldColor,
                    fontWeight = FontWeight.Medium
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (isCleared) activeGoldColor.copy(alpha = 0.3f) else Color(0xFF1A1D24),
                border = BorderStroke(1.dp, if (isCleared) activeGoldColor else Color.Gray.copy(alpha = 0.3f))
            ) {
                Text(
                    text = if (isCleared) "완료" else "미완료",
                    fontSize = 12.sp,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ProgressState(
    enabled: Boolean,
    phase: Int,
    raidName: String,
    viewModel: GoldContentStateVM,
    isListView: Boolean,
    onClicked: (Int) -> Unit
) {
    val clear = viewModel.nowPhase / phase == 1

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(21f / 9f)
            .clip(shape = RoundedCornerShape(16.dp))
            .clickable(enabled = enabled) {
                onClicked(viewModel.onClicked(phase))
            }
    ) {
        GlideImage(
            modifier = Modifier
                .fillMaxSize(),
            contentScale = ContentScale.Crop,
            model = viewModel.raidImg(raidName),
            colorFilter = if (clear) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null,
            contentDescription = "보스이미지"
        )

        if (isListView) {
//            val textColor = if (raidName == Raid.Name.KAYANGEL) Color.Black else Color.White

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = raidName,
                    color = Color.White,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${viewModel.nowPhase}/${phase} 관문",
                    color = Color.White,
                    fontSize = 12.sp
                )
            }
        } else {
//            val textColor = if (raidName == Raid.Name.KAYANGEL || raidName == Raid.Name.IVORY_TOWER_LONG) Color.Black else Color.White

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = raidName,
                    style = titleTextStyle(color = Color.White, fontSize = 15.sp)
                )

                Text(
                    text = "${viewModel.nowPhase}/${phase} 관문",
                    style = titleTextStyle(color = Color.White, fontSize = 13.sp)
                )
            }
        }
    }
}
