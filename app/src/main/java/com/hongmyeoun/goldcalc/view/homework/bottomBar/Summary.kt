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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.constants.viewConst.Homework
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.common.GoldImage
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

                if (Raid.IS_EVENT_RAID_OPEN && eventVM.eventCheck) {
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
                        isCompanionMode = cathedral.isCompanionMode,
                        isGoldCheck = cathedral.isGoldCheck
                    )
                    PhaseDetailRow(
                        phaseTitle = Homework.PHASE_TWO,
                        level = cathedral.twoPhase.level,
                        tradeableGold = cathedral.twoPhase.tradeableGold,
                        boundGold = cathedral.twoPhase.boundGold,
                        totalGold = cathedral.twoPhase.totalGold,
                        isCompanionMode = cathedral.isCompanionMode,
                        isGoldCheck = cathedral.isGoldCheck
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
            horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                        isCompanionMode = serca.isCompanionMode,
                        isGoldCheck = serca.isGoldCheck
                    )
                    PhaseDetailRow(
                        phaseTitle = Homework.PHASE_TWO,
                        level = serca.twoPhase.level,
                        tradeableGold = serca.twoPhase.tradeableGold,
                        boundGold = serca.twoPhase.boundGold,
                        totalGold = serca.twoPhase.totalGold,
                        isCompanionMode = serca.isCompanionMode,
                        isGoldCheck = serca.isGoldCheck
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
                        isCompanionMode = belgardin.isCompanionMode,
                        isGoldCheck = belgardin.isGoldCheck
                    )
                    PhaseDetailRow(
                        phaseTitle = Homework.PHASE_TWO,
                        level = belgardin.twoPhase.level,
                        tradeableGold = belgardin.twoPhase.tradeableGold,
                        boundGold = belgardin.twoPhase.boundGold,
                        totalGold = belgardin.twoPhase.totalGold,
                        isCompanionMode = belgardin.isCompanionMode,
                        isGoldCheck = belgardin.isGoldCheck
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
                        isCompanionMode = event.isCompanionMode,
                        isGoldCheck = event.isGoldCheck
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

@Composable
private fun PhaseDetailRow(
    phaseTitle: String,
    level: String,
    tradeableGold: Int,
    boundGold: Int,
    totalGold: Int,
    isCompanionMode: Boolean,
    isGoldCheck: Boolean = true
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = "$phaseTitle $level",
            fontSize = 13.sp,
            color = Color.LightGray
        )
        Spacer(modifier = Modifier.height(2.dp))

        when {
            totalGold == 0 -> {
                GoldAmountLine(gold = 0, isBound = false, isGoldCheck = isGoldCheck)
            }
            isCompanionMode || (tradeableGold == 0 && boundGold > 0) -> {
                GoldAmountLine(gold = totalGold, isBound = true, isGoldCheck = isGoldCheck)
            }
            boundGold == 0 -> {
                GoldAmountLine(gold = tradeableGold, isBound = false, isGoldCheck = isGoldCheck)
            }
            else -> {
                GoldAmountLine(gold = tradeableGold, isBound = false, isGoldCheck = isGoldCheck)
                Spacer(modifier = Modifier.height(2.dp))
                GoldAmountLine(gold = boundGold, isBound = true, isGoldCheck = isGoldCheck)
            }
        }
    }
}

@Composable
private fun GoldAmountLine(gold: Int, isBound: Boolean, isGoldCheck: Boolean = true) {
    val textColor = if (!isGoldCheck) {
        Color.Red
    } else if (isBound) {
        Color(0xFFFFD54F)
    } else {
        Color.White
    }

    val style = if (!isGoldCheck) {
        TextStyle(
            color = textColor,
            textDecoration = TextDecoration.LineThrough,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    } else {
        TextStyle(
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }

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
            style = style
        )
    }
}
