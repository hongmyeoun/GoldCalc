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
fun Shadow(viewModel: ShadowRaidVM, adVM: AbyssDungeonVM, eventVM: EventRaidVM) {
    val serca = viewModel.serca
    val belgardin = viewModel.belgardin

    var sercaRoatated by remember { mutableStateOf(false) }
    val sercaRotaR by animateFloatAsState(
        targetValue = if (sercaRoatated) 180f else 0f,
        animationSpec = tween(500),
        label = Labels.Animation.ROTATION
    )

    var belgardinRoatated by remember { mutableStateOf(false) }
    val belgardinRotaR by animateFloatAsState(
        targetValue = if (belgardinRoatated) 180f else 0f,
        animationSpec = tween(500),
        label = Labels.Animation.ROTATION
    )

    RaidCheckLists(maxItem = 2) { modifier ->
        RaidCheckBox(
            name = Raid.Name.SERCA,
            modifier = modifier,
            checked = viewModel.sercaCheck,
            onCheckedChange = { viewModel.onSercaCheck(adVM, eventVM) }
        )

        RaidCheckBox(
            name = Raid.Name.BELGARDIN,
            modifier = modifier,
            checked = viewModel.belgardinCheck,
            onCheckedChange = { viewModel.onBelgardinCheck(adVM, eventVM) }
        )
    }

    if (viewModel.sercaCheck) {
        RaidCard(
            bossImg = R.drawable.shadow_serca,
            raidName = serca.name,
            isCompanionMode = serca.isCompanionMode,
            difficultySummary = if (serca.onePhase.level == serca.twoPhase.level) serca.onePhase.level else "${serca.onePhase.level}/${serca.twoPhase.level}",
            tradeableTotal = serca.tradeableGold,
            boundTotal = serca.boundGold,
            isGoldCheck = serca.isGoldCheck,
            isRotated = sercaRoatated,
            rotaR = sercaRotaR,
            onClick = { sercaRoatated = !sercaRoatated },
            phaseCard = {
                TwoPhase(
                    rotaR = sercaRotaR,

                    name = serca.name,
                    raidBossImg = R.drawable.logo_serca,
                    tradeableTotal = serca.tradeableGold,
                    boundTotal = serca.boundGold,
                    isCompanionMode = serca.isCompanionMode,
                    onCompanionModeClicked = {
                        serca.onCompanionModeToggle()
                        viewModel.sumGold()
                    },
                    isGoldCheck = serca.isGoldCheck,
                    onGoldCheckChanged = { viewModel.onSercaGoldCheckChanged(it, adVM, eventVM) },

                    phaseOneLevel = serca.onePhase.level,
                    phaseOneTradeable = serca.onePhase.tradeableGold,
                    phaseOneBound = serca.onePhase.boundGold,
                    phaseOneSMC = serca.onePhase.seeMoreCheck,
                    phaseOneCC = serca.onePhase.clearCheck,
                    phaseOneBoundSeeMore = serca.onePhase.isBoundSeeMore,
                    onOnePhaseLevelClicked = {
                        serca.onePhase.onLevelClicked()
                        viewModel.onSercaPhaseChanged(adVM, eventVM)
                        viewModel.sumGold()
                    },
                    onOnePhaseClearCheckBoxChecked = {
                        serca.onePhase.onClearCheckBoxClicked(it)
                        viewModel.onSercaPhaseChanged(adVM, eventVM)
                        viewModel.sumGold()
                    },
                    onOnePhaseSeeMoreCheckBoxChecked = {
                        serca.onePhase.onSeeMoreCheckBoxClicked(it)
                        viewModel.sumGold()
                    },
                    onOnePhaseBoundSeeMoreToggle = {
                        serca.onePhase.onBoundSeeMoreToggle()
                        viewModel.sumGold()
                    },

                    phaseTwoLevel = serca.twoPhase.level,
                    phaseTwoTradeable = serca.twoPhase.tradeableGold,
                    phaseTwoBound = serca.twoPhase.boundGold,
                    phaseTwoSMC = serca.twoPhase.seeMoreCheck,
                    phaseTwoCC = serca.twoPhase.clearCheck,
                    phaseTwoBoundSeeMore = serca.twoPhase.isBoundSeeMore,
                    onTwoPhaseLevelClicked = {
                        serca.twoPhase.onLevelClicked()
                        viewModel.onSercaPhaseChanged(adVM, eventVM)
                        viewModel.sumGold()
                    },
                    onTwoPhaseClearCheckBoxChecked = {
                        serca.twoPhase.onClearCheckBoxClicked(it)
                        viewModel.onSercaPhaseChanged(adVM, eventVM)
                        viewModel.sumGold()
                    },
                    onTwoPhaseSeeMoreCheckBoxChecked = {
                        serca.twoPhase.onSeeMoreCheckBoxClicked(it)
                        viewModel.sumGold()
                    },
                    onTwoPhaseBoundSeeMoreToggle = {
                        serca.twoPhase.onBoundSeeMoreToggle()
                        viewModel.sumGold()
                    }
                )
            }
        )
    }

    if (viewModel.belgardinCheck) {
        RaidCard(
            bossImg = R.drawable.shadow_belgardin,
            raidName = belgardin.name,
            isCompanionMode = belgardin.isCompanionMode,
            difficultySummary = if (belgardin.onePhase.level == belgardin.twoPhase.level) belgardin.onePhase.level else "${belgardin.onePhase.level}/${belgardin.twoPhase.level}",
            tradeableTotal = belgardin.tradeableGold,
            boundTotal = belgardin.boundGold,
            isGoldCheck = belgardin.isGoldCheck,
            isRotated = belgardinRoatated,
            rotaR = belgardinRotaR,
            onClick = { belgardinRoatated = !belgardinRoatated },
            phaseCard = {
                TwoPhase(
                    rotaR = belgardinRotaR,

                    name = belgardin.name,
                    raidBossImg = R.drawable.logo_belgardin,
                    tradeableTotal = belgardin.tradeableGold,
                    boundTotal = belgardin.boundGold,
                    isCompanionMode = belgardin.isCompanionMode,
                    onCompanionModeClicked = {
                        belgardin.onCompanionModeToggle()
                        viewModel.sumGold()
                    },
                    isGoldCheck = belgardin.isGoldCheck,
                    onGoldCheckChanged = { viewModel.onBelgardinGoldCheckChanged(it, adVM, eventVM) },

                    phaseOneLevel = belgardin.onePhase.level,
                    phaseOneTradeable = belgardin.onePhase.tradeableGold,
                    phaseOneBound = belgardin.onePhase.boundGold,
                    phaseOneSMC = belgardin.onePhase.seeMoreCheck,
                    phaseOneCC = belgardin.onePhase.clearCheck,
                    phaseOneBoundSeeMore = belgardin.onePhase.isBoundSeeMore,
                    onOnePhaseLevelClicked = {
                        belgardin.onePhase.onLevelClicked()
                        viewModel.onBelgardinPhaseChanged(adVM, eventVM)
                        viewModel.sumGold()
                    },
                    onOnePhaseClearCheckBoxChecked = {
                        belgardin.onePhase.onClearCheckBoxClicked(it)
                        viewModel.onBelgardinPhaseChanged(adVM, eventVM)
                        viewModel.sumGold()
                    },
                    onOnePhaseSeeMoreCheckBoxChecked = {
                        belgardin.onePhase.onSeeMoreCheckBoxClicked(it)
                        viewModel.sumGold()
                    },
                    onOnePhaseBoundSeeMoreToggle = {
                        belgardin.onePhase.onBoundSeeMoreToggle()
                        viewModel.sumGold()
                    },

                    phaseTwoLevel = belgardin.twoPhase.level,
                    phaseTwoTradeable = belgardin.twoPhase.tradeableGold,
                    phaseTwoBound = belgardin.twoPhase.boundGold,
                    phaseTwoSMC = belgardin.twoPhase.seeMoreCheck,
                    phaseTwoCC = belgardin.twoPhase.clearCheck,
                    phaseTwoBoundSeeMore = belgardin.twoPhase.isBoundSeeMore,
                    onTwoPhaseLevelClicked = {
                        belgardin.twoPhase.onLevelClicked()
                        viewModel.onBelgardinPhaseChanged(adVM, eventVM)
                        viewModel.sumGold()
                    },
                    onTwoPhaseClearCheckBoxChecked = {
                        belgardin.twoPhase.onClearCheckBoxClicked(it)
                        viewModel.onBelgardinPhaseChanged(adVM, eventVM)
                        viewModel.sumGold()
                    },
                    onTwoPhaseSeeMoreCheckBoxChecked = {
                        belgardin.twoPhase.onSeeMoreCheckBoxClicked(it)
                        viewModel.sumGold()
                    },
                    onTwoPhaseBoundSeeMoreToggle = {
                        belgardin.twoPhase.onBoundSeeMoreToggle()
                        viewModel.sumGold()
                    }
                )
            }
        )
    }
}
