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
            PhaseInfo(
                isCheck = adVM.cathedralCheck,
                modifier = Modifier.weight(1f),
                raidName = Raid.Name.CATHEDRAL,
                phaseInfo = {
                    Text(
                        text = "${Homework.PHASE_ONE} ${adVM.cathedral.onePhase.level} : ${adVM.cathedral.onePhase.totalGold.formatWithCommas()} G",
                        color = Color.White
                    )
                    Text(
                        text = "${Homework.PHASE_TWO} ${adVM.cathedral.twoPhase.level} : ${adVM.cathedral.twoPhase.totalGold.formatWithCommas()} G",
                        color = Color.White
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
            modifier = Modifier.padding(if (sdVM.sercaCheck || sdVM.belgardinCheck) 16.dp else 0.dp)
        ) {
            PhaseInfo(
                isCheck = sdVM.sercaCheck,
                modifier = Modifier.weight(1f),
                raidName = Raid.Name.SERCA,
                phaseInfo = {
                    Text(text = "${Homework.PHASE_ONE} ${sdVM.serca.onePhase.level} : ${sdVM.serca.onePhase.totalGold.formatWithCommas()} G", color = Color.White)
                    Text(text = "${Homework.PHASE_TWO} ${sdVM.serca.twoPhase.level} : ${sdVM.serca.twoPhase.totalGold.formatWithCommas()} G", color = Color.White)
                }
            )
            PhaseInfo(
                isCheck = sdVM.belgardinCheck,
                modifier = Modifier.weight(1f),
                raidName = Raid.Name.BELGARDIN,
                phaseInfo = {
                    Text(text = "${Homework.PHASE_ONE} ${sdVM.belgardin.onePhase.level} : ${sdVM.belgardin.onePhase.totalGold.formatWithCommas()} G", color = Color.White)
                    Text(text = "${Homework.PHASE_TWO} ${sdVM.belgardin.twoPhase.level} : ${sdVM.belgardin.twoPhase.totalGold.formatWithCommas()} G", color = Color.White)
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
            PhaseInfo(
                isCheck = eventVM.eventCheck,
                modifier = Modifier.weight(1f),
                raidName = Raid.Name.EVENT_RAID,
                phaseInfo = {
                    Text(text = "${Homework.PHASE_ONE} ${eventVM.event.onePhase.level} : ${eventVM.event.onePhase.totalGold.formatWithCommas()} G", color = Color.White)
                }
            )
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
private fun PhaseInfo(
    isCheck: Boolean,
    modifier: Modifier,
    raidName: String,
    phaseInfo: @Composable () -> Unit
) {
    if (isCheck) {
        Column(modifier = modifier) {
            Text(
                text = raidName,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))

            phaseInfo()
        }
    }
}