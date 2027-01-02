package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.raidContents

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.hongmyeoun.goldcalc.R
import com.hongmyeoun.goldcalc.model.constants.Labels
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.RaidCard
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.RaidCheckBox
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.RaidCheckLists
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase.TwoPhase
import com.hongmyeoun.goldcalc.viewModel.homework.AbyssDungeonVM
import com.hongmyeoun.goldcalc.viewModel.homework.EventRaidVM
import com.hongmyeoun.goldcalc.viewModel.homework.ShadowRaidVM

@Composable
fun AbyssDungeon(viewModel: AbyssDungeonVM, sdVM: ShadowRaidVM, eventVM: EventRaidVM) {
    val cathedral = viewModel.cathedral

    var cathedralRotated by remember { mutableStateOf(false) }

    val cathedralRotaR by animateFloatAsState(
        targetValue = if (cathedralRotated) 180f else 0f,
        animationSpec = tween(500),
        label = Labels.Animation.ROTATION
    )

    RaidCheckLists(maxItem = 2) { modifier ->
        RaidCheckBox(
            name = Raid.Name.CATHEDRAL,
            modifier = modifier,
            checked = viewModel.cathedralCheck,
            onCheckedChange = { viewModel.onCathedralCheck(sdVM, eventVM) }
        )
    }

    if (viewModel.cathedralCheck) {
        RaidCard(
            bossImg = R.drawable.abyss_dungeon_cathedral,
            raidName = cathedral.name,
            isCompanionMode = cathedral.isCompanionMode,
            difficultySummary = if (cathedral.onePhase.level == cathedral.twoPhase.level) cathedral.onePhase.level else "${cathedral.onePhase.level}/${cathedral.twoPhase.level}",
            tradeableTotal = cathedral.tradeableGold,
            boundTotal = cathedral.boundGold,
            isGoldCheck = cathedral.isGoldCheck,
            isRotated = cathedralRotated,
            rotaR = cathedralRotaR,
            onClick = { cathedralRotated = !cathedralRotated },
            phaseCard = {
                TwoPhase(
                    rotaR = cathedralRotaR,

                    name = cathedral.name,
                    raidBossImg = R.drawable.logo_cathedral,
                    tradeableTotal = cathedral.tradeableGold,
                    boundTotal = cathedral.boundGold,
                    isCompanionMode = cathedral.isCompanionMode,
                    onCompanionModeClicked = {
                        cathedral.onCompanionModeToggle()
                        viewModel.sumGold()
                    },
                    isGoldCheck = cathedral.isGoldCheck,
                    onGoldCheckChanged = { viewModel.onCathedralGoldCheckChanged(it, sdVM, eventVM) },

                    phaseOneLevel = cathedral.onePhase.level,
                    phaseOneTradeable = cathedral.onePhase.tradeableGold,
                    phaseOneBound = cathedral.onePhase.boundGold,
                    phaseOneSMC = cathedral.onePhase.seeMoreCheck,
                    phaseOneCC = cathedral.onePhase.clearCheck,
                    phaseOneBoundSeeMore = cathedral.onePhase.isBoundSeeMore,
                    onOnePhaseLevelClicked = {
                        cathedral.onePhase.onLevelClicked()
                        viewModel.onPhaseChanged(sdVM, eventVM)
                        viewModel.sumGold()
                    },
                    onOnePhaseClearCheckBoxChecked = {
                        cathedral.onePhase.onClearCheckBoxClicked(it)
                        viewModel.onPhaseChanged(sdVM, eventVM)
                        viewModel.sumGold()
                    },
                    onOnePhaseSeeMoreCheckBoxChecked = {
                        cathedral.onePhase.onSeeMoreCheckBoxClicked(it)
                        viewModel.sumGold()
                    },
                    onOnePhaseBoundSeeMoreToggle = {
                        cathedral.onePhase.onBoundSeeMoreToggle()
                        viewModel.sumGold()
                    },

                    phaseTwoLevel = cathedral.twoPhase.level,
                    phaseTwoTradeable = cathedral.twoPhase.tradeableGold,
                    phaseTwoBound = cathedral.twoPhase.boundGold,
                    phaseTwoSMC = cathedral.twoPhase.seeMoreCheck,
                    phaseTwoCC = cathedral.twoPhase.clearCheck,
                    phaseTwoBoundSeeMore = cathedral.twoPhase.isBoundSeeMore,
                    onTwoPhaseLevelClicked = {
                        cathedral.twoPhase.onLevelClicked()
                        viewModel.onPhaseChanged(sdVM, eventVM)
                        viewModel.sumGold()
                    },
                    onTwoPhaseClearCheckBoxChecked = {
                        cathedral.twoPhase.onClearCheckBoxClicked(it)
                        viewModel.onPhaseChanged(sdVM, eventVM)
                        viewModel.sumGold()
                    },
                    onTwoPhaseSeeMoreCheckBoxChecked = {
                        cathedral.twoPhase.onSeeMoreCheckBoxClicked(it)
                        viewModel.sumGold()
                    },
                    onTwoPhaseBoundSeeMoreToggle = {
                        cathedral.twoPhase.onBoundSeeMoreToggle()
                        viewModel.sumGold()
                    }
                )
            }
        )
    }
}
