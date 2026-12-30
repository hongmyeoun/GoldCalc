package com.hongmyeoun.goldcalc.view.homework.bottomBar

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.constants.viewConst.Homework
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase.GoldImage
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.homework.AbyssDungeonVM
import com.hongmyeoun.goldcalc.viewModel.homework.EventRaidVM
import com.hongmyeoun.goldcalc.viewModel.homework.HomeworkVM
import com.hongmyeoun.goldcalc.viewModel.homework.ShadowRaidVM

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun Summary(
    viewModel: HomeworkVM,
    adVM: AbyssDungeonVM,
    sdVM: ShadowRaidVM,
    eventVM: EventRaidVM,
    navController: NavHostController
) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val maxColumnHeight = (screenHeight * 0.80f)

    val character by viewModel.character.collectAsState()

    ModalBottomSheet(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = maxColumnHeight),
        onDismissRequest = { viewModel.close() },
        containerColor = LightGrayBG,
        dragHandle = {
            DragDerivationIcon()
        }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .heightIn(max = maxColumnHeight)
                    .wrapContentHeight()
                    .verticalScroll(rememberScrollState())
            ) {
                if (adVM.cathedralCheck) {
                    Script(adVM)
                }

                if (sdVM.sercaCheck || sdVM.belgardinCheck) {
                    Script(sdVM)
                }

                if (eventVM.eventCheck) {
                    Script(eventVM)
                }

                if ((viewModel.plusGold.toIntOrNull() ?: 0) > 0) {
                    Script(viewModel)
                }

                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                    BottomBarTexts(
                        character = character,
                        viewModel = viewModel,
                        navController = navController,
                        onDoneClicked = {
                            viewModel.close()
                            viewModel.onDoneClick(adVM, sdVM ,eventVM)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun Script(adVM: AbyssDungeonVM) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
    ) {
        RaidTitle(title = Raid.Name.ABYSS_DUNGEON, totalGold = adVM.totalGold)
        Divider()

        Row(
            modifier = Modifier.padding(if (adVM.cathedralCheck) 16.dp else 0.dp)
        ) {
            val cathedral = adVM.cathedral
            PhaseInfo(
                isCheck = adVM.cathedralCheck,
                isCompanionMode = cathedral.isCompanionMode,
                modifier = Modifier.weight(1f),
                raidName = Raid.Name.CATHEDRAL,
                phaseInfo = {
                    PhaseDetailRow(
                        phaseTitle = Homework.PHASE_ONE,
                        level = cathedral.onePhase.level,
                        tradeableGold = cathedral.onePhase.tradeableGold,
                        boundGold = cathedral.onePhase.boundGold,
                        totalGold = cathedral.onePhase.totalGold,
                        isCompanionMode = cathedral.isCompanionMode
                    )
                    PhaseDetailRow(
                        phaseTitle = Homework.PHASE_TWO,
                        level = cathedral.onePhase.level,
                        tradeableGold = cathedral.onePhase.tradeableGold,
                        boundGold = cathedral.onePhase.boundGold,
                        totalGold = cathedral.onePhase.totalGold,
                        isCompanionMode = cathedral.isCompanionMode
                    )
                }
            )
        }
    }
}

@Composable
private fun Script(sdVM: ShadowRaidVM) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
    ) {
        RaidTitle(title = Raid.Name.SHADOW_RAID, totalGold = sdVM.totalGold)
        Divider()

        Row(
            modifier = Modifier.padding(if (sdVM.sercaCheck || sdVM.belgardinCheck) 16.dp else 0.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp) // 세르카와 벨가르딘 사이 여백 추가
        ) {
            val serca = sdVM.serca
            PhaseInfo(
                isCheck = sdVM.sercaCheck,
                isCompanionMode = serca.isCompanionMode,
                modifier = Modifier.weight(1f),
                raidName = Raid.Name.SERCA,
                phaseInfo = {
                    PhaseDetailRow(
                        phaseTitle = Homework.PHASE_ONE,
                        level = serca.onePhase.level,
                        tradeableGold = serca.onePhase.tradeableGold,
                        boundGold = serca.onePhase.boundGold,
                        totalGold = serca.onePhase.totalGold,
                        isCompanionMode = serca.isCompanionMode
                    )
                    PhaseDetailRow(
                        phaseTitle = Homework.PHASE_TWO,
                        level = serca.twoPhase.level,
                        tradeableGold = serca.twoPhase.tradeableGold,
                        boundGold = serca.twoPhase.boundGold,
                        totalGold = serca.twoPhase.totalGold,
                        isCompanionMode = serca.isCompanionMode
                    )
                }
            )

            val belgardin = sdVM.belgardin
            PhaseInfo(
                isCheck = sdVM.belgardinCheck,
                isCompanionMode = belgardin.isCompanionMode,
                modifier = Modifier.weight(1f),
                raidName = Raid.Name.BELGARDIN,
                phaseInfo = {
                    PhaseDetailRow(
                        phaseTitle = Homework.PHASE_ONE,
                        level = belgardin.onePhase.level,
                        tradeableGold = belgardin.onePhase.tradeableGold,
                        boundGold = belgardin.onePhase.boundGold,
                        totalGold = belgardin.onePhase.totalGold,
                        isCompanionMode = belgardin.isCompanionMode
                    )
                    PhaseDetailRow(
                        phaseTitle = Homework.PHASE_TWO,
                        level = belgardin.twoPhase.level,
                        tradeableGold = belgardin.twoPhase.tradeableGold,
                        boundGold = belgardin.twoPhase.boundGold,
                        totalGold = belgardin.twoPhase.totalGold,
                        isCompanionMode = belgardin.isCompanionMode
                    )
                }
            )
        }
    }
}

@Composable
private fun Script(eventVM: EventRaidVM) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
    ) {
        RaidTitle(title = Raid.Name.EVENT_RAID, totalGold = eventVM.totalGold)
        Divider()

        Row(
            modifier = Modifier.padding(if (eventVM.eventCheck) 16.dp else 0.dp)
        ) {
            val event = eventVM.event
            PhaseInfo(
                isCheck = eventVM.eventCheck,
                isCompanionMode = event.isCompanionMode,
                modifier = Modifier.weight(1f),
                raidName = Raid.Name.EVENT_RAID,
                phaseInfo = {
                    PhaseDetailRow(
                        phaseTitle = Homework.PHASE_ONE,
                        level = event.onePhase.level,
                        tradeableGold = event.onePhase.tradeableGold,
                        boundGold = event.onePhase.boundGold,
                        totalGold = event.onePhase.totalGold,
                        isCompanionMode = event.isCompanionMode
                    )
                }
            )
        }
    }
}

@Composable
private fun PhaseInfo(
    isCheck: Boolean,
    isCompanionMode: Boolean,
    modifier: Modifier,
    raidName: String,
    phaseInfo: @Composable () -> Unit
) {
    if (isCheck) {
        val modeText = if (isCompanionMode) "동료모드" else "파티모드"
        Column(modifier = modifier) {
            Text(
                text = "$raidName($modeText)",
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))

            phaseInfo()
        }
    }
}


@Composable
private fun Script(viewModel: HomeworkVM) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
    ) {
        RaidTitle(title = Raid.Name.ETC, totalGold = viewModel.etcGold)
        Divider()

        Row(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    ) {
                        append("추가골드")
                    }
                    withStyle(
                        style = SpanStyle(
                            color = Color.White
                        )
                    ) {
                        append("   ${viewModel.plusGold.formatWithCommas()} G")
                    }
                },
                modifier = Modifier.weight(1f)
            )
            Text(
                buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    ) {
                        append("사용골드")
                    }
                    withStyle(
                        style = SpanStyle(
                            color = Color.White
                        )
                    ) {
                        append("   ${viewModel.minusGold.formatWithCommas()} G")
                    }
                },
                modifier = Modifier.weight(1f)
            )

        }
    }
}

@Composable
private fun RaidTitle(title: String, totalGold: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = titleTextStyle(fontSize = 16.sp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = "${totalGold.formatWithCommas()} G",
            style = titleTextStyle(fontSize = 16.sp)
        )
    }
}

// 1. 관문별 가시성을 높인 전용 컴포저블 추가
@Composable
private fun PhaseDetailRow(
    phaseTitle: String,
    level: String,
    tradeableGold: Int,
    boundGold: Int,
    totalGold: Int,
    isCompanionMode: Boolean
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        // 관문 + 난이도 소제목
        Text(
            text = "$phaseTitle $level",
            fontSize = 13.sp,
            color = Color.LightGray
        )
        Spacer(modifier = Modifier.height(2.dp))

        when {
            totalGold == 0 -> {
                GoldAmountLine(gold = 0, isBound = false)
            }
            isCompanionMode || (tradeableGold == 0 && boundGold > 0) -> {
                GoldAmountLine(gold = totalGold, isBound = true)
            }
            boundGold == 0 -> {
                GoldAmountLine(gold = tradeableGold, isBound = false)
            }
            else -> {
                // 유통/귀속이 모두 있을 때는 각 줄에 명확히 분리 표기
                GoldAmountLine(gold = tradeableGold, isBound = false)
                Spacer(modifier = Modifier.height(2.dp))
                GoldAmountLine(gold = boundGold, isBound = true)
            }
        }
    }
}

@Composable
private fun GoldAmountLine(gold: Int, isBound: Boolean) {
    Row(
        modifier = Modifier.padding(start = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GoldImage(
            gold = gold,
            isBound = isBound,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (isBound) "${gold.formatWithCommas()} G (귀속)" else "${gold.formatWithCommas()} G",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (isBound) Color(0xFFFFD54F) else Color.White // 귀속 골드는 은은한 골드톤으로 시각적 구분
        )
    }
}



private fun formatPhaseGold(
    tradeableGold: Int,
    boundGold: Int,
    totalGold: Int,
    isCompanionMode: Boolean
): String {
    return when {
        totalGold == 0 -> "0 G"
        isCompanionMode || (tradeableGold == 0 && boundGold > 0) -> {
            "${totalGold.formatWithCommas()} G(귀속)"
        }
        boundGold == 0 -> {
            "${tradeableGold.formatWithCommas()} G"
        }
        else -> {
            "${tradeableGold.formatWithCommas()} G / ${boundGold.formatWithCommas()} G(귀속)"
        }
    }
}
